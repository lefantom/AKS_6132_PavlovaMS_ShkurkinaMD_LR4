package com.example.travelspring.jms;

import org.springframework.jdbc.core.JdbcTemplate;
import org.springframework.stereotype.Component;
import tools.jackson.databind.ObjectMapper;

import java.time.OffsetDateTime;
import java.util.List;
import java.util.Map;

@Component
public class EntityChangeTracker {

    private final JdbcTemplate jdbcTemplate;
    private final ObjectMapper objectMapper;
    private final EntityChangeProducer producer;

    public EntityChangeTracker(
            JdbcTemplate jdbcTemplate,
            ObjectMapper objectMapper,
            EntityChangeProducer producer
    ) {
        this.jdbcTemplate = jdbcTemplate;
        this.objectMapper = objectMapper;
        this.producer = producer;
    }

    // Получение текущих значений из базы данных
    public String snapshot(String entityType, Integer id) {

        if (id == null) {
            return null;
        }

        String table = switch (entityType) {
            case "User" -> "users";
            case "Trip" -> "trips";
            case "Memory" -> "memories";
            default -> throw new IllegalArgumentException(
                    "Неизвестный тип сущности");
        };

        List<Map<String, Object>> rows =
                jdbcTemplate.queryForList(
                        "SELECT * FROM " + table + " WHERE id = ?",
                        id
                );

        if (rows.isEmpty()) {
            return null;
        }

        return objectMapper.writeValueAsString(rows.getFirst());
    }

    // Формирование и отправка сообщения
    public void publish(
            String operation,
            String entityType,
            Integer entityId,
            String oldValues,
            String newValues
    ) {
        EntityChangeMessage message = new EntityChangeMessage(
                operation,
                entityType,
                entityId,
                oldValues,
                newValues,
                OffsetDateTime.now()
        );

        producer.send(message);
    }
}