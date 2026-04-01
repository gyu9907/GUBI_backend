package com.spring.gubi.controller.orders;

import com.fasterxml.jackson.databind.ObjectMapper;
import com.jayway.jsonpath.JsonPath;
import com.spring.gubi.config.error.ErrorCode;
import com.spring.gubi.domain.carts.Cart;
import com.spring.gubi.domain.orders.OrderStatus;
import com.spring.gubi.domain.product.Option;
import com.spring.gubi.domain.users.*;
import com.spring.gubi.dto.orders.AddOrderRequest;
import com.spring.gubi.dto.orders.UpdateOrderStatusRequest;
import com.spring.gubi.dto.users.RegisterRequest;
import com.spring.gubi.repository.carts.CartRepository;
import com.spring.gubi.repository.products.OptionRepository;
import com.spring.gubi.repository.users.UserRepository;
import com.spring.gubi.repository.users.DeliveryRepository;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.Test;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.autoconfigure.web.servlet.AutoConfigureMockMvc;
import org.springframework.boot.test.context.SpringBootTest;
import org.springframework.http.MediaType;
import org.springframework.mock.web.MockCookie;
import org.springframework.test.context.ActiveProfiles;
import org.springframework.test.context.TestPropertySource;
import org.springframework.test.web.servlet.MockMvc;
import org.springframework.test.web.servlet.MvcResult;
import org.springframework.transaction.annotation.Transactional;

import java.util.ArrayList;
import java.util.List;

import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.*;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.jsonPath;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.status;

@SpringBootTest
@AutoConfigureMockMvc
@Transactional
@ActiveProfiles("test")
@TestPropertySource(properties = {
        "jwt.secret=TestKeyJSDFKJLkjlkjlksjfdlkjflskdjSff"
})
public class OrderControllerTest {

    private static final Logger log = LoggerFactory.getLogger(OrderControllerTest.class);
    @Autowired
    private MockMvc mockMvc;

    @Autowired
    private UserRepository userRepository;

    @Autowired
    private CartRepository cartRepository;

    @Autowired
    private OptionRepository optionRepository;

    @Autowired
    private DeliveryRepository deliveryRepository;

    private User user;
    private Delivery delivery;
    private Cart cart1;
    private Cart cart2;
    private Cart cart3; // 수량 5000000개
    private Option option1;
    private Option option2;
    private Long notExistId = -1L; // 존재하지 않는 일련번호
    private MockCookie accessTokenCookie;

    @BeforeEach
    void setUp() throws Exception {

        RegisterRequest registerRequest = RegisterRequest.builder()
                .userid("hong123")
                .password("password123!")
                .name("홍길동")
                .birth("19990521")
                .email("hong@example.com")
                .tel("01012345678")
                .zipcode("06236")
                .address("서울특별시 강남구 테헤란로")
                .detailAddress("101동 1001호")
                .build();

        ObjectMapper objectMapper = new ObjectMapper();
        String json = objectMapper.writeValueAsString(registerRequest);

        MvcResult result = mockMvc.perform(post("/api/user/register")
                        .contentType(MediaType.APPLICATION_JSON)
                        .content(json))
                .andExpect(status().isOk())
                .andReturn();

        this.user = userRepository.findByUserid("hong123").orElseThrow();

        String response = result.getResponse().getContentAsString();
        String accessToken = JsonPath.read(response, "$.accessToken");

        // 쿠키로 저장
        accessTokenCookie = new MockCookie("accessToken", accessToken);
        accessTokenCookie.setHttpOnly(true);

        user.addPoint(1000);
        this.user = userRepository.save(user);

        this.delivery = Delivery.builder()
                .user(user)
                .address(user.getAddress())
                .deliveryName("테스트 배송지")
                .receiver("테스트 수령인")
                .receiverTel("01012341234")
                .isDefault(DeliveryDefault.DEFAULT)
                .build();

        this.delivery = deliveryRepository.save(delivery);

        this.option1 = optionRepository.findById(1L).orElseThrow();

        this.option2 = optionRepository.findById(2L).orElseThrow();

        Cart testCart = Cart.builder()
                .user(user)
                .option(option1)
                .cnt(1)
                .build();

        this.cart1 = cartRepository.save(testCart);

        testCart = Cart.builder()
                .user(user)
                .option(option2)
                .cnt(2)
                .build();

        this.cart2 = cartRepository.save(testCart);

        testCart = Cart.builder()
                .user(user)
                .option(option2)
                .cnt(5000000)
                .build();

        this.cart3 = cartRepository.save(testCart);

        log.info("테스트 데이터 입력 완료");
    }

