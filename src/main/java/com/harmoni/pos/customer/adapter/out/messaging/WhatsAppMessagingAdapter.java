package com.harmoni.pos.customer.adapter.out.messaging;

import com.harmoni.pos.customer.application.port.out.MessagingPort;
import com.harmoni.pos.customer.config.WhatsAppProperties;
import lombok.extern.slf4j.Slf4j;
import org.springframework.boot.autoconfigure.condition.ConditionalOnProperty;
import org.springframework.http.HttpHeaders;
import org.springframework.http.MediaType;
import org.springframework.stereotype.Component;
import org.springframework.web.reactive.function.client.WebClient;

import java.util.Map;

@Slf4j
@Component
@ConditionalOnProperty(name = "harmoni.whatsapp.enabled", havingValue = "true")
public class WhatsAppMessagingAdapter implements MessagingPort {

    private final WebClient webClient;
    private final String phoneNumberId;

    public WhatsAppMessagingAdapter(WhatsAppProperties properties) {
        this.phoneNumberId = properties.getPhoneNumberId();
        this.webClient = WebClient.builder()
                .baseUrl(properties.getBaseUrl())
                .defaultHeader(HttpHeaders.AUTHORIZATION, "Bearer " + properties.getAccessToken())
                .build();
    }

    @Override
    public void send(String phone, String message) {
        Map<String, Object> payload = Map.of(
                "messaging_product", "whatsapp",
                "to", phone,
                "type", "text",
                "text", Map.of("body", message));
        webClient.post()
                .uri("/{phoneNumberId}/messages", phoneNumberId)
                .contentType(MediaType.APPLICATION_JSON)
                .bodyValue(payload)
                .retrieve()
                .toBodilessEntity()
                .block();
    }
}
