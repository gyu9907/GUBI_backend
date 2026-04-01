package com.spring.gubi.dto.portone;

import com.fasterxml.jackson.annotation.JsonProperty;
import lombok.Getter;

@Getter
public class AuthAnnotationDTO {

    @JsonProperty("access_token")
    private String accessToken;

    @JsonProperty("expired_at")
    private int expiredAt;

    private int now;
}
