package com.example.pp.config;

import lombok.Data;
import org.springframework.boot.context.properties.ConfigurationProperties;
import org.springframework.stereotype.Component;

@Data
@Component
@ConfigurationProperties(prefix = "promo")
public class PromoProperties {
    private int discount;
    private int stopHour;
    private String topic;
    private String zoneId;
}
