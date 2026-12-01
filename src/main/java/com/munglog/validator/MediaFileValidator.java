package com.munglog.validator;

import com.munglog.entity.MediaFormat;
import org.springframework.stereotype.Component;

@Component
public class MediaFileValidator {

    private static final long MAX_IMAGE_SIZE = 20L * 1024 * 1024;
    private static final long MAX_VIDEO_SIZE = 300L * 1024 * 1024;

    public MediaFormat validate(String contentType, long fileSize) {
        MediaFormat format = MediaFormat.fromContentType(contentType);
        switch (format.getMediaType()) {
            case IMAGE -> {
                validateFileSize(fileSize, MAX_IMAGE_SIZE,
                        "이미지 파일 크기는 20MiB를 초과할 수 없습니다.");
            }
            case VIDEO -> {
                validateFileSize(fileSize, MAX_VIDEO_SIZE,
                        "동영상 파일 크기는 300MiB를 초과할 수 없습니다.");
            }
        }
        return format;
    }

    private void validateFileSize(long fileSize, long maxSize, String maxSizeErrorMessage) {
        if (fileSize <= 0) {
            throw new IllegalArgumentException("파일 크기는 0보다 커야 합니다.");
        }
        if (fileSize > maxSize) {
            throw new IllegalArgumentException(maxSizeErrorMessage);
        }
    }
}
