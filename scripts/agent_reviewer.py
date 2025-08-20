import asyncio
import shutil
import json
import os
import argparse

from agents import Agent, Runner, trace, function_tool, FileSearchTool
from agents.mcp import MCPServer, MCPServerStdio
from urllib.parse import urlparse
from pydantic import BaseModel
class FileName(BaseModel):
    filename: str

class FileContent(BaseModel):
    content: str

class FileRetrievalAgentOutput(BaseModel):
    pr_diff: str

class Issue(BaseModel):
    filename: str
    code_reference: str
    issue_type: str
    issue_description: str


class AnalysisOrchestrationAgentOutput(BaseModel):
    issues: list[Issue]


class ContextValidationAgentOutput(BaseModel):
    is_valid: bool
    reason: str
    issue: Issue


def extract_git_meta(pr_url: str) -> dict[str, object]:
    parts = urlparse(pr_url).path.strip("/").split("/")
    if len(parts) < 4 or parts[2] != "pull":
        raise ValueError(f"Invalid PR URL: {pr_url}")
    return {
        "owner": parts[0],
        "repo": parts[1],
        "pull_number": int(parts[3]),
    }

async def main_agent_with_handoffs(mcp_server: MCPServer, pr_url: str, branch_name: str):

    # Define your agents (parse, bug_finding, performance, etc.)
    @function_tool
    def parse_github_pr_url() -> dict:
        path_parts = urlparse(pr_url).path.strip("/").split("/")
        return {"owner": path_parts[0], "repo": path_parts[1], "pull_number": int(path_parts[3])}

    bug_finding_agent = Agent(
        name="Bug Finding Agent",
        instructions="""You are a senior software engineer. Your job is to carefully review the given pr diff and find **concrete bugs or logic issues**.

        Focus ONLY on:
        - Logic errors or incorrect control flow
        - Improper null checks or assumptions that may cause runtime exceptions
        - Misuse of language features (e.g., incorrect annotations, faulty API usage)
        - Data consistency or synchronization issues
        - Problems with object mapping or DTO conversion

        Your output should include:
        - A clear explanation of the issue
        - The filename and code reference (function name etc)
        - A possible fix or suggestion if applicable
        - If you dont see any issues, respond: `No issues found in this file.`
        **Limit each `issue_description` to 70 words or fewer.**
                """,
        model="gpt-4.1",
        output_type=Issue
    )

    performance_agent = Agent(
        name="Performance Agent",
        instructions="""You are an expert in software performance optimization. Your job is to review the code and identify **performance bottlenecks or inefficiencies**.
        Focus ONLY on:
        - Expensive operations in loops or recursive functions
        - Unnecessary object creation or memory usage
        - Inefficient data structures (e.g., using List where Set would be better)
        - Potential for caching or lazy loading

        Your output should include:
        - The exact performance issue and reasoning
        - The filename and code reference (function name etc)
        - A concise recommendation for optimization

        ⚠️ Ignore stylistic or functional concerns. Focus only on performance. If no issues are found, say: `No performance concerns in this file.`*.
        **Limit each `issue_description` to 70 words or fewer.**
                """,
        model="gpt-4.1",
        output_type=Issue
    )


    future_proofing_agent = Agent(
        name="Future Proofing Agent",
        instructions="""
        You are a staff-level backend engineer focused on building systems that scale and evolve cleanly.

        Your task is to review the given pr diff code and identify **future maintainability, scalability, and extensibility concerns**, even if the code works correctly today.

        Focus ONLY on:
        - Hard-coded logic that may need generalization later
        - Tight coupling between classes or layers
        - Lack of abstraction that may make the code hard to extend
        - Missing configurations, constants, or feature toggles
        - Risks related to schema rigidity or poor domain modeling
        - Premature optimizations or unnecessary complexity

        Your output must include:
        - A clear explanation of the future-proofing concern
        - A specific location (filename, function name etc)
        - A suggestion on how to make the code more adaptable or resilient over time

        💡 Examples of useful suggestions:
        - "Consider making this configurable via properties instead of hardcoding."
        - "Introduce an interface for this service—it's tightly coupled to a concrete class."
        - "You may want to break this large method into smaller testable units."

        ⚠️ Do NOT report bugs or performance issues—that's handled by other agents.
        If no future-proofing concerns exist, say: `No future-proofing concerns in this file.`.
        EXTREMELY IMPORTANT: Limit each `issue_description` to 70 words or fewer.**
                """,
        model="gpt-4.1",
        output_type=Issue
    )

    analysis_orchestration_agent = Agent(
        name="Analysis Agent",
        instructions="""You must critically review the pr diff fetched by the file_retrieval_agent.
        DO NOT summarize what was done.
        You must use the bug_finding_agent, performance_agent and future_proofing_agent to find issues in the pr diff.

        Use FileSearchTool to search the codebase for CONTEXT ONLY when needed.
        VERY IMPORTANT: ANALYZE THE PR DIFF AND NOT THE ENTIRE CODEBASE.
        If the bug_finding_agent, performance_agent,  or future_proofing_agent return NO issues, respond:
        `✅ No critical issues found in the analyzed files.`

        Do NOT generate any summaries or positives. Only list actual problems. """,
        model="gpt-4.1",
        tools=[
        bug_finding_agent.as_tool(
            tool_name="find_bugs",
            tool_description="Find bugs in the code."
        ), performance_agent.as_tool(
            tool_name="find_performance_issues",
            tool_description="Find performance issues in the code."
        ),
        future_proofing_agent.as_tool(
            tool_name="find_future_proofing_issues",
            tool_description="Find future-proofing issues in the code."
        )
        ],
        output_type=AnalysisOrchestrationAgentOutput,
        mcp_servers=[mcp_server]

    )

    review_posting_agent = Agent(
        name="Review Posting Agent",
        instructions="""
        You are a senior code reviewer summarizing key **code issues** found by sub-agents.
        Write a crisp GitHub PR review that includes:

        1. A **"Review Summary"** (no more than 3 lines) briefly stating whether any bugs, performance issues, or future-proofing concerns were found.
        2. A list of **only critical findings** from analysis—each with:
            - Filename and code reference
            - Issue title (e.g., "❗️ Potential Bug")
            - A clear explanation of the issue
            - A suggested fix (if available)

        If **no issues** are found in a file, do NOT mention it.

        ❌ Do not describe code structure, what was added, or list file names.
        ✅ Focus only on reviewer-level issues raised by analysis.

        Conclude with: "Please address the above and re-request review."
        Use the `create_pull_request_review` tool to post COMMENT event. Use the parse_github_pr_url tool to get the owner, repo, and pull_number from the PR URL.
        Use COMMENT event to post the review ALWAYS.
            """,
        model="gpt-4.1",
        mcp_servers=[mcp_server],
        tools=[parse_github_pr_url]
    )


    # ... (agent definitions omitted for brevity) ...

    # 1. Fetch or reuse the cached tool list
    tools = getattr(mcp_server, "tools_list", None) or await mcp_server.list_tools()

    # 2. Pick out the GitHub diff‐fetcher tool
    get_pr_tool = next((t for t in tools if t.name == "get_pull_request_files"), None)
    if get_pr_tool is None:
        raise RuntimeError("MCPServer did not register a tool named 'get_pull_request_files'")

    # 3. Parse PR metadata
    git_meta = extract_git_meta(pr_url)

    print(f"git_meta: {git_meta}")
    print(f"get_pr_tool: {get_pr_tool.name}")

    # 4. Call the GitHub tool to fetch files
    raw_resp = await mcp_server.call_tool(get_pr_tool.name, git_meta)

    # 5. Extract JSON text blocks from raw_resp.content (TextContent objects)
    chunks = raw_resp.content
    text_blocks = [chunk.text for chunk in chunks if chunk.type == "text"]
    all_json = "".join(text_blocks)
    pr_files: list[dict] = json.loads(all_json)

    print(f"pr_files: {pr_files}")
    # 6. Process files in batches
    BATCH_SIZE = 5
    batches = [
        pr_files[i : i + BATCH_SIZE]
        for i in range(0, len(pr_files), BATCH_SIZE)
    ]

    all_issues = []

    for batch in batches:
        # Filter out files from scripts and resources directories
        files_list = [f["filename"] for f in batch if not f["filename"].startswith("scripts/") and not f["filename"].startswith("src/main/resources/") and not f["filename"].startswith(".github/")]
        if not files_list:
            continue

        # Combine diffs from all files in the batch
        full_diff = "\n\n".join(
            f"""Filename: {f['filename']}
            Diff:
            {f['patch']}"""
            for f in batch if f["filename"] in files_list
        )

        print(f"Analyzing batch of files: {files_list}")

        # Process the entire batch with each agent
        analysis_orchestration_out = await Runner.run(analysis_orchestration_agent, [{"role": "user", "content": "Analyze these files:\n" + full_diff}])
        all_issues.append(analysis_orchestration_out)


    if all_issues:
        await Runner.run(
            review_posting_agent,
            [{"role": "user", "content": f"Review these issues: {str(all_issues)}\nMetadata: {str(git_meta)}"}]
        )
        return f"Posted {len(all_issues)} issues to PR."
    else:
        return "✅ No critical issues found."

