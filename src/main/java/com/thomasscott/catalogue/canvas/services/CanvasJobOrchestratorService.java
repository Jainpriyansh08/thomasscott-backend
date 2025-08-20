package com.thomasscott.catalogue.canvas.services;

import com.thomasscott.catalogue.canvas.dtos.*;

public interface CanvasJobOrchestratorService {
    CanvasJobInitiateResponse initiateCanvasJob(CanvasJobInitiateRequest request);
    void processCallback(CanvasJobCallbackRequest callbackRequest, String remoteAddr);
    CanvasJobImagesResponse getGeneratedImagesByFolderIds(CanvasJobImagesRequest request);
} 