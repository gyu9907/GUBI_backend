package com.spring.gubi.dto.portone;

import com.fasterxml.jackson.annotation.JsonProperty;
import com.spring.gubi.domain.payments.PaymentStatus;
import lombok.Getter;
import lombok.ToString;

/**
 * 포트원 결제 조회 DTO
 * 포트원에 결제 정보를 조회를 요청했을 때 받는 응답 데이터
 */
@Getter
@ToString
public class PaymentAnnotationDTO {

    // 포트원 거래고유번호
    @JsonProperty("imp_uid")
    private String impUid;

    // 고객사 주문번호
    @JsonProperty("merchant_uid")
    private String merchantUid;

    // 결제금액
    private Long amount;

    // 결제상태
    private PaymentStatus status;

    // 결제시각
    @JsonProperty("paid_at")
    private Long paidAt;

    // 실패시각
    @JsonProperty("failed_at")
    private Long failedAt;

    // 취소시각
    @JsonProperty("cancelled_at")
    private Long cancelledAt;

    // 결제실패 사유
    @JsonProperty("fail_reason")
    private String failReason;

    // 결제취소 사유
    @JsonProperty("cancel_reason")
    private String cancelReason;
}
