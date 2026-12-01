package com.munglog.entity;

import org.junit.jupiter.api.Test;
import org.junit.jupiter.params.ParameterizedTest;
import org.junit.jupiter.params.provider.CsvSource;

import static org.assertj.core.api.Assertions.assertThat;
import static org.assertj.core.api.Assertions.assertThatThrownBy;

class MediaFormatTest {

    @ParameterizedTest
    @CsvSource({
            "image/jpeg, JPEG",
            "image/png, PNG",
            "image/webp, WEBP",
            "image/heic, HEIC",
            "video/mp4, MP4",
            "video/quicktime, QUICKTIME"
    })
    void succeedsWhenContentTypeIsSupported(
            String contentType, MediaFormat expected) {

        // When
        MediaFormat result = MediaFormat.fromContentType(contentType);

        // Then
        assertThat(result).isEqualTo(expected);
    }

    @Test
    void failsWhenContentTypeIsUnsupported() {

        // Given
        String contentType = "application/pdf";

        // When & Then
        assertThatThrownBy(() -> MediaFormat.fromContentType(contentType))
                .isInstanceOf(IllegalArgumentException.class)
                .hasMessage("지원하지 않는 파일 형식입니다.");
    }

    @Test
    void failsWhenContentTypeIsNull() {

        // Given
        String contentType = null;

        // When & Then
        assertThatThrownBy(() -> MediaFormat.fromContentType(contentType))
                .isInstanceOf(IllegalArgumentException.class)
                .hasMessage("지원하지 않는 파일 형식입니다.");
    }
}
