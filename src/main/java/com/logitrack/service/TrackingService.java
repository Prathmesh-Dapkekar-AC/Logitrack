package com.logitrack.service;

import java.util.List;
import java.util.Optional;

import com.logitrack.dto.DeliveryForm;
import com.logitrack.dto.DispatchForm;
import com.logitrack.entities.Booking;
import com.logitrack.entities.TrackingCheckpoint;

public interface TrackingService {

	List<Booking> bookingsForTransporter(Long transporterId);

	Booking getForTransporter(Long bookingId, Long transporterId);

	Optional<Booking> findByShipment(Long shipmentId);

	List<TrackingCheckpoint> checkpoints(Long bookingId);

	Booking dispatch(Long bookingId, DispatchForm form, Long transporterId);

	String markReached(Long checkpointId, String remarks, Long transporterId);

	Booking confirmDelivery(Long bookingId, DeliveryForm form, Long transporterId);
}
