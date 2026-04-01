package com.spring.gubi.config;

import lombok.Getter;
import lombok.Setter;
import org.springframework.boot.context.properties.ConfigurationProperties;
import org.springframework.stereotype.Component;

@Getter
@Setter
@Component
@ConfigurationProperties(prefix = "spring.portone")
public class PortOneProperties {
    private String impKey;            // API Key
    private String impSecret;         // API Secret
    private String impUriBase;        // 결제 API URI
    private String impIncludeSandbox; // 결제 API로 조회 시 테스트 결제 포함 여부
}
