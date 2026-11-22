package com.harmoni.pos.customer.adapter.out.messaging;

import com.harmoni.pos.customer.application.port.out.MessagingPort;
import lombok.extern.slf4j.Slf4j;
import org.springframework.boot.autoconfigure.condition.ConditionalOnProperty;
import org.springframework.stereotype.Component;

@Slf4j
@Component
@ConditionalOnProperty(name = "harmoni.whatsapp.enabled", havingValue = "false", matchIfMissing = true)
public class NoOpMessagingAdapter implements MessagingPort {

    @Override
    public void send(String phone, String message) {
        log.debug("WhatsApp delivery disabled; skipping message to {}", phone);
    }
}
