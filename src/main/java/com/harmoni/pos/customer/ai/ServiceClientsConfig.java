package com.harmoni.pos.customer.ai;

import com.harmoni.pos.customer.config.MenuServiceProperties;
import org.springframework.context.annotation.Bean;
import org.springframework.context.annotation.Configuration;
import org.springframework.http.client.JdkClientHttpRequestFactory;
import org.springframework.web.client.RestClient;

import java.time.Duration;

/**
 * RestClient wiring for the menu-browsing proxy used by the customer-facing controllers.
 */
@Configuration
public class ServiceClientsConfig {

    @Bean
    public RestClient.Builder restClientBuilder() {
        java.net.http.HttpClient jdkHttpClient = java.net.http.HttpClient.newBuilder()
                .connectTimeout(Duration.ofSeconds(30))
                .build();
        JdkClientHttpRequestFactory factory = new JdkClientHttpRequestFactory(jdkHttpClient);
        factory.setReadTimeout(Duration.ofSeconds(180));
        return RestClient.builder().requestFactory(factory);
    }

    @Bean
    public RestClient menuRestClient(RestClient.Builder builder, MenuServiceProperties props) {
        return builder.baseUrl(props.getBaseUrl()).build();
    }
}
