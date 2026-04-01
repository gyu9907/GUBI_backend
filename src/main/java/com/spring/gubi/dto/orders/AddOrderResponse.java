package com.spring.gubi.dto.orders;

import com.spring.gubi.domain.orders.Order;
import lombok.Getter;

@Getter
public class AddOrderResponse {
    Long orderNo;
    String merchantUid;

    public AddOrderResponse(Long orderNo, String merchantUid) {
        this.orderNo = orderNo;
        this.merchantUid = merchantUid;
    }
}
