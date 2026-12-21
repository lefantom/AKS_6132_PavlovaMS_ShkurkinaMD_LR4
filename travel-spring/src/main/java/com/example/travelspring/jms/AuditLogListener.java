package com.example.travelspring.jms;

import com.example.travelspring.config.JmsConfig;
import com.example.travelspring.entity.AuditLog;
import com.example.travelspring.repository.AuditLogRepository;
import jakarta.jms.JMSException;
import jakarta.jms.Message;
import jakarta.jms.TextMessage;
import org.springframework.jms.annotation.JmsListener;
import org.springframework.stereotype.Component;
import tools.jackson.databind.ObjectMapper;

import java.util.List;

@Component
public class AuditLogListener {

    private final AuditLogRepository auditLogRepository;
    private final ObjectMapper objectMapper;

    public AuditLogListener(
            AuditLogRepository auditLogRepository,
            ObjectMapper objectMapper) {

        this.auditLogRepository = auditLogRepository;
        this.objectMapper = objectMapper;
    }

    @JmsListener(destination = JmsConfig.TOPIC_NAME)
    public void receive(Message message) throws JMSException {

        // Проверка типа сообщения
        if (!(message instanceof TextMessage textMessage)) {
            return;
        }

        EntityChangeMessage event;

        // Преобразование JSON в объект
        try {
            event = objectMapper.readValue(
                    textMessage.getText(),
                    EntityChangeMessage.class
            );
        } catch (RuntimeException e) {
            return;
        }

        // Проверка обязательных полей
        if (event == null
                || event.operation() == null
                || event.entityType() == null
                || event.entityId() == null
                || event.createdAt() == null) {
            return;
        }

        // Проверка допустимых операций
        if (!List.of("INSERT", "UPDATE", "DELETE")
                .contains(event.operation())) {
            return;
        }

        // Проверка типа сущности
        if (!List.of("User", "Trip", "Memory")
                .contains(event.entityType())) {
            return;
        }

        // Проверка наличия старых и новых значений
        boolean valid = switch (event.operation()) {
            case "INSERT" -> event.newValues() != null;
            case "UPDATE" -> event.oldValues() != null
                    && event.newValues() != null;
            case "DELETE" -> event.oldValues() != null;
            default -> false;
        };

        if (!valid) {
            return;
        }

        // Создание записи журнала
        AuditLog auditLog = new AuditLog();

        auditLog.setOperation(event.operation());
        auditLog.setEntityType(event.entityType());
        auditLog.setEntityId(event.entityId());
        auditLog.setOldValues(event.oldValues());
        auditLog.setNewValues(event.newValues());
        auditLog.setCreatedAt(event.createdAt());

        // Сохранение записи в базе данных
        auditLogRepository.save(auditLog);
    }
}