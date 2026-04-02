package com.spring.gubi.service.carts;

import com.spring.gubi.config.PortOneProperties;
import com.spring.gubi.dto.portone.AuthAnnotationDTO;
import com.spring.gubi.dto.portone.GetAccessTokenRequest;
import com.spring.gubi.dto.portone.PaymentAnnotationDTO;
import com.spring.gubi.dto.portone.PortOneApiResponse;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.core.ParameterizedTypeReference;
import org.springframework.http.MediaType;
import org.springframework.http.ResponseEntity;
import org.springframework.stereotype.Service;
import org.springframework.web.client.RestClient;

@Slf4j
@Service
@RequiredArgsConstructor
public class PortOneService {

    private final PortOneProperties portOneProperties;

    public String getAccessToken() {
        RestClient restClient = RestClient.create();

        GetAccessTokenRequest getAccessTokenRequest = GetAccessTokenRequest.builder()
                .impKey(portOneProperties.getImpKey())
                .impSecret(portOneProperties.getImpSecret())
                .build();

        ResponseEntity<PortOneApiResponse<AuthAnnotationDTO>> result = restClient.post()
                .uri(portOneProperties.getImpUriBase() + "/users/getToken")
                .contentType(MediaType.APPLICATION_JSON)
                .body(getAccessTokenRequest)
                .retrieve()
                .toEntity(new ParameterizedTypeReference<PortOneApiResponse<AuthAnnotationDTO>>() {});

        if (result.getBody() == null || result.getBody().getResponse() == null) {
            // TODO: 에러 예외 처리할 것
            return null;
        }

        log.info("PortOne accessToken: {}", result.getBody().getResponse().getAccessToken());
        return result.getBody().getResponse().getAccessToken();
    }

    public PaymentAnnotationDTO getPayment(String accessToken, String impUid) {
        RestClient restClient = RestClient.create();

        String uri = portOneProperties.getImpUriBase() + "/payments/" + impUid
                + "?include_sandbox=" + portOneProperties.getImpIncludeSandbox();

        ResponseEntity<PortOneApiResponse<PaymentAnnotationDTO>> result = restClient.post()
                .uri(uri)
                .contentType(MediaType.APPLICATION_JSON)
                .header("Authorization", "Bearer " + accessToken)
                .retrieve()
                .toEntity(new ParameterizedTypeReference<PortOneApiResponse<PaymentAnnotationDTO>>() {});

        if (result.getBody() == null || result.getBody().getResponse() == null) {
            // TODO: 에러 예외 처리할 것
            return null;
        }

        log.info("PortOne payment: {}", result.getBody().getResponse());
        return result.getBody().getResponse();
    }
}
