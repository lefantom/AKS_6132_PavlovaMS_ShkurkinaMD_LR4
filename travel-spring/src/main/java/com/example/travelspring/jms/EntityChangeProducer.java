package com.example.travelspring.jms;

import jakarta.jms.Topic;
import org.springframework.jms.core.JmsTemplate;
import org.springframework.stereotype.Component;
import org.springframework.transaction.support.TransactionSynchronization;
import org.springframework.transaction.support.TransactionSynchronizationManager;
import tools.jackson.databind.ObjectMapper;

@Component
public class EntityChangeProducer {

    private final JmsTemplate jmsTemplate;
    private final Topic entityChangesTopic;
    private final ObjectMapper objectMapper;

    public EntityChangeProducer(
            JmsTemplate jmsTemplate,
            Topic entityChangesTopic,
            ObjectMapper objectMapper
    ) {
        this.jmsTemplate = jmsTemplate;
        this.entityChangesTopic = entityChangesTopic;
        this.objectMapper = objectMapper;
    }

    public void send(EntityChangeMessage message) {
        String json = objectMapper.writeValueAsString(message);

        if (TransactionSynchronizationManager.isActualTransactionActive()
                && TransactionSynchronizationManager.isSynchronizationActive()) {

            TransactionSynchronizationManager.registerSynchronization(
                    new TransactionSynchronization() {
                        @Override
                        public void afterCommit() {
                            sendJson(json);
                        }
                    }
            );

        } else {
            sendJson(json);
        }
    }

    private void sendJson(String json) {
        jmsTemplate.send(entityChangesTopic,
                session -> session.createTextMessage(json));
    }
}