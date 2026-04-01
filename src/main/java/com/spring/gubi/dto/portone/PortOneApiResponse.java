package com.spring.gubi.dto.portone;

import lombok.Getter;

@Getter
public class PortOneApiResponse<T> {
    private int code;
    private String message;
    private T response;
}
