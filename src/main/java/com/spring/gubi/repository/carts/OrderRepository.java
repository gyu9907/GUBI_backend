package com.spring.gubi.repository.carts;

import com.spring.gubi.domain.orders.Order;
import com.spring.gubi.domain.orders.OrderStatus;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Modifying;
import org.springframework.data.jpa.repository.Query;
import org.springframework.stereotype.Repository;

import java.time.LocalDateTime;
import java.util.List;
import java.util.Optional;

@Repository
public interface OrderRepository extends JpaRepository<Order, Long> {

    @Query("SELECT o FROM Order o JOIN FETCH o.delivery JOIN FETCH o.orderDetails od JOIN FETCH od.option op JOIN FETCH op.product p WHERE o.user.userid = :userId AND o.status IN :statuses")
    Optional<Page<Order>> findByUser_UseridAndStatusIn(String userId, List<OrderStatus> statuses, Pageable pageable);

    @Query("SELECT o FROM Order o JOIN FETCH o.delivery JOIN FETCH o.orderDetails od JOIN FETCH od.option op JOIN FETCH op.product p WHERE o.id = :orderNo AND o.user.userid = :userId")
    Optional<Order> findByIdAndUser_Userid(Long orderNo, String userId);

    @Modifying
    @Query("UPDATE Order o SET o.status = :expired WHERE o.status = :created AND o.orderday <= :threshold")
    int bulkExpireOrders(OrderStatus expired, OrderStatus created, LocalDateTime threshold);

    @Modifying
    @Query("DELETE FROM Order o WHERE o.status = :expired AND o.orderday <= :threshold")
    int bulkDeleteExpiredOrders(OrderStatus expired, LocalDateTime threshold);
}
