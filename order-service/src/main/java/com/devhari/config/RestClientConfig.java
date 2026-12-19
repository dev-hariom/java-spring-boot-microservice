package com.devhari.config;

import org.springframework.beans.factory.annotation.Qualifier;
import org.springframework.cloud.client.loadbalancer.LoadBalanced;
import org.springframework.context.annotation.Bean;
import org.springframework.context.annotation.Configuration;
import org.springframework.http.HttpHeaders;
import org.springframework.http.MediaType;
import org.springframework.web.client.RestClient;

@Configuration
public class RestClientConfig {

    @Bean("loadBalancedRestClientBuilder")
    @LoadBalanced
    public RestClient.Builder getRestClientBuilder() {
        return RestClient
                .builder()
                .defaultHeader(HttpHeaders.CONTENT_TYPE, MediaType.APPLICATION_JSON_VALUE);

    }

    @Bean
    public RestClient getRestClient(@Qualifier("loadBalancedRestClientBuilder") RestClient.Builder clientBuilder) {
        return clientBuilder.build();
    }
}
