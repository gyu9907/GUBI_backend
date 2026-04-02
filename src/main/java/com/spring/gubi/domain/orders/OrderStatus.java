package com.spring.gubi.domain.orders;

public enum OrderStatus {
    CREATED,          // 주문 생성
    EXPIRED,          // 결제하지 않고 만료된 주문
    CANCELLED,        // 주문 취소
    PREPARING,        // 상품 준비중
    SHIPPING,         // 배송중
    DELIVERED,        // 배송완료
    CONFIRMED,        // 구매확정
    REFUND_REQUESTED, // 환불 요청
    REFUNDED          // 환불 완료
}