package com.spring.gubi.dto.carts;

import lombok.Builder;
import lombok.Getter;

/**
 * 장바구니 번호 DTO
 * 주문 완료 후 삭제할 장바구니 목록을 담기 위한 객체
 * 내부 서비스간 데이터 전달
 */
@Getter
@Builder
public class CartReferenceDTO {
    Long cartNo;
}
