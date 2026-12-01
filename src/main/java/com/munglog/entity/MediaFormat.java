package com.munglog.entity;

import lombok.Getter;
import lombok.RequiredArgsConstructor;

@Getter
@RequiredArgsConstructor
public enum MediaFormat {
    JPEG("image/jpeg", "jpg", MediaType.IMAGE),
    PNG("image/png", "png", MediaType.IMAGE),
    WEBP("image/webp", "webp", MediaType.IMAGE),
    HEIC("image/heic", "heic", MediaType.IMAGE),
    MP4("video/mp4", "mp4", MediaType.VIDEO),
    QUICKTIME("video/quicktime", "mov", MediaType.VIDEO);

    private final String contentType;
    private final String extension;
    private final MediaType mediaType;

    public static MediaFormat fromContentType(String contentType) {
        for (MediaFormat format : values()) {
            if (format.getContentType().equals(contentType)) {
                return format;
            }
        }
        throw new IllegalArgumentException("지원하지 않는 파일 형식입니다.");
    }
}
