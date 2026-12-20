package com.example.travelspring.service;

import com.example.travelspring.entity.Memory;
import com.example.travelspring.repository.MemoryRepository;
import com.example.travelspring.jms.EntityChangeTracker;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.util.List;
import java.util.Optional;

@Service
@Transactional(readOnly = true)
public class MemoryService {

    private final MemoryRepository memoryRepository;
    private final EntityChangeTracker tracker;

    public MemoryService(
            MemoryRepository memoryRepository,
            EntityChangeTracker tracker
    ) {
        this.memoryRepository = memoryRepository;
        this.tracker = tracker;
    }

    // Получение всех воспоминаний
    public List<Memory> getAllMemories() {
        return memoryRepository.findAll();
    }

    // Поиск воспоминания по ID
    public Optional<Memory> getMemoryById(Integer id) {
        return memoryRepository.findById(id);
    }

    // Добавление или редактирование воспоминания
    @Transactional
    public Memory saveMemory(Memory memory) {

        String oldValues = tracker.snapshot(
                "Memory", memory.getId());

        String operation = oldValues == null
                ? "INSERT" : "UPDATE";

        Memory savedMemory =
                memoryRepository.saveAndFlush(memory);

        String newValues = tracker.snapshot(
                "Memory", savedMemory.getId());

        tracker.publish(
                operation,
                "Memory",
                savedMemory.getId(),
                oldValues,
                newValues
        );

        return savedMemory;
    }

    // Удаление воспоминания
    @Transactional
    public void deleteMemory(Integer id) {

        String oldValues = tracker.snapshot("Memory", id);

        if (oldValues == null) {
            return;
        }

        memoryRepository.deleteById(id);
        memoryRepository.flush();

        tracker.publish(
                "DELETE",
                "Memory",
                id,
                oldValues,
                null
        );
    }
}