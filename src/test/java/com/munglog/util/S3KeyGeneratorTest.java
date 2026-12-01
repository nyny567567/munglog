package com.munglog.util;

import com.munglog.entity.MediaFormat;
import org.junit.jupiter.api.Test;

import java.util.UUID;

import static org.assertj.core.api.Assertions.assertThat;
import static org.assertj.core.api.Assertions.assertThatThrownBy;

public class S3KeyGeneratorTest {

    private final S3KeyGenerator s3KeyGenerator = new S3KeyGenerator();

    @Test
    void succeedsWhenMemberIdAndFormatAreValid() {

        // Given
        Long memberId = 15L;
        MediaFormat format = MediaFormat.JPEG;

        // When
        String result = s3KeyGenerator.generate(memberId, format);

        // Then
        assertThat(result)
                .startsWith("members/15/")
                .endsWith(".jpg");

        String uuid = result.substring(
                "members/15/".length(),
                result.length() - ".jpg".length()
        );

        assertThat(UUID.fromString(uuid).toString()).isEqualTo(uuid);
    }

    @Test
    void generatesDifferentKeysWhenCalledMultipleTimes() {

        // Given
        Long memberId = 15L;
        MediaFormat format = MediaFormat.JPEG;

        // When
        String firstKey = s3KeyGenerator.generate(memberId, format);
        String secondKey = s3KeyGenerator.generate(memberId, format);

        // Then
        assertThat(firstKey).isNotEqualTo(secondKey);
    }

    @Test
    void failsWhenMemberIdIsNull() {

        // Given
        Long memberId = null;
        MediaFormat format = MediaFormat.JPEG;

        // When & Then
        assertThatThrownBy(() -> s3KeyGenerator.generate(memberId, format))
                .isInstanceOf(IllegalArgumentException.class)
                .hasMessage("유효하지 않은 회원 ID입니다.");
    }

    @Test
    void failsWhenMemberIdIsZero() {

        // Given
        Long memberId = 0L;
        MediaFormat format = MediaFormat.JPEG;

        // When & Then
        assertThatThrownBy(() -> s3KeyGenerator.generate(memberId, format))
                .isInstanceOf(IllegalArgumentException.class)
                .hasMessage("유효하지 않은 회원 ID입니다.");
    }

    @Test
    void failsWhenMemberIdIsNegative() {

        // Given
        Long memberId = -1L;
        MediaFormat format = MediaFormat.JPEG;

        // When & Then
        assertThatThrownBy(() -> s3KeyGenerator.generate(memberId, format))
                .isInstanceOf(IllegalArgumentException.class)
                .hasMessage("유효하지 않은 회원 ID입니다.");
    }

    @Test
    void failsWhenFormatIsNull() {

        // Given
        Long memberId = 15L;
        MediaFormat format = null;

        // When & Then
        assertThatThrownBy(() -> s3KeyGenerator.generate(memberId, format))
                .isInstanceOf(IllegalArgumentException.class)
                .hasMessage("파일 형식은 필수입니다.");
    }
}