    @DisplayName("주문 등록 성공 201 반환")
    @Test
    void 주문_등록_성공() throws Exception {
        List<Long> cartNoList = new ArrayList<>();
        cartNoList.add(cart1.getId());
        cartNoList.add(cart2.getId());

        AddOrderRequest request = AddOrderRequest.builder()
                .deliveryNo(delivery.getId())
                .usePoint(10)
                .status(OrderStatus.ORDER_COMPLETED)
                .cartNoList(cartNoList)
                .build();

        ObjectMapper objectMapper = new ObjectMapper();
        String json = objectMapper.writeValueAsString(request);

        log.info("주문 등록 성공 테스트 시작");

        mockMvc.perform(post("/api/orders")
                        .cookie(accessTokenCookie)
                        .contentType(MediaType.APPLICATION_JSON)
                        .content(json))
                .andExpect(status().isCreated())
                .andExpect(jsonPath("$.orderNo").isNumber());
    }

    @DisplayName("주문 등록 실패 존재하지 않는 장바구니 404 반환")
    @Test
    void 주문_등록_실패_존재하지_않는_장바구니() throws Exception {
        List<Long> cartNoList = new ArrayList<>();
        cartNoList.add(notExistId);
        cartNoList.add(cart2.getId());

        AddOrderRequest request = AddOrderRequest.builder()
                .deliveryNo(delivery.getId())
                .usePoint(10)
                .status(OrderStatus.ORDER_COMPLETED)
                .cartNoList(cartNoList)
                .build();

        ObjectMapper objectMapper = new ObjectMapper();
        String json = objectMapper.writeValueAsString(request);

        log.info("주문 등록 실패 존재하지 않는 장바구니 테스트 시작");

        mockMvc.perform(post("/api/orders")
                        .cookie(accessTokenCookie)
                        .contentType(MediaType.APPLICATION_JSON)
                        .content(json))
                .andExpect(status().isNotFound())
                .andExpect(jsonPath("$.message").value(ErrorCode.CART_NOT_FOUND.getMessage()));
    }

    @DisplayName("주문 등록 실패 포인트 잔액 부족 400 반환")
    @Test
    void 주문_등록_실패_포인트_잔액_부족() throws Exception {
        List<Long> cartNoList = new ArrayList<>();
        cartNoList.add(cart1.getId());
        cartNoList.add(cart2.getId());

        AddOrderRequest request = AddOrderRequest.builder()
                .deliveryNo(delivery.getId())
                .usePoint(999999999)
                .status(OrderStatus.ORDER_COMPLETED)
                .cartNoList(cartNoList)
                .build();

        ObjectMapper objectMapper = new ObjectMapper();
        String json = objectMapper.writeValueAsString(request);

        log.info("주문 등록 실패 포인트 잔액 부족 테스트 시작");

        mockMvc.perform(post("/api/orders")
                        .cookie(accessTokenCookie)
                        .contentType(MediaType.APPLICATION_JSON)
                        .content(json))
                .andExpect(status().isBadRequest())
                .andExpect(jsonPath("$.message").value(ErrorCode.INSUFFICIENT_POINT_BALANCE.getMessage()));
    }

    @DisplayName("주문 등록 실패 존재하지 않는 배송지 404 반환")
    @Test
    void 주문_등록_실패_존재하지_않는_배송지() throws Exception {
        List<Long> cartNoList = new ArrayList<>();
        cartNoList.add(cart1.getId());
        cartNoList.add(cart2.getId());

        AddOrderRequest request = AddOrderRequest.builder()
                .deliveryNo(notExistId)
                .usePoint(10)
                .status(OrderStatus.ORDER_COMPLETED)
                .cartNoList(cartNoList)
                .build();

        ObjectMapper objectMapper = new ObjectMapper();
        String json = objectMapper.writeValueAsString(request);

        log.info("주문 등록 실패 존재하지 않는 배송지 테스트 시작");

        mockMvc.perform(post("/api/orders")
                        .cookie(accessTokenCookie)
                        .contentType(MediaType.APPLICATION_JSON)
                        .content(json))
                .andExpect(status().isNotFound())
                .andExpect(jsonPath("$.message").value(ErrorCode.DELIVERY_NOT_FOUND.getMessage()));
    }

