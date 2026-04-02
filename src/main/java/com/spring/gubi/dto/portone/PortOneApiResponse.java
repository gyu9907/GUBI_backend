package com.spring.gubi.dto.portone;

import lombok.Getter;

/**
 * 포트원 응답
 * @param <T> 응답 데이터
 */
@Getter
public class PortOneApiResponse<T> {
    private int code;
    private String message;
    private T response;
}
