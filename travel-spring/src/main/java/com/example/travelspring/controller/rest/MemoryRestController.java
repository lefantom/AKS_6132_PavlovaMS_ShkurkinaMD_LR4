package com.example.travelspring.controller.rest;

import com.example.travelspring.entity.Memory;
import com.example.travelspring.entity.Trip;
import com.example.travelspring.service.MemoryService;
import com.example.travelspring.service.TripService;
import org.springframework.http.HttpStatus;
import org.springframework.http.MediaType;
import org.springframework.web.bind.annotation.*;
import org.springframework.web.server.ResponseStatusException;

import java.util.List;

@RestController
@RequestMapping(
        value = "/api/memories",
        produces = {
                MediaType.APPLICATION_JSON_VALUE,
                MediaType.APPLICATION_XML_VALUE
        }
)
public class MemoryRestController {

    private final MemoryService memoryService;
    private final TripService tripService;

    public MemoryRestController(MemoryService memoryService,
                                TripService tripService) {
        this.memoryService = memoryService;
        this.tripService = tripService;
    }

    // Получение всех воспоминаний
    @GetMapping
    public List<Memory> getAllMemories() {
        return memoryService.getAllMemories();
    }

    // Получение воспоминания по ID
    @GetMapping("/{id}")
    public Memory getMemoryById(@PathVariable Integer id) {
        return memoryService.getMemoryById(id)
                .orElseThrow(() -> new ResponseStatusException(
                        HttpStatus.NOT_FOUND,
                        "Воспоминание не найдено"));
    }

    // Добавление воспоминания
    @PostMapping(consumes = {
            MediaType.APPLICATION_JSON_VALUE,
            MediaType.APPLICATION_XML_VALUE
    })
    @ResponseStatus(HttpStatus.CREATED)
    public Memory createMemory(@RequestBody Memory memory) {

        memory.setId(null);
        memory.setTrip(findTrip(memory));

        return memoryService.saveMemory(memory);
    }

    // Редактирование воспоминания
    @PutMapping(value = "/{id}", consumes = {
            MediaType.APPLICATION_JSON_VALUE,
            MediaType.APPLICATION_XML_VALUE
    })
    public Memory updateMemory(@PathVariable Integer id,
                               @RequestBody Memory memory) {

        Memory existingMemory = getMemoryById(id);

        existingMemory.setTitle(memory.getTitle());
        existingMemory.setDescription(memory.getDescription());
        existingMemory.setLatitude(memory.getLatitude());
        existingMemory.setLongitude(memory.getLongitude());
        existingMemory.setRating(memory.getRating());
        existingMemory.setHashtags(memory.getHashtags());
        existingMemory.setTrip(findTrip(memory));

        return memoryService.saveMemory(existingMemory);
    }

    // Удаление воспоминания
    @DeleteMapping("/{id}")
    @ResponseStatus(HttpStatus.NO_CONTENT)
    public void deleteMemory(@PathVariable Integer id) {
        getMemoryById(id);
        memoryService.deleteMemory(id);
    }

    // Проверка существования путешествия
    private Trip findTrip(Memory memory) {

        if (memory.getTrip() == null ||
                memory.getTrip().getId() == null) {
            throw new ResponseStatusException(
                    HttpStatus.BAD_REQUEST,
                    "Не указан ID путешествия");
        }

        return tripService.getTripById(memory.getTrip().getId())
                .orElseThrow(() -> new ResponseStatusException(
                        HttpStatus.NOT_FOUND,
                        "Путешествие не найдено"));
    }
}