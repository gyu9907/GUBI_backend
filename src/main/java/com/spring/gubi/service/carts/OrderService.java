package com.spring.gubi.service.carts;

import com.spring.gubi.config.error.exception.*;
import com.spring.gubi.domain.carts.Cart;
import com.spring.gubi.domain.orders.Order;
import com.spring.gubi.domain.orders.OrderDetail;
import com.spring.gubi.domain.orders.OrderStatus;
import com.spring.gubi.domain.product.Option;
import com.spring.gubi.domain.users.Delivery;
import com.spring.gubi.domain.users.User;
import com.spring.gubi.dto.carts.CartReferenceDTO;
import com.spring.gubi.dto.payments.PaymentResultDTO;
import com.spring.gubi.dto.orders.*;
import com.spring.gubi.repository.carts.CartRepository;
import com.spring.gubi.repository.carts.OrderRepository;
import com.spring.gubi.repository.users.DeliveryRepository;
import com.spring.gubi.repository.users.UserRepository;
import com.spring.gubi.util.AES256;
import com.spring.gubi.util.Pagination;
import com.spring.gubi.util.PagingUtil;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.data.domain.Page;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.time.LocalDateTime;
import java.util.ArrayList;
import java.util.List;

@Slf4j
@Service
@RequiredArgsConstructor
public class OrderService {

    private final OrderRepository orderRepository;
    private final UserRepository userRepository;
    private final CartRepository cartRepository;
    private final DeliveryRepository deliveryRepository;
    private final PaymentService paymentService;

    private final AES256 aes256;

    @Transactional(readOnly = true)
    public GetOrderResponse getOrdersByUser_Userid(String userId, GetOrderRequest request) {
        Page<Order> orders = orderRepository.findByUser_UseridAndStatusIn(userId, request.getStatuses(), request.getPageable())
                .orElseThrow();
        Pagination pagination = PagingUtil.getPagination(orders, 5);
        return new GetOrderResponse(orders, pagination);
    }

    public GetOneOrderResponse getOrdersById(String userId, Long id) {
        Order order = orderRepository.findByIdAndUser_Userid(id, userId).orElseThrow(OrderNotFoundException::new);
        return new GetOneOrderResponse(order);
    }

    @Transactional
    public AddOrderResponse saveOrder(String userId, AddOrderRequest request) {
        User user = userRepository.findByUserid(userId)
                .orElseThrow(UserNotFondException::new);

        Delivery delivery = deliveryRepository.findByIdAndUser_Id(request.getDeliveryNo(), user.getId())
                .orElseThrow(DeliveryNotFoundException::new);

        List<Cart> carts = cartRepository.findByIdInAndUser_Userid(request.getCartNoList(), userId);
        // 장바구니가 모두 존재하는지 확인
        if (carts.size() != request.getCartNoList().size()) {
            throw new CartNotFoundException();
        }

        // 상품 재고 차감
        carts.forEach(cart -> {
            Option option = cart.getOption();
            option.decreaseCnt(cart.getCnt());
        });

        // 사용자 포인트 차감
        user.usePoint(request.getUsePoint());

        Order order = orderRepository.save(request.toEntity(user, delivery, carts));

        // 결제 조회 후 포트원 API 전용 주문 번호 생성

        int attempt = paymentService.getPaymentAttempt(order.getId()) + 1;

        String merchantUid = "order_" + order.getId() + "_" + attempt;

        paymentService.savePayment(order, merchantUid, order.getTotalPrice() - order.getUsePoint(), attempt);

        return new AddOrderResponse(order.getId(), merchantUid);
    }

    @Transactional
    public void updateOrderStatus(String userId, Long id, UpdateOrderStatusRequest request) {
        Order order = orderRepository.findByIdAndUser_Userid(id, userId).orElseThrow(OrderNotFoundException::new);
        order.updateStatus(request.getStatus());
    }

    @Transactional
    public void updateOrderDeliveryDate(String userId, Long id, UpdateOrderDeliveryDateRequest request) {
        Order order = orderRepository.findByIdAndUser_Userid(id, userId).orElseThrow(OrderNotFoundException::new);
        order.updateDeliveryDate(request);
    }

    @Transactional
    public void deleteOrder(String userId, Long id) {
        Order order = orderRepository.findByIdAndUser_Userid(id, userId).orElseThrow(OrderNotFoundException::new);
        orderRepository.delete(order);
    }

    public GetUserDetailForOrderResponse getUserDetailForOrder(String userId) {
        User user = userRepository.findByUserid(userId).orElseThrow(UserNotFondException::new);
        try {
            return GetUserDetailForOrderResponse.builder()
                    .name(user.getName())
                    .email(aes256.decrypt(user.getEmail()))
                    .tel(aes256.decrypt(user.getTel()))
                    .point(user.getPoint())
                    .build();
        } catch (Exception e) {
            throw new RuntimeException(e); // TODO: 주문 조회 시 이메일, 전화번호 AES decrypt 비즈니스 오류 처리
        }
    }

    @Transactional
    public List<CartReferenceDTO> updateOrderStatus(PaymentResultDTO paymentResultDTO) {

        List<CartReferenceDTO> cartRefs = new ArrayList<>();

        switch (paymentResultDTO.getPaymentStatus()) {
            case PAID -> {
                Order order = orderRepository.findById(paymentResultDTO.getOrderNo()).orElseThrow(OrderNotFoundException::new);
                order.updateStatus(OrderStatus.PREPARING);

                // 장바구니에서 삭제하기 위해 장바구니 번호를 리스트에 저장
                List<OrderDetail> orderDetails = order.getOrderDetails();
                for (OrderDetail orderDetail : orderDetails) {
                    cartRefs.add(
                            CartReferenceDTO.builder()
                            .cartNo(orderDetail.getOriginCartNo())
                            .build()
                    );
                }
            }
            case CANCELLED -> {
                Order order = orderRepository.findById(paymentResultDTO.getOrderNo()).orElseThrow(OrderNotFoundException::new);
                order.updateStatus(OrderStatus.CANCELLED); // 주문을 취소 처리 (장바구니는 그대로 남아 있음)
            }
            case FAILED -> {
                orderRepository.deleteById(paymentResultDTO.getOrderNo()); // 주문을 삭제 (장바구니는 그대로 남아 있음)
            }
        }

        return cartRefs;
    }

    @Transactional
    public void expireOrders() {
        LocalDateTime threshold = LocalDateTime.now().minusMinutes(10); // 주문 만료 기한: 10분

        // threshold 지난 주문 만료(EXPIRED) 처리
        int count = orderRepository.bulkExpireOrders(
                OrderStatus.EXPIRED,
                OrderStatus.CREATED,
                threshold
        );

        log.info("만료 처리된 주문 수: {}", count);
    }

    @Transactional
    public void deleteExpiredOrders() {
        LocalDateTime threshold = LocalDateTime.now().minusMonths(1); // 만료된 주문 삭제 기한: 한 달

        // 만료된 주문 삭제
        int count = orderRepository.bulkDeleteExpiredOrders(
                OrderStatus.EXPIRED,
                threshold
        );

        log.info("만료 후 한 달이 경과하여 삭제된 주문 수: {}", count);
    }
}
