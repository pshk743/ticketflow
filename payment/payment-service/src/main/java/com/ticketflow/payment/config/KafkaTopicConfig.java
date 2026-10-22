package com.ticketflow.payment.config;

import com.ticketflow.payment.kafka.KafkaTopics;
import org.apache.kafka.clients.admin.NewTopic;
import org.springframework.context.annotation.Bean;
import org.springframework.context.annotation.Configuration;
import org.springframework.kafka.config.TopicBuilder;

@Configuration
public class KafkaTopicConfig {

    @Bean
    public NewTopic ticketPaymentEventsTopic() {
        return TopicBuilder.name(KafkaTopics.TICKET_PAYMENT_EVENTS)
                .partitions(2)
                .replicas(1)
                .build();
    }
}
