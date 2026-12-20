package com.example.travelspring.service;

import com.example.travelspring.entity.Trip;
import com.example.travelspring.repository.TripRepository;
import com.example.travelspring.jms.EntityChangeTracker;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.util.List;
import java.util.Optional;

@Service
@Transactional(readOnly = true)
public class TripService {

    private final TripRepository tripRepository;
    private final EntityChangeTracker tracker;

    public TripService(
            TripRepository tripRepository,
            EntityChangeTracker tracker
    ) {
        this.tripRepository = tripRepository;
        this.tracker = tracker;
    }

    // Получение всех путешествий
    public List<Trip> getAllTrips() {
        return tripRepository.findAll();
    }

    // Поиск путешествия по ID
    public Optional<Trip> getTripById(Integer id) {
        return tripRepository.findById(id);
    }

    // Добавление или редактирование путешествия
    @Transactional
    public Trip saveTrip(Trip trip) {

        String oldValues = tracker.snapshot(
                "Trip", trip.getId());

        String operation = oldValues == null
                ? "INSERT" : "UPDATE";

        Trip savedTrip = tripRepository.saveAndFlush(trip);

        String newValues = tracker.snapshot(
                "Trip", savedTrip.getId());

        tracker.publish(
                operation,
                "Trip",
                savedTrip.getId(),
                oldValues,
                newValues
        );

        return savedTrip;
    }

    // Удаление путешествия
    @Transactional
    public void deleteTrip(Integer id) {

        String oldValues = tracker.snapshot("Trip", id);

        if (oldValues == null) {
            return;
        }

        tripRepository.deleteById(id);
        tripRepository.flush();

        tracker.publish(
                "DELETE",
                "Trip",
                id,
                oldValues,
                null
        );
    }
}