    @DisplayName("주문 등록 실패 상품 재고 부족 400 반환")
    @Test
    void 주문_등록_실패_상품_재고_부족() throws Exception {
        List<Long> cartNoList = new ArrayList<>();
        cartNoList.add(cart1.getId());
        cartNoList.add(cart2.getId());
        cartNoList.add(cart3.getId());

        AddOrderRequest request = AddOrderRequest.builder()
                .deliveryNo(delivery.getId())
                .usePoint(10)
                .status(OrderStatus.ORDER_COMPLETED)
                .cartNoList(cartNoList)
                .build();

        ObjectMapper objectMapper = new ObjectMapper();
        String json = objectMapper.writeValueAsString(request);

        log.info("주문 등록 실패 상품 재고 부족 테스트 시작");

        mockMvc.perform(post("/api/orders")
                        .cookie(accessTokenCookie)
                        .contentType(MediaType.APPLICATION_JSON)
                        .content(json))
                .andExpect(status().isBadRequest())
                .andExpect(jsonPath("$.message").value(ErrorCode.OUT_OF_STOCK.getMessage()));
    }

    @DisplayName("주문 조회 성공 200 반환")
    @Test
    void 주문_조회_성공() throws Exception {

        log.info("주문 조회 성공 테스트 시작");

        mockMvc.perform(get("/api/orders")
                        .cookie(accessTokenCookie))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.orders").isArray());
    }

    @DisplayName("주문 한 개 조회 성공 200 반환")
    @Test
    void 주문_한_개_조회_성공() throws Exception {
        // 주문 등록
        List<Long> cartNoList = new ArrayList<>();
        cartNoList.add(cart1.getId());
        cartNoList.add(cart2.getId());

        AddOrderRequest addRequest = AddOrderRequest.builder()
                .deliveryNo(delivery.getId())
                .usePoint(10)
                .status(OrderStatus.ORDER_COMPLETED)
                .cartNoList(cartNoList)
                .build();

        ObjectMapper objectMapper = new ObjectMapper();
        String json = objectMapper.writeValueAsString(addRequest);

        MvcResult result = mockMvc.perform(post("/api/orders")
                        .cookie(accessTokenCookie)
                        .contentType(MediaType.APPLICATION_JSON)
                        .content(json))
                .andExpect(status().isCreated())
                .andReturn();

        String response = result.getResponse().getContentAsString();
        int orderNo = JsonPath.read(response, "$.orderNo");

        // 주문 한 개 조회 시작
        log.info("주문 한 개 조회 성공 테스트 시작");

        mockMvc.perform(get("/api/orders/"+orderNo)
                        .cookie(accessTokenCookie))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.order.id").isNumber());
    }

    @DisplayName("주문 상태 수정 성공 200 반환")
    @Test
    void 주문_상태_수정_성공() throws Exception {
        // 주문 등록
        List<Long> cartNoList = new ArrayList<>();
        cartNoList.add(cart1.getId());
        cartNoList.add(cart2.getId());

        AddOrderRequest addRequest = AddOrderRequest.builder()
                .deliveryNo(delivery.getId())
                .usePoint(10)
                .status(OrderStatus.ORDER_COMPLETED)
                .cartNoList(cartNoList)
                .build();

        ObjectMapper objectMapper = new ObjectMapper();
        String json = objectMapper.writeValueAsString(addRequest);

        MvcResult result = mockMvc.perform(post("/api/orders")
                        .cookie(accessTokenCookie)
                        .contentType(MediaType.APPLICATION_JSON)
                        .content(json))
                .andExpect(status().isCreated())
                .andReturn();

        String response = result.getResponse().getContentAsString();
        int orderNo = JsonPath.read(response, "$.orderNo");

        // 주문 상태 수정
        UpdateOrderStatusRequest request = UpdateOrderStatusRequest.builder()
                .status(OrderStatus.SHIPPING)
                .build();

        json = objectMapper.writeValueAsString(request);

        log.info("주문 상태 수정 성공 테스트 시작");

        mockMvc.perform(put("/api/orders/"+orderNo+"/status")
                        .cookie(accessTokenCookie)
                        .contentType(MediaType.APPLICATION_JSON)
                        .content(json))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.message").value("주문상태 수정이 완료되었습니다."));
    }

    @DisplayName("주문 상태 수정 실패 존재하지 않는 주문 404 반환")
    @Test
    void 주문_상태_수정_실패_존재하지_않는_주문() throws Exception {

        // 주문 상태 수정
        UpdateOrderStatusRequest request = UpdateOrderStatusRequest.builder()
                .status(OrderStatus.SHIPPING)
                .build();

        ObjectMapper objectMapper = new ObjectMapper();
        String json = objectMapper.writeValueAsString(request);

        log.info("주문 상태 수정 실패 존재하지 않는 주문 테스트 시작");

        mockMvc.perform(put("/api/orders/"+notExistId+"/status")
                        .cookie(accessTokenCookie)
                        .contentType(MediaType.APPLICATION_JSON)
                        .content(json))
                .andExpect(status().isNotFound())
                .andExpect(jsonPath("$.message").value(ErrorCode.ORDER_NOT_FOUND.getMessage()));
    }

