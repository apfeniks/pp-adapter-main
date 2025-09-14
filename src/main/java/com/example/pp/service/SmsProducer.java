package com.example.pp.service;

import com.example.pp.config.PromoProperties;
import com.example.pp.dto.SmsMessage;
import lombok.RequiredArgsConstructor;
import org.springframework.kafka.core.KafkaTemplate;
import org.springframework.stereotype.Service;

@Service
@RequiredArgsConstructor
public class SmsProducer {
    private final KafkaTemplate<String, SmsMessage> kafkaTemplate;
    private final PromoProperties promoProperties;

    public void send(SmsMessage smsMessage ){
        kafkaTemplate.send(promoProperties.getTopic(),smsMessage);
    }

}
