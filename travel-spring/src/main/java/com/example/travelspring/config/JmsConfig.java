package com.example.travelspring.config;

import jakarta.jms.Topic;
import org.apache.activemq.artemis.jms.client.ActiveMQTopic;
import org.springframework.context.annotation.Bean;
import org.springframework.context.annotation.Configuration;
import org.springframework.jms.annotation.EnableJms;

@Configuration
@EnableJms
public class JmsConfig {

    public static final String TOPIC_NAME = "entity.changes";

    @Bean
    public Topic entityChangesTopic() {
        return new ActiveMQTopic(TOPIC_NAME);
    }
}