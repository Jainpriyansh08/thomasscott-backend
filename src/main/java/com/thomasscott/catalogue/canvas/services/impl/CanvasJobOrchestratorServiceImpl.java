package com.thomasscott.catalogue.canvas.services.impl;

import com.thomasscott.catalogue.canvas.dtos.CanvasJobInitiateRequest;
import com.thomasscott.catalogue.canvas.dtos.CanvasJobInitiateResponse;
import com.thomasscott.catalogue.canvas.services.*;
import com.thomasscott.catalogue.config.TenantContext;
import com.thomasscott.catalogue.core.entities.Folder;
import com.thomasscott.catalogue.core.service.FolderService;
import com.thomasscott.catalogue.core.service.ImageService;
import com.thomasscott.catalogue.exception.FolderNotFoundException;
import com.thomasscott.catalogue.core.dtos.ImageDTO;

import lombok.RequiredArgsConstructor;

import org.springframework.stereotype.Service;
import com.thomasscott.catalogue.canvas.entities.CanvasJob;
import com.thomasscott.catalogue.canvas.entities.CanvasJobImage;
import com.thomasscott.catalogue.canvas.entities.Theme;
import com.thomasscott.catalogue.canvas.entities.Location;
import com.thomasscott.catalogue.canvas.entities.FashionModel;
import com.thomasscott.catalogue.core.entities.Image;
import com.thomasscott.catalogue.canvas.dtos.proxy.WeshopCreateTaskRequest;
import com.thomasscott.catalogue.canvas.dtos.proxy.WeshopCreateTaskResponse;
import com.thomasscott.catalogue.canvas.dtos.proxy.WeshopExecuteTaskRequest;
import com.thomasscott.catalogue.canvas.dtos.proxy.WeshopExecuteTaskResponse;
import com.thomasscott.catalogue.canvas.dtos.proxy.WeshopCreateTaskRequest.InitParams;
import com.thomasscott.catalogue.canvas.dtos.proxy.ExecutionParams;
import com.thomasscott.catalogue.canvas.dtos.proxy.ExecutionParamsFactory;
import org.springframework.transaction.annotation.Transactional;
import lombok.extern.slf4j.Slf4j;

import java.util.*;

import com.thomasscott.catalogue.canvas.dtos.CanvasJobCallbackRequest;

import org.springframework.beans.factory.annotation.Value;
import org.springframework.http.HttpStatus;
import org.springframework.web.server.ResponseStatusException;

import java.util.stream.Collectors;

import java.util.Set;

import com.thomasscott.catalogue.canvas.dtos.CanvasJobImageDto;
import com.thomasscott.catalogue.canvas.dtos.CanvasJobImagesRequest;
import com.thomasscott.catalogue.canvas.dtos.CanvasJobImagesResponse;
import com.thomasscott.catalogue.core.repositories.ImageRepository;

@Service
@RequiredArgsConstructor
@Slf4j
public class CanvasJobOrchestratorServiceImpl implements CanvasJobOrchestratorService {
    private final CanvasJobService canvasJobService;
    private final WeshopService weshopService;
    private final ImageService imageService;
    private final CanvasJobImageService canvasJobImageService;
    private final FolderService folderService;
    private final ImageTransferService imageTransferService;
    private final ImageRepository imageRepository;

    private static final Set<String> ALLOWED_IPS = new HashSet<>(Arrays.asList(
        "43.130.78.160",
        "43.130.74.139",
        "43.130.153.150",
        "43.166.139.136",
        "43.166.240.2"
    ));

    @Value("${weshop.callback.url}")
    private String callbackUrl;

