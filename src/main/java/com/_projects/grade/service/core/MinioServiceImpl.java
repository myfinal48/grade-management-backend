package com._projects.grade.service.core;

import io.minio.GetPresignedObjectUrlArgs;
import io.minio.MinioClient;
import io.minio.StatObjectArgs;
import io.minio.BucketExistsArgs;
import io.minio.MakeBucketArgs;
import io.minio.http.Method;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.stereotype.Service;

import java.time.Duration;

@Service
@RequiredArgsConstructor
@Slf4j
public class MinioServiceImpl implements MinioService {
    
    private final MinioClient minioClient;
    
    private void ensureBucketExists(String bucketName) throws Exception {
        boolean exists = minioClient.bucketExists(
            BucketExistsArgs.builder().bucket(bucketName).build()
        );
        if (!exists) {
            minioClient.makeBucket(MakeBucketArgs.builder().bucket(bucketName).build());
        }
    }
    
    @Override
    public String generatePresignedUploadUrl(String bucketName, String objectName, Duration expiry) {
        try {
            ensureBucketExists(bucketName);
            return minioClient.getPresignedObjectUrl(
                GetPresignedObjectUrlArgs.builder()
                    .method(Method.PUT)
                    .bucket(bucketName)
                    .object(objectName)
                    .expiry((int) expiry.getSeconds())
                    .build()
            );
        } catch (Exception e) {
            log.error("Error generating presigned upload URL for bucket: {}, object: {}", bucketName, objectName, e);
            throw new RuntimeException("Failed to generate presigned upload URL", e);
        }
    }
    
    @Override
    public String generatePresignedDownloadUrl(String bucketName, String objectName, Duration expiry) {
        try {
            return minioClient.getPresignedObjectUrl(
                GetPresignedObjectUrlArgs.builder()
                    .method(Method.GET)
                    .bucket(bucketName)
                    .object(objectName)
                    .expiry((int) expiry.getSeconds())
                    .build()
            );
        } catch (Exception e) {
            log.error("Error generating presigned download URL for bucket: {}, object: {}", bucketName, objectName, e);
            throw new RuntimeException("Failed to generate presigned download URL", e);
        }
    }
    
    @Override
    public boolean objectExists(String bucketName, String objectName) {
        try {
            minioClient.statObject(
                StatObjectArgs.builder()
                    .bucket(bucketName)
                    .object(objectName)
                    .build()
            );
            return true;
        } catch (Exception e) {
            return false;
        }
    }
}
