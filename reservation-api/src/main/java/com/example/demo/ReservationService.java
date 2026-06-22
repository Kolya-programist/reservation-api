package com.example.demo;

import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.stereotype.Service;

import jakarta.persistence.EntityNotFoundException;
import org.springframework.transaction.annotation.Transactional;

import java.util.*;


@Service
public class ReservationService {

    private static final Logger log = LoggerFactory.getLogger(ReservationService.class);

    private final ReservationRepository repository;

    public ReservationService(ReservationRepository repository) {
        this.repository = repository;
    }


    public Reservation getReservationById(Long id) {
        ReservationEnity reservationEnity = repository.findById(id)
                .orElseThrow(() -> new EntityNotFoundException("Not found reservation by id = " + id));

        return toDomainReservation(reservationEnity);
    }




    public List<Reservation> findAllReservasions() {
        List<ReservationEnity> allEntities = repository.findAll();

        return allEntities.stream()
                .map(it -> toDomainReservation(it))
                .toList();
    }




    public Reservation createReservation(Reservation reservationToCreate) {
        if (reservationToCreate.stats() != null) {
            throw new IllegalArgumentException("Status should be empty");
        }
        if(!reservationToCreate.endDate().isAfter(reservationToCreate.startDate())){
            throw new IllegalArgumentException("Start day must be 1 day earlierr than end date");
        }
        var enityToSave = new ReservationEnity(
                null,
                reservationToCreate.userId(),
                reservationToCreate.roomId(),
                reservationToCreate.startDate(),
                reservationToCreate.endDate(),
                ReservationStatus.PENDING
        );
        var savedEnity = repository.save(enityToSave);
        return toDomainReservation(savedEnity);
    }




    public Reservation updateReservation(
            Long id,
            Reservation reservationToUpdate
    ) {
        var reservationEnity = repository.findById(id)
                .orElseThrow(() -> new EntityNotFoundException("Not found reservation by id = " + id));

        if (reservationEnity.getStats() != ReservationStatus.PENDING) {
            throw new IllegalStateException("Cannot modify reservation status=" + reservationEnity.getStats());
        }
        if(!reservationToUpdate.endDate().isAfter(reservationToUpdate.startDate())){
            throw new IllegalArgumentException("Start day must be 1 day earlierr than end date");
        }
        var reservationToSave = new ReservationEnity(
                reservationEnity.getId(),
                reservationToUpdate.userId(),
                reservationToUpdate.roomId(),
                reservationToUpdate.startDate(),
                reservationToUpdate.endDate(),
                ReservationStatus.PENDING
        );

        var updateReservation = repository.save(reservationToSave);
        return toDomainReservation(updateReservation);
    }



@Transactional
    public void canselReservation(Long id) {
        var reservation = repository
                .findById(id)
                .orElseThrow(() -> new EntityNotFoundException("Not found reservation by id = " + id));
        if(reservation.getStats().equals(ReservationStatus.APPROVED)){
            throw new IllegalStateException("Can not cancel approved reservation. Contact with manager please!  id =" + id);
        }
        if(reservation.getStats().equals(ReservationStatus.CANCELLED)) {
            throw new IllegalStateException("Can not cancel the reservation. Reservation was already cancelled!  id =" + id);
        }
        repository.setStatus(id, ReservationStatus.CANCELLED);
        log.info("Successfully cancelled reservation: id = {}", id);
    }




    public Reservation approveReservation(Long id) {
        if (!repository.existsById(id)) {
            throw new EntityNotFoundException("Not found reservation by id = " + id);
        }

        var reservationEnity = repository.findById(id)
                .orElseThrow(() -> new EntityNotFoundException("Not found reservation by id = " + id));

        if (reservationEnity.getStats() != ReservationStatus.PENDING) {
            throw new IllegalStateException("Cannot approve reservation status = " + reservationEnity.getStats());
        }

        var isConflict = isReservationConflict(reservationEnity);

        if (isConflict) {
            throw new IllegalStateException("Cannot approve reservation because of conflict");
        }


        reservationEnity.setStats( ReservationStatus.APPROVED);
        repository.save(reservationEnity);
        return toDomainReservation(reservationEnity);
    }




    private boolean isReservationConflict(ReservationEnity enity) {
        return repository.findAll().stream()
                .filter(existing -> !existing.getId().equals(enity.getId()))
                .filter(existing -> existing.getRoomId().equals(enity.getRoomId()))
                .filter(existing -> existing.getStats() == ReservationStatus.APPROVED)
                .anyMatch(existing -> enity.getStartDate().isBefore(existing.getEndDate()) &&
                        existing.getStartDate().isBefore(enity.getEndDate())
                );
    }




    private Reservation toDomainReservation(ReservationEnity reservation) {
        return new Reservation(
                reservation.getId(),
                reservation.getUserId(),
                reservation.getRoomId(),
                reservation.getStartDate(),
                reservation.getEndDate(),
                reservation.getStats()
        );
    }
}