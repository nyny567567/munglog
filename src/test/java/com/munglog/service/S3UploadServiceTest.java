package com.munglog.service;

import com.munglog.entity.MediaFormat;
import com.munglog.util.S3KeyGenerator;
import com.munglog.validator.MediaFileValidator;
import org.junit.jupiter.api.Test;
import org.mockito.ArgumentCaptor;
import software.amazon.awssdk.services.s3.presigner.S3Presigner;
import software.amazon.awssdk.services.s3.presigner.model.PresignedPutObjectRequest;
import software.amazon.awssdk.services.s3.presigner.model.PutObjectPresignRequest;

import java.net.MalformedURLException;
import java.net.URI;
import java.net.URL;
import java.time.Duration;

import static org.assertj.core.api.Assertions.assertThat;
import static org.assertj.core.api.Assertions.assertThatThrownBy;
import static org.mockito.ArgumentMatchers.any;
import static org.mockito.Mockito.*;

class S3UploadServiceTest {

    @Test
    void succeedsWhenGeneratingUploadUrl() throws MalformedURLException {

        // Given
        S3Presigner s3Presigner = mock(S3Presigner.class);
        MediaFileValidator mediaFileValidator = new MediaFileValidator();
        S3KeyGenerator s3KeyGenerator = mock(S3KeyGenerator.class);
        S3UploadService s3UploadService = new S3UploadService(
                s3Presigner,
                "munglog-media-2026",
                mediaFileValidator,
                s3KeyGenerator
        );
        when(s3KeyGenerator.generate(15L, MediaFormat.JPEG))
                .thenReturn("members/15/test-uuid.jpg");

        URL expectedUrl = URI.create("https://example.com/upload").toURL();

        PresignedPutObjectRequest presignedRequest = mock(PresignedPutObjectRequest.class);

        when(presignedRequest.url()).thenReturn(expectedUrl);

        when(s3Presigner.presignPutObject(any(PutObjectPresignRequest.class)))
                .thenReturn(presignedRequest);

        // When
        URL actualUrl = s3UploadService.generateUploadUrl(
                15L,
                "image/jpeg",
                1024L
        );

        // Then
        assertThat(actualUrl).isEqualTo(expectedUrl);
    }

    @Test
    void succeedsWhenConfiguringPresignedUploadRequest() {

        // Given
        S3Presigner s3Presigner = mock(S3Presigner.class);
        MediaFileValidator mediaFileValidator = new MediaFileValidator();
        S3KeyGenerator s3KeyGenerator = mock(S3KeyGenerator.class);

        S3UploadService s3UploadService = new S3UploadService(
                s3Presigner,
                "munglog-media-2026",
                mediaFileValidator,
                s3KeyGenerator
        );
        String expectedKey = "members/15/test-uuid.jpg";
        when(s3KeyGenerator.generate(15L, MediaFormat.JPEG))
                .thenReturn(expectedKey);
        PresignedPutObjectRequest presignedRequest = mock(PresignedPutObjectRequest.class);

        when(s3Presigner.presignPutObject(any(PutObjectPresignRequest.class)))
                .thenReturn(presignedRequest);

        // When
        s3UploadService.generateUploadUrl(
                15L,
                "image/jpeg",
                1024L
        );

        // Then
        verify(s3KeyGenerator).generate(15L, MediaFormat.JPEG);
        ArgumentCaptor<PutObjectPresignRequest> captor =
                ArgumentCaptor.forClass(PutObjectPresignRequest.class);

        verify(s3Presigner).presignPutObject(captor.capture());

        assertThat(captor.getValue().putObjectRequest().bucket())
                .isEqualTo("munglog-media-2026");

        assertThat(captor.getValue().putObjectRequest().key())
                .isEqualTo(expectedKey);

        assertThat(captor.getValue().signatureDuration())
                .isEqualTo(Duration.ofMinutes(5));
    }

    @Test
    void failsWhenContentTypeIsUnsupported() {

        // Given
        S3Presigner s3Presigner = mock(S3Presigner.class);
        MediaFileValidator mediaFileValidator = new MediaFileValidator();
        S3KeyGenerator s3KeyGenerator = mock(S3KeyGenerator.class);

        S3UploadService s3UploadService = new S3UploadService(
                s3Presigner,
                "munglog-media-2026",
                mediaFileValidator,
                s3KeyGenerator
        );

        // When & Then
        assertThatThrownBy(() ->
                s3UploadService.generateUploadUrl(
                        15L,
                        "application/pdf",
                        1024L
                ))
                .isInstanceOf(IllegalArgumentException.class)
                .hasMessageContaining("지원하지 않는 파일 형식입니다.");

        verifyNoInteractions(s3KeyGenerator, s3Presigner);
    }

    @Test
    void failsWhenFileSizeExceedsLimit() {

        // Given
        S3Presigner s3Presigner = mock(S3Presigner.class);
        MediaFileValidator mediaFileValidator = new MediaFileValidator();
        S3KeyGenerator s3KeyGenerator = mock(S3KeyGenerator.class);

        S3UploadService s3UploadService = new S3UploadService(
                s3Presigner,
                "munglog-media-2026",
                mediaFileValidator,
                s3KeyGenerator
        );

        long fileSize = 20L * 1024 * 1024 + 1;

        // When & Then
        assertThatThrownBy(() ->
                s3UploadService.generateUploadUrl(
                        15L,
                        "image/jpeg",
                        fileSize
                ))
                .isInstanceOf(IllegalArgumentException.class)
                .hasMessage("이미지 파일 크기는 20MiB를 초과할 수 없습니다.");

        verifyNoInteractions(s3KeyGenerator, s3Presigner);
    }
}
