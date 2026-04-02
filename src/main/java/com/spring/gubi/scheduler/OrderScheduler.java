package com.spring.gubi.scheduler;

import com.spring.gubi.service.carts.OrderService;
import lombok.RequiredArgsConstructor;
import org.springframework.scheduling.annotation.Scheduled;
import org.springframework.stereotype.Component;

/**
 * 만료된 주문 관리 스케줄러
 */
@Component
@RequiredArgsConstructor
public class OrderScheduler {
    private final OrderService orderService;

    /**
     * 생성 후 결제되지 않고 10분 이상 지난 주문 만료 처리
     */
    @Scheduled(cron = "0 * * * * *")
    public void expireOrders() {
        orderService.expireOrders();
    }

    /**
     * 만료된 지 한 달 이상 지난 주문을 삭제
     */
    @Scheduled(cron = "0 0 5 * * *")
    public void deleteExpiredOrders() {
        orderService.deleteExpiredOrders();
    }

}