    /**
     * Creates a new CanvasJob and persists it to the database.
     * <p>
     * - Builds the ExecutionParams from the request.
     * - Calls WeShop to execute the task.
     * - Creates a new CanvasJob and persists it to the database.
     * - Sets the location, fashion model, and theme if present in the request.
     * - Returns the jobId, taskId, and executionId.
     * @param image
     * @param taskId
     * @param request
     * @return
     */
    private CanvasJobInitiateResponse.JobResult executeAndPersistCanvasJob(Image image, String taskId, CanvasJobInitiateRequest request) {
        String executionId = executeTask(taskId, request);
        // Create and persist CanvasJob
        CanvasJob canvasJob = CanvasJob.builder()
            .folder(Folder.builder().folderId(image.getFolderId()).build())
            .image(image)
            .status(CanvasJob.Status.ACCEPTED)
            .taskId(taskId)
            .executionId(executionId)
            .build();
        Optional.ofNullable(request.getLocationId())
            .ifPresent(id -> canvasJob.setLocation(Location.builder().locationId(id).build()));
        Optional.ofNullable(request.getFashionModelId())
            .ifPresent(id -> canvasJob.setFashionModel(FashionModel.builder().fashionModelId(id).build()));
        Optional.ofNullable(request.getThemeId())
            .ifPresent(id -> canvasJob.setTheme(Theme.builder().themeId(id).build()));
        canvasJobService.save(canvasJob);
        return new CanvasJobInitiateResponse.JobResult(canvasJob.getJobId(), taskId, executionId);
    }

    /**
     * Executes the task and returns the executionId.
     * <p>
     * - Builds the ExecutionParams from the request.
     * - Calls WeShop to execute the task.
     * - Returns the executionId.
     * @param taskId
     * @param request
     * @return
     */
    private String executeTask(String taskId, CanvasJobInitiateRequest request) {
        // Build execution params
        ExecutionParams params = ExecutionParamsFactory.create(request);
        // Call WeShop execute
        WeshopExecuteTaskRequest executeTaskRequest = WeshopExecuteTaskRequest.builder()
            .taskId(taskId)
            .params(params)
            .callbackUrl(callbackUrl + "?tenantId=" + TenantContext.getCurrentTenant())
            .build();
        WeshopExecuteTaskResponse executeTaskResponse = weshopService.executeTask(executeTaskRequest);
        return executeTaskResponse.getData() != null ? executeTaskResponse.getData().getExecutionId() : null;
    }

    
    /**
     * Initializes a canvas job for the given imageIds.
     * <p>
     * - For each imageId, fetches the Image entity.
     * - Generates a pre-signed S3 URL for the image.
     * - Builds a WeShop create task request.
     * - Calls WeShop to create a task.
     * - Creates a new CanvasJob and persists it to the database.
     */
    @Override
    @Transactional
    public CanvasJobInitiateResponse initiateCanvasJob(CanvasJobInitiateRequest request) {
        List<CanvasJobInitiateResponse.JobResult> results = new java.util.ArrayList<>();
        for (String imageId : request.getImageIds()) {
            // 1. Fetch Image entity
            Image image = imageService.getImageById(imageId);

            // 2. Check if job corresponding to imageId already exists in db. Re execution flow. 
            if (canvasJobService.existsByImageId(imageId)) {
                // 3. If job exists get the taskId, execute and persist canvas job
               String taskId = canvasJobService.findAnyByImageId(imageId).getTaskId();
               results.add(executeAndPersistCanvasJob(image, taskId, request));
               continue;
            }
            
            // First time execution flow.
            // 3. Download image from s3 and upload to weshop
            String weShopImageUrl = imageTransferService.transferS3ImageToWeshop(image.getS3Path(), image.getS3Path().substring(image.getS3Path().lastIndexOf('/') + 1));

            // 4. Build WeShop create task request
            WeshopCreateTaskRequest createTaskRequest = WeshopCreateTaskRequest.builder()
                .agentName("aimodel")
                .agentVersion("v1.0")
                .initParams(InitParams.builder()
                    .taskName("Canvas Job" + imageId)
                    .originalImage(weShopImageUrl)
                    .build())
                .build();
            // 4. Call WeShop to create task
            WeshopCreateTaskResponse createTaskResponse = weshopService.createTask(createTaskRequest);
            String taskId = createTaskResponse.getData() != null ? createTaskResponse.getData().getTaskId() : null;
            // 5. Use refactored method to execute and persist canvas job
            results.add(executeAndPersistCanvasJob(image, taskId, request));
        }
        return new CanvasJobInitiateResponse(results);
    }

