package com.munglog.service;

import com.munglog.entity.MediaFormat;
import com.munglog.util.S3KeyGenerator;
import com.munglog.validator.MediaFileValidator;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.stereotype.Service;
import software.amazon.awssdk.services.s3.model.PutObjectRequest;
import software.amazon.awssdk.services.s3.presigner.S3Presigner;
import software.amazon.awssdk.services.s3.presigner.model.PresignedPutObjectRequest;
import software.amazon.awssdk.services.s3.presigner.model.PutObjectPresignRequest;

import java.net.URL;
import java.time.Duration;

@Service
public class S3UploadService {

    private final S3Presigner s3Presigner;
    private final String bucketName;
    private final MediaFileValidator mediaFileValidator;
    private final S3KeyGenerator s3KeyGenerator;

    public S3UploadService(
            S3Presigner s3Presigner,
            @Value("${aws.s3.bucket}") String bucketName,
            MediaFileValidator mediaFileValidator,
            S3KeyGenerator s3KeyGenerator
    ) {
        this.s3Presigner = s3Presigner;
        this.bucketName = bucketName;
        this.mediaFileValidator = mediaFileValidator;
        this.s3KeyGenerator = s3KeyGenerator;
    }

    public URL generateUploadUrl(
            Long memberId,
            String contentType,
            long fileSize
    ) {
        MediaFormat format = mediaFileValidator.validate(contentType, fileSize);
        String key = s3KeyGenerator.generate(memberId, format);
        PutObjectRequest putObjectRequest = PutObjectRequest.builder()
                .bucket(bucketName)
                .key(key)
                .build();

        PutObjectPresignRequest presignRequest = PutObjectPresignRequest.builder()
                .signatureDuration(Duration.ofMinutes(5))
                .putObjectRequest(putObjectRequest)
                .build();

        PresignedPutObjectRequest presignedRequest = s3Presigner.presignPutObject(presignRequest);

        return presignedRequest.url();
    }

}
