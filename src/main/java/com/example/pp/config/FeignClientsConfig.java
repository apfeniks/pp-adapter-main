package com.example.pp.config;

import com.example.pp.exception.ClientsErrorDecoder;
import feign.Retryer;
import feign.codec.ErrorDecoder;
import org.springframework.context.annotation.Bean;
import org.springframework.context.annotation.Configuration;

@Configuration
public class FeignClientsConfig {
    @Bean
    public ErrorDecoder errorDecoder(){
        return new ClientsErrorDecoder();
    }
    @Bean
    public Retryer retryer() { return Retryer.NEVER_RETRY;   }
}
