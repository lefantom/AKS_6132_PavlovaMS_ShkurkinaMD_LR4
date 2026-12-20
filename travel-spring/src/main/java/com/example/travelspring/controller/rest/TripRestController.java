package com.example.travelspring.controller.rest;

import com.example.travelspring.entity.Trip;
import com.example.travelspring.entity.User;
import com.example.travelspring.service.TripService;
import com.example.travelspring.service.UserService;
import org.springframework.http.HttpStatus;
import org.springframework.http.MediaType;
import org.springframework.web.bind.annotation.*;
import org.springframework.web.server.ResponseStatusException;

import java.util.List;

@RestController
@RequestMapping(
        value = "/api/trips",
        produces = {
                MediaType.APPLICATION_JSON_VALUE,
                MediaType.APPLICATION_XML_VALUE
        }
)
public class TripRestController {

    private final TripService tripService;
    private final UserService userService;

    public TripRestController(TripService tripService,
                              UserService userService) {
        this.tripService = tripService;
        this.userService = userService;
    }

    // Получение всех путешествий
    @GetMapping
    public List<Trip> getAllTrips() {
        return tripService.getAllTrips();
    }

    // Получение путешествия по ID
    @GetMapping("/{id}")
    public Trip getTripById(@PathVariable Integer id) {
        return tripService.getTripById(id)
                .orElseThrow(() -> new ResponseStatusException(
                        HttpStatus.NOT_FOUND,
                        "Путешествие не найдено"));
    }

    // Добавление путешествия
    @PostMapping(consumes = {
            MediaType.APPLICATION_JSON_VALUE,
            MediaType.APPLICATION_XML_VALUE
    })
    @ResponseStatus(HttpStatus.CREATED)
    public Trip createTrip(@RequestBody Trip trip) {

        trip.setId(null);
        trip.setUser(findUser(trip));

        return tripService.saveTrip(trip);
    }

    // Редактирование путешествия
    @PutMapping(value = "/{id}", consumes = {
            MediaType.APPLICATION_JSON_VALUE,
            MediaType.APPLICATION_XML_VALUE
    })
    public Trip updateTrip(@PathVariable Integer id,
                           @RequestBody Trip trip) {

        Trip existingTrip = getTripById(id);

        existingTrip.setName(trip.getName());
        existingTrip.setCountry(trip.getCountry());
        existingTrip.setCity(trip.getCity());
        existingTrip.setUser(findUser(trip));

        return tripService.saveTrip(existingTrip);
    }

    // Удаление путешествия
    @DeleteMapping("/{id}")
    @ResponseStatus(HttpStatus.NO_CONTENT)
    public void deleteTrip(@PathVariable Integer id) {
        getTripById(id);
        tripService.deleteTrip(id);
    }

    // Проверка существования пользователя
    private User findUser(Trip trip) {

        if (trip.getUser() == null ||
                trip.getUser().getId() == null) {
            throw new ResponseStatusException(
                    HttpStatus.BAD_REQUEST,
                    "Не указан ID пользователя");
        }

        return userService.getUserById(trip.getUser().getId())
                .orElseThrow(() -> new ResponseStatusException(
                        HttpStatus.NOT_FOUND,
                        "Пользователь не найден"));
    }
}