    @DisplayName("주문 배송일자 수정 성공 200 반환")
    @Test
    void 주문_배송일자_수정_성공() throws Exception {
        // 주문 등록
        List<Long> cartNoList = new ArrayList<>();
        cartNoList.add(cart1.getId());
        cartNoList.add(cart2.getId());

        AddOrderRequest addRequest = AddOrderRequest.builder()
                .deliveryNo(delivery.getId())
                .usePoint(10)
                .status(OrderStatus.ORDER_COMPLETED)
                .cartNoList(cartNoList)
                .build();

        ObjectMapper objectMapper = new ObjectMapper();
        String json = objectMapper.writeValueAsString(addRequest);

        MvcResult result = mockMvc.perform(post("/api/orders")
                        .cookie(accessTokenCookie)
                        .contentType(MediaType.APPLICATION_JSON)
                        .content(json))
                .andExpect(status().isCreated())
                .andReturn();

        String response = result.getResponse().getContentAsString();
        int orderNo = JsonPath.read(response, "$.orderNo");

        // 주문 배송일자 수정
        json = """
            {
                "deliveryDate":"2025-05-12T17:26:39"
            }
            """;

        log.info("주문 배송일자 수정 성공 테스트 시작");

        mockMvc.perform(put("/api/orders/"+orderNo+"/delivery-date")
                        .cookie(accessTokenCookie)
                        .contentType(MediaType.APPLICATION_JSON)
                        .content(json))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.message").value("배송일자 수정이 완료되었습니다."));
    }

    @DisplayName("주문 상태 수정 실패 존재하지 않는 주문 404 반환")
    @Test
    void 주문_배송일자_수정_실패_존재하지_않는_주문() throws Exception {
        String json = """
            {
                "deliveryDate":"2025-05-12T17:26:39"
            }
            """;

        log.info("주문 배송일자 수정 실패 존재하지 않는 주문 테스트 시작");

        mockMvc.perform(put("/api/orders/"+notExistId+"/status")
                        .cookie(accessTokenCookie)
                        .contentType(MediaType.APPLICATION_JSON)
                        .content(json))
                .andExpect(status().isNotFound())
                .andExpect(jsonPath("$.message").value(ErrorCode.ORDER_NOT_FOUND.getMessage()));
    }

    @DisplayName("주문 삭제 성공 200 반환")
    @Test
    void 주문_삭제_성공() throws Exception {
        // 주문 등록
        List<Long> cartNoList = new ArrayList<>();
        cartNoList.add(cart1.getId());
        cartNoList.add(cart2.getId());

        AddOrderRequest addRequest = AddOrderRequest.builder()
                .deliveryNo(delivery.getId())
                .usePoint(10)
                .status(OrderStatus.ORDER_COMPLETED)
                .cartNoList(cartNoList)
                .build();

        ObjectMapper objectMapper = new ObjectMapper();
        String json = objectMapper.writeValueAsString(addRequest);

        MvcResult result = mockMvc.perform(post("/api/orders")
                        .cookie(accessTokenCookie)
                        .contentType(MediaType.APPLICATION_JSON)
                        .content(json))
                .andExpect(status().isCreated())
                .andReturn();

        String response = result.getResponse().getContentAsString();
        int orderNo = JsonPath.read(response, "$.orderNo");

        // 주문 삭제
        log.info("주문 삭제 성공 테스트 시작");

        mockMvc.perform(delete("/api/orders/"+orderNo)
                        .cookie(accessTokenCookie))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.message").value("주문이 삭제되었습니다."));
    }

    @DisplayName("주문 삭제 실패 존재하지 않는 주문 404 반환")
    @Test
    void 주문_삭제_실패_존재하지_않는_주문() throws Exception {
        log.info("주문 삭제 실패 존재하지 않는 주문 테스트 시작");

        mockMvc.perform(delete("/api/orders/"+notExistId)
                        .cookie(accessTokenCookie))
                .andExpect(status().isNotFound())
                .andExpect(jsonPath("$.message").value(ErrorCode.ORDER_NOT_FOUND.getMessage()));

    }

    @DisplayName("주문을 위한 회원 정보 조회 성공 200 반환")
    @Test
    void 주문을_위한_회원_정보_조회_성공() throws Exception {
        log.info("주문을 위한 회원 정보 조회 성공 테스트 시작");

        mockMvc.perform(get("/api/orders/user-detail")
                        .cookie(accessTokenCookie))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.name").isString());
    }
}
