package org.example.service;

import jakarta.enterprise.context.ApplicationScoped;
import jakarta.enterprise.context.control.ActivateRequestContext;
import jakarta.transaction.Transactional;
import org.example.entity.Reservation;
import org.example.entity.Slot;

import java.util.List;
import java.util.stream.Collectors;

@ApplicationScoped
@ActivateRequestContext
public class ReservationService {


    public List<Slot> getAllSlots() {
        return Slot.listAll();
    }

    public List<Slot> getAvailableSlots() {
        return Slot.list("available", true);
    }

    @Transactional
    public String reserveSlot(Long slotId, String clientToken) {
        Slot slot = Slot.findById(slotId);

        if (slot == null) {
            return "Error: Slot with ID " + slotId + " does not exist.";
        }

        if (!slot.available) {
            return "Error: Slot at " + slot.time + " is already booked.";
        }

        slot.available = false;

        Reservation reservation = new Reservation(slot.id, clientToken);
        reservation.persist();

        System.out.println("New Reservation: Client " + clientToken + " booked slot " + slotId);
        return "Success: You booked the " + slot.time + " slot. Reservation ID: " + reservation.id;
    }

    public List<String> getClientReservations(String clientToken) {

        List<Reservation> reservations = Reservation.list("clientToken", clientToken);

        return reservations.stream().map(res -> {
            Slot slot = Slot.findById(res.slotId);
            String time = (slot != null) ? slot.time : "Unknown";
            return "Reservation ID: " + res.id + " -> Time: " + time;
        }).collect(Collectors.toList());
    }

    @Transactional
    public String cancelReservation(Long reservationId, String clientToken) {
        Reservation reservation = Reservation.findById(reservationId);

        if (reservation == null) {
            return "Error: Reservation with ID " + reservationId + " not found.";
        }

        if (!reservation.clientToken.equals(clientToken)) {
            return "Error: You cannot cancel someone else's reservation!";
        }

        Slot slot = Slot.findById(reservation.slotId);
        if (slot != null) {
            slot.available = true;
        }

        reservation.delete();
        
        System.out.println("Cancellation: Client " + clientToken + " canceled reservation " + reservationId);
        return "Success: Reservation has been canceled.";
    }
}
