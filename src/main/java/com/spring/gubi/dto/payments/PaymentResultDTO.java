package com.spring.gubi.dto.payments;

import com.spring.gubi.domain.payments.PaymentStatus;
import lombok.Builder;
import lombok.Getter;

/**
 * 결제 결과 DTO
 * 결제 후 주문을 수정하기 위한 객체
 * 내부 서비스간 데이터 전달
 */
@Getter
@Builder
public class PaymentResultDTO {
    private PaymentStatus paymentStatus;
    private Long orderNo;
}
