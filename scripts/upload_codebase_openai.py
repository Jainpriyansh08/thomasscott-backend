# upload_codebase.py

import os
import subprocess
import argparse
import openai

client = openai.OpenAI()

ALLOWED_EXTENSIONS = {
    ".java", ".py", ".js", ".ts", ".tsx", ".jsx",
    ".html", ".css", ".json", ".md", ".txt", ".csv",
    ".cpp", ".c", ".go", ".php", ".rb", ".zip", ".tar",
    ".tex", ".doc", ".docx", ".pdf", ".pptx", ".xlsx",
    ".pkl", ".jpeg", ".jpg", ".png", ".gif", ".webp"
}
EXCLUDED_DIRS = {".git", ".idea", "target", "build", "node_modules", "__pycache__", "scripts"}

def is_valid_file(path):
    ext = os.path.splitext(path)[1].lower()
    return ext in ALLOWED_EXTENSIONS and not any(seg.startswith('.') for seg in path.split(os.sep))

def list_vector_store_files(vs_id):
    resp = client.vector_stores.files.list(vector_store_id=vs_id)
    mapping = {}
    for f in resp.data:
        file_obj = client.files.retrieve(f.id)
        mapping[file_obj.filename] = f.id  # full path as key
    return mapping

def upload_codebase_to_vector_store(directory, vector_store_name):
    file_paths = []
    for root, dirs, files in os.walk(directory):
        dirs[:] = [d for d in dirs if d not in EXCLUDED_DIRS and not d.startswith(".")]
        for fn in files:
            full = os.path.join(root, fn)
            if is_valid_file(full):
                file_paths.append((full, full))  # use full path as key and value

    if not file_paths:
        print("❌ No valid files found.")
        return

    vs = client.vector_stores.create(name=vector_store_name)
    print(f"→ Created vector store {vs.id!r}")

    openers = []
    for full, _ in file_paths:
        f = open(full, "rb")
        openers.append(f)
        print(f"✔ Prep {full}")

    client.vector_stores.file_batches.upload_and_poll(
        vector_store_id=vs.id,
        files=openers
    )
    for f in openers:
        f.close()
    print("✅ Full upload done.")
    return vs.id

def update_vector_store(vector_store_id, base_ref, head_ref, directory):
    diff = subprocess.run(
        ["git", "diff", "--name-status", base_ref, head_ref],
        cwd=directory, capture_output=True, text=True, check=True
    ).stdout.splitlines()

    to_add_or_update, to_delete = [], []
    for line in diff:
        status, path = line.split("\t", 1)
        full_path = os.path.join(directory, path)
        if not is_valid_file(full_path):
            continue
        if status in ("A", "M"):
            to_add_or_update.append(full_path)
        elif status == "D":
            to_delete.append(full_path)

    existing = list_vector_store_files(vector_store_id)

    for path in to_delete + [p for p in to_add_or_update if p in existing]:
        fid = existing.get(path)
        if fid:
            client.vector_stores.files.delete(vector_store_id=vector_store_id, file_id=fid)
            print(f"🗑 Deleted {path}")

    openers = []
    for p in to_add_or_update:
        try:
            f = open(p, "rb")
            openers.append(f)
            print(f"↑ Adding {p}")
        except OSError:
            print(f"❌ Couldn't open {p}")

    if openers:
        client.vector_stores.file_batches.upload_and_poll(
            vector_store_id=vector_store_id,
            files=openers
        )
    for f in openers:
        f.close()

    print("✅ Incremental update complete.")

if __name__ == "__main__":
    p = argparse.ArgumentParser()
    sub = p.add_subparsers(dest="cmd", required=True)

    a = sub.add_parser("full")
    a.add_argument("--dir", default=".", help="Codebase root")
    a.add_argument("--store-name", required=True)

    i = sub.add_parser("inc")
    i.add_argument("--dir", default=".", help="Codebase root")
    i.add_argument("--store-id", required=True)
    i.add_argument("--base", required=True, help="Base ref SHA")
    i.add_argument("--head", required=True, help="Head ref SHA")

    args = p.parse_args()
    if args.cmd == "full":
        upload_codebase_to_vector_store(args.dir, args.store_name)
    elif args.cmd == "inc":
        update_vector_store(args.store_id, args.base, args.head, args.dir)
