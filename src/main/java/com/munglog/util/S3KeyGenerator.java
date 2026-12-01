package com.munglog.util;

import com.munglog.entity.MediaFormat;
import org.springframework.stereotype.Component;

import java.util.UUID;

@Component
public class S3KeyGenerator {

    public String generate(Long memberId, MediaFormat format) {
        if (memberId == null || memberId <= 0) {
            throw new IllegalArgumentException("유효하지 않은 회원 ID입니다.");
        }

        if (format == null) {
            throw new IllegalArgumentException("파일 형식은 필수입니다.");
        }

        String uuid = UUID.randomUUID().toString();

        return "members/" + memberId + "/" + uuid + "." + format.getExtension();

    }
}
