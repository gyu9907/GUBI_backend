package com.spring.gubi.domain.payments;

import com.fasterxml.jackson.annotation.JsonCreator;

public enum PaymentStatus {
    READY,     // 미결제
    PAID,      // 결제완료
    CANCELLED, // 결제취소
    FAILED,    // 결제실패
    UNKNOWN;   // 응답해석불가

    // 포트원의 소문자 응답을 대문자로 만들기
    // json -> 객체
    @JsonCreator
    public static PaymentStatus forValue(String value) {

        if (value == null) return UNKNOWN;

        try {
            return valueOf(value.toUpperCase());
        }
        catch (Exception e) {
            return UNKNOWN;
        }
    }
}