    /**
     * Processes the callback from the external client (WeShop) for image generation results.
     * <p>
     * - Only allows requests from a specific set of IPs (ALLOWED_IPS).
     * - For each execution in the callback, checks if any CanvasJobImage already exists for the executionId.
     * - If not, looks up the corresponding CanvasJob and saves all result images for that execution.
     * - If the job is not found, throws an exception (fail-fast).
     *
     * @param callbackRequest the callback payload from the client
     * @param remoteAddr the source IP address of the request
     */
    @Override
    public void processCallback(CanvasJobCallbackRequest callbackRequest, String remoteAddr) {
        // Security: Only allow requests from known IPs
        if (!ALLOWED_IPS.contains(remoteAddr)) {
            throw new ResponseStatusException(HttpStatus.FORBIDDEN, "FORBIDDEN");
        }
        // Defensive: Check if the callback contains executions
        if (callbackRequest != null && callbackRequest.getExecutions() != null) {
            // Iterate over each execution in the callback
            for (CanvasJobCallbackRequest.Execution execution : callbackRequest.getExecutions()) {
                // Skip if any CanvasJobImage already exists for this executionId (idempotency)
                if (canvasJobImageService.existsByExecutionId(execution.getExecutionId())) {
                    continue;
                }
                // Look up the CanvasJob for this executionId; fail if not found
                CanvasJob job = canvasJobService.findByExecutionId(execution.getExecutionId());
                // For each result image in this execution, build a DTO and persist
                if (execution.getResult() != null) { 
                    for (CanvasJobCallbackRequest.Result result : execution.getResult()) {
                        if ("Success".equals(result.getStatus())) {
                            CanvasJobImageDto dto = new CanvasJobImageDto();
                            dto.setJobId(job.getJobId()); // Reference to parent job
                            dto.setImageId(job.getImage().getImageId()); // Reference to original image
                            dto.setFolderId(job.getFolder().getFolderId()); // Reference to folder
                            dto.setImageUrl(result.getImage()); // Generated image URL
                            dto.setExecutionId(execution.getExecutionId()); // Execution ID from callback
                            dto.setStatus(result.getStatus()); // Status from callback (e.g., Success)
                            // createdAt is handled by JPA auditing, so not set here
                            canvasJobImageService.save(dto); // Persist the result
                            job.getImage().setAiGenerationCount(job.getImage().getAiGenerationCount() + 1);
                            imageService.save(job.getImage());
                        }
                    }
                }
                if ("Success".equals(execution.getStatus())) {
                    job.setStatus(CanvasJob.Status.SUCCESS);
                    canvasJobService.save(job);
                }
            }
        }
    }


