package com.codeb.mis.auth.email;

import java.net.http.HttpClient;
import java.time.Duration;

import org.springframework.beans.factory.annotation.Value;
import org.springframework.context.annotation.Bean;
import org.springframework.context.annotation.Configuration;
import org.springframework.http.client.JdkClientHttpRequestFactory;
import org.springframework.web.client.RestClient;

@Configuration
public class BrevoRestClientConfiguration {

    @Bean
    RestClient brevoRestClient(
            RestClient.Builder builder,
            @Value("${app.brevo.connect-timeout-ms:5000}") int connectTimeoutMs,
            @Value("${app.brevo.read-timeout-ms:10000}") int readTimeoutMs) {
        HttpClient httpClient = HttpClient.newBuilder()
                .connectTimeout(Duration.ofMillis(connectTimeoutMs))
                .build();
        JdkClientHttpRequestFactory requestFactory = new JdkClientHttpRequestFactory(httpClient);
        requestFactory.setReadTimeout(Duration.ofMillis(readTimeoutMs));
        return builder.requestFactory(requestFactory).build();
    }
}
