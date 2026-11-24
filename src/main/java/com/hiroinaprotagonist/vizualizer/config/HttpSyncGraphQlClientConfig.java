package com.hiroinaprotagonist.vizualizer.config;

import org.springframework.context.annotation.Bean;
import org.springframework.context.annotation.Configuration;
import org.springframework.graphql.client.HttpSyncGraphQlClient;
import org.springframework.web.client.RestClient;

@Configuration(proxyBeanMethods = false)
public class HttpSyncGraphQlClientConfig {

    @Bean
    public HttpSyncGraphQlClient httpSyncGraphQlClient(RestClient restClient) {
        return HttpSyncGraphQlClient.create(restClient);
    }
}