    /**
     * Get the generated images for the given folderIds.
     * <p>
     * - For each folderId, get all the images in the folder.
     * - For each image, check if the imageId is present in CanvasJob table.
     * - If the imageId is present in CanvasJob table, set the job status to IN_PROGRESS.
     * - If the imageId is not present in CanvasJob table, set the job status to NOT_STARTED.
     * - Return the folderGroups with the corresponding originalimage groups and generated images
     *   from CanvasJobImage table.
     * 
     * @param request the request body containing a list of folderIds
     * @return the folderGroups with the corresponding originalimage groups and generated images
     * from CanvasJobImage table.
     */
    public CanvasJobImagesResponse getGeneratedImagesByFolderIds(CanvasJobImagesRequest request) {
        // add check to validate folderIds exist in the database
        if (!folderService.existsByFolderIds(request.getFolderIds())) {
            throw new FolderNotFoundException();
        }

        // Batch fetch all required data
        List<Folder> folders = folderService.findAllByIds(request.getFolderIds());
        List<ImageDTO> allImages = imageService.getImagesByFolderIds(request.getFolderIds());
        List<CanvasJobImage> canvasJobImages = canvasJobImageService.findAllByFolderIds(request.getFolderIds());

        // Create lookup maps for O(1) access
        Map<String, Folder> folderMap = folders.stream()
            .collect(Collectors.toMap(Folder::getFolderId, folder -> folder));

        Map<String, List<ImageDTO>> imagesByFolder = allImages.stream()
            .collect(Collectors.groupingBy(ImageDTO::getFolderId));

        // Get all image IDs and fetch all jobs for these images
        Set<String> imageIds = allImages.stream()
            .map(ImageDTO::getImageId)
            .collect(Collectors.toSet());
        List<CanvasJob> allJobs = canvasJobService.findAllByImageIds(imageIds);
        Map<String, List<CanvasJob>> jobsByImageId = allJobs.stream()
            .collect(Collectors.groupingBy(job -> job.getImage().getImageId()));

        // Build response using the lookup maps
        List<CanvasJobImagesResponse.FolderGroup> folderGroups = request.getFolderIds().stream()
            .map(folderId -> {
                Folder folder = folderMap.get(folderId);
                List<ImageDTO> folderImages = imagesByFolder.getOrDefault(folderId, Collections.emptyList());

                // Create image groups for this folder
                List<CanvasJobImagesResponse.OriginalImageGroup> imageGroups = folderImages.stream()
                    .map(image -> {
                        List<CanvasJob> jobs = jobsByImageId.getOrDefault(image.getImageId(), Collections.emptyList());
                        CanvasJobImagesResponse.Status jobStatus;
                        if (jobs.isEmpty()) {
                            jobStatus = CanvasJobImagesResponse.Status.NOT_STARTED;
                        } else if (jobs.stream().anyMatch(job -> job.getStatus() == CanvasJob.Status.ACCEPTED)) {
                            jobStatus = CanvasJobImagesResponse.Status.IN_PROGRESS;
                        } else {
                            jobStatus = CanvasJobImagesResponse.Status.SUCCESS; // will be corrected below if no generated images, images might have been deleted
                        }
                        return CanvasJobImagesResponse.OriginalImageGroup.builder()
                            .originalImageId(image.getImageId())
                            .originalImageUrl(image.getS3Path())
                            .generated(new ArrayList<>())
                            .jobStatus(jobStatus)
                            .build();
                    })
                    .collect(Collectors.toList());

                return CanvasJobImagesResponse.FolderGroup.builder()
                    .folderId(folderId)
                    .folderName(folder.getName())
                    .images(imageGroups)
                    .build();
            })
            .collect(Collectors.toList());

        // Create a lookup map for original image groups
        Map<String, CanvasJobImagesResponse.OriginalImageGroup> originalImageGroupMap = folderGroups.stream()
            .flatMap(fg -> fg.getImages().stream())
            .collect(Collectors.toMap(
                CanvasJobImagesResponse.OriginalImageGroup::getOriginalImageId,
                img -> img
            ));

        // Add generated images using the lookup map
        for (CanvasJobImage canvasJobImage : canvasJobImages) {
            String imageId = canvasJobImage.getImage().getImageId();
            CanvasJobImagesResponse.OriginalImageGroup originalImageGroup = originalImageGroupMap.get(imageId);
            // Only add if there is no selected-for-listing image for this CanvasJobImage
            boolean hasSelected = !imageService.findByCanvasJobImageIdAndSelectedForListing(canvasJobImage.getId(), true).isEmpty();
            if (originalImageGroup != null && !hasSelected) {
                CanvasJobImagesResponse.GeneratedImage generatedImage = CanvasJobImagesResponse.GeneratedImage.builder()
                    .canvasJobImageId(canvasJobImage.getId())
                    .url(canvasJobImage.getImageUrl())
                    .status("SUCCESS")
                    .createdAt(canvasJobImage.getCreatedAt().toString())
                    .build();
                originalImageGroup.getGenerated().add(generatedImage);
            }
        }

        // After adding generated images, correct jobStatus for images with no generated images
        for (CanvasJobImagesResponse.OriginalImageGroup group : originalImageGroupMap.values()) {
            if (group.getGenerated().isEmpty() && group.getJobStatus() == CanvasJobImagesResponse.Status.SUCCESS) {
                // No generated images, so not actually SUCCESS, images might have been deleted
                group.setJobStatus(CanvasJobImagesResponse.Status.NOT_STARTED);
            }
        }

        return CanvasJobImagesResponse.builder().folders(folderGroups).build();
    }
} 