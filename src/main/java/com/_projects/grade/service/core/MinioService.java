package com._projects.grade.service.core;

import java.time.Duration;

public interface MinioService {
    String generatePresignedUploadUrl(String bucketName, String objectName, Duration expiry);
    
    String generatePresignedDownloadUrl(String bucketName, String objectName, Duration expiry);
    
    boolean objectExists(String bucketName, String objectName);
}
