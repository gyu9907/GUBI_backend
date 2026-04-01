package com.spring.gubi.dto.portone;

import lombok.Getter;

@Getter
public class PortOneWebhookRequest {
    private String imp_uid;
    private String merchant_uid;
    private String status;
}
