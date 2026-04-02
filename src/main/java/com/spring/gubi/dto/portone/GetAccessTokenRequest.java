package com.spring.gubi.dto.portone;

import com.fasterxml.jackson.annotation.JsonProperty;
import lombok.Builder;
import lombok.Getter;

/**
 * 포트원 액세스 토큰 요청
 */
@Getter
@Builder
public class GetAccessTokenRequest {

    @JsonProperty("imp_key")
    private String impKey;

    @JsonProperty("imp_secret")
    private String impSecret;
}
