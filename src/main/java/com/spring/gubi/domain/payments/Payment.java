package com.spring.gubi.domain.payments;

import com.spring.gubi.domain.orders.Order;
import com.spring.gubi.dto.portone.PaymentAnnotationDTO;
import jakarta.persistence.*;
import lombok.*;

import java.time.Instant;
import java.time.LocalDateTime;
import java.time.ZoneId;

@Entity
@Table(name = "payments")
@Getter
@NoArgsConstructor(access = AccessLevel.PROTECTED)
@AllArgsConstructor(access = AccessLevel.PRIVATE)
@Builder
public class Payment {

    @Id
    @Column(name = "paymentno", nullable = false, unique = true, updatable = false)
    @SequenceGenerator(name = "SEQ_PAYMENT_GENERATOR", sequenceName = "payment_seq", allocationSize = 1)
    @GeneratedValue(strategy = GenerationType.SEQUENCE, generator = "SEQ_PAYMENT_GENERATOR")
    private Long id; // 결제 번호 (시퀀스)

    @JoinColumn(name = "fk_orderno", referencedColumnName = "orderno", nullable = false)
    @ManyToOne(fetch = FetchType.LAZY)
    private Order order; // 주문 번호 (FK)

    @Column(name = "imp_uid")
    private String impUid; // 포트원 거래고유번호

    @Column(name = "merchant_uid", nullable = false, unique = true, updatable = false)
    private String merchantUid; // 고객사 주문번호 ('order_{orderno}_{attempt}')

    @Column(name = "amount", nullable = false)
    private Long amount; // 결제금액

    @Column(name = "attempt", nullable = false)
    private int attempt; // 결제시도 횟수

    @Column(name = "status", nullable = false)
    @Enumerated(EnumType.STRING)
    @Builder.Default
    private PaymentStatus status = PaymentStatus.READY; // 결제상태 (ENUM: READY, PAID, CANCELLED, FAILED)

    @Column(name = "created_at")
    @Builder.Default
    private LocalDateTime createdAt = LocalDateTime.now(); // 생성시각

    @Column(name = "paid_at")
    private LocalDateTime paidAt; // 결제시각

    @Column(name = "failed_at")
    private LocalDateTime failedAt; // 실패시각

    @Column(name = "cancelled_at")
    private LocalDateTime cancelledAt; // 취소시각

    @Column(name = "fail_reason")
    private String failReason; // 실패사유

    @Column(name = "cancel_reason")
    private String cancelReason; // 취소사유

    // 결제 진행 완료시 웹훅 정보로 업데이트
    public void processPayment(PaymentAnnotationDTO paymentDTO) {
        this.impUid = paymentDTO.getImpUid();
        this.status = paymentDTO.getStatus();
        if(paymentDTO.getPaidAt() != 0) {
            this.paidAt = Instant.ofEpochSecond(paymentDTO.getPaidAt())
                    .atZone(ZoneId.of("Asia/Seoul"))
                    .toLocalDateTime();
        }
        if(paymentDTO.getFailedAt() != 0) {
            this.failedAt = Instant.ofEpochSecond(paymentDTO.getFailedAt())
                    .atZone(ZoneId.of("Asia/Seoul"))
                    .toLocalDateTime();
        }
        if(paymentDTO.getCancelledAt() != 0) {
            this.cancelledAt = Instant.ofEpochSecond(paymentDTO.getCancelledAt())
                    .atZone(ZoneId.of("Asia/Seoul"))
                    .toLocalDateTime();
        }
        this.failReason = paymentDTO.getFailReason();
        this.cancelReason = paymentDTO.getCancelReason();
    }
}
