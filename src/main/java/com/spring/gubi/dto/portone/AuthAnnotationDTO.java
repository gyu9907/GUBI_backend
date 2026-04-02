package com.spring.gubi.dto.portone;

import com.fasterxml.jackson.annotation.JsonProperty;
import lombok.Getter;

/**
 * 포트원 액세스 토큰 발급 DTO
 * 포트원에 액세스 토큰을 요청했을 때 받는 응답 데이터
 */
@Getter
public class AuthAnnotationDTO {

    @JsonProperty("access_token")
    private String accessToken;

    @JsonProperty("expired_at")
    private int expiredAt;

    private int now;
}
