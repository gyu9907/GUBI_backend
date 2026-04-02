package com.spring.gubi.dto.portone;

import com.fasterxml.jackson.annotation.JsonProperty;
import lombok.Getter;

/**
 * 포트원 웹훅 요청
 * 포트원에서 서버로 전달되는 웹훅 데이터
 */
@Getter
public class PortOneWebhookRequest {

    @JsonProperty("imp_uid")
    private String impUid;      // 포트원 거래고유번호

    @JsonProperty("merchant_uid")
    private String merchantUid; // 고객사 주문번호

    private String status;      // 결제 상태
}
