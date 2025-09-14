package com.example.pp.service;

import com.example.pp.config.PromoProperties;
import com.example.pp.dto.SmsMessage;
import org.junit.jupiter.api.Test;
import org.mockito.ArgumentCaptor;
import org.springframework.kafka.core.KafkaTemplate;

import static org.junit.jupiter.api.Assertions.*;
import static org.mockito.Mockito.*;

class SmsProducerTest {

    @Test
    void sendTest() {


        KafkaTemplate<String, SmsMessage> kafkaTemplate = mock(KafkaTemplate.class);

        PromoProperties props = new PromoProperties();
        props.setTopic("messageSMS");
        SmsProducer producer = new SmsProducer(kafkaTemplate, props);
        SmsMessage msg = new SmsMessage("+799958479", "hello");

        producer.send(msg);


        ArgumentCaptor<SmsMessage> captor = ArgumentCaptor.forClass(SmsMessage.class);
        verify(kafkaTemplate).send(eq("messageSMS"), captor.capture());

        SmsMessage sent = captor.getValue();
        assertEquals("+799958479", sent.getPhone());
        assertEquals("hello", sent.getMessage());
    }
}