async def main(pr_url: str, branch_name: str):
    async with MCPServerStdio(
        cache_tools_list=True,
        params={
            "command": "npx",
            "args": [
                "-y",
                "@modelcontextprotocol/server-github",
                "--github-personal-access-token=$GITHUB_PERSONAL_ACCESS_TOKEN"
            ],
            "env": {"GITHUB_PERSONAL_ACCESS_TOKEN": os.environ.get("GITHUB_PERSONAL_ACCESS_TOKEN", "")}
        },
    ) as server:
        with trace(workflow_name="Github PR Reviewer"):
            review_result = await main_agent_with_handoffs(server, pr_url, branch_name)
            print(review_result)

if __name__ == "__main__":
    if not shutil.which("uvx"):
        raise RuntimeError("uvx is not installed. Please install it with `pip install uvx`.")

    parser = argparse.ArgumentParser(description="Run AI PR reviewer")
    parser.add_argument("-u", "--pr-url",
                        required=True,
                        help="Full PR URL (e.g. https://github.com/org/repo/pull/123)")
    parser.add_argument("-b", "--branch",
                        required=True,
                        help="PR head branch name (e.g. feature/foo)")
    args = parser.parse_args()

    # kick off the async reviewer with the passed‐in values
    asyncio.run(main(args.pr_url, args.branch))