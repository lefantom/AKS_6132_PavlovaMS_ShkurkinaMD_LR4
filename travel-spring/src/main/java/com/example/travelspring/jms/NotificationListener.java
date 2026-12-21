package com.example.travelspring.jms;

import com.example.travelspring.config.JmsConfig;
import jakarta.jms.JMSException;
import jakarta.jms.Message;
import jakarta.jms.TextMessage;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.jms.annotation.JmsListener;
import org.springframework.mail.SimpleMailMessage;
import org.springframework.mail.javamail.JavaMailSender;
import org.springframework.stereotype.Component;
import tools.jackson.databind.ObjectMapper;

@Component
public class NotificationListener {

    private final JavaMailSender mailSender;
    private final ObjectMapper objectMapper;

    @Value("${app.notification.from}")
    private String from;

    @Value("${app.notification.to}")
    private String to;

    public NotificationListener(
            JavaMailSender mailSender,
            ObjectMapper objectMapper) {
        this.mailSender = mailSender;
        this.objectMapper = objectMapper;
    }

    @JmsListener(destination = JmsConfig.TOPIC_NAME)
    public void receive(Message message) throws JMSException {

        // Проверка типа JMS-сообщения
        if (!(message instanceof TextMessage textMessage)) {
            return;
        }

        EntityChangeMessage event;

        try {
            event = objectMapper.readValue(
                    textMessage.getText(),
                    EntityChangeMessage.class
            );
        } catch (RuntimeException e) {
            return;
        }

        // Проверка структуры сообщения
        if (event == null
                || event.entityId() == null
                || event.createdAt() == null
                || event.newValues() == null) {
            return;
        }

        // Условие отправки уведомления
        if (!"Trip".equals(event.entityType())
                || !"INSERT".equals(event.operation())) {
            return;
        }

        SimpleMailMessage mail = new SimpleMailMessage();

        mail.setFrom(from);
        mail.setTo(to);
        mail.setSubject("Создано новое путешествие");

        mail.setText(
                "В системе создано новое путешествие.\n\n"
                        + "ID: " + event.entityId() + "\n"
                        + "Дата: " + event.createdAt() + "\n"
                        + "Данные: " + event.newValues()
        );

        mailSender.send(mail);
    }
}
