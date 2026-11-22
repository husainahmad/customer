package com.harmoni.pos.customer.config;

import lombok.Data;
import org.springframework.boot.context.properties.ConfigurationProperties;
import org.springframework.stereotype.Component;

@Component
@Data
@ConfigurationProperties(prefix = "harmoni.whatsapp")
public class WhatsAppProperties {

    private boolean enabled = false;
    private String baseUrl = "https://graph.facebook.com/v21.0";
    private String phoneNumberId = "";
    private String accessToken = "";
}
