package com.spring.gubi.dto.orders;

import com.spring.gubi.domain.users.User;
import com.spring.gubi.util.AES256;
import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Getter;
import lombok.RequiredArgsConstructor;

@Getter
@Builder
public class GetUserDetailForOrderResponse {
    String name;
    String email;
    String tel;
    int point;
}
