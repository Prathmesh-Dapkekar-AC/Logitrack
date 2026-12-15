package com.logitrack.service.impl;

import java.time.LocalDateTime;
import java.util.List;
import java.util.Optional;

import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import com.logitrack.dto.DeliveryForm;
import com.logitrack.dto.DispatchForm;
import com.logitrack.entities.Booking;
import com.logitrack.entities.Shipment;
import com.logitrack.entities.TrackingCheckpoint;
import com.logitrack.enums.BookingStatus;
import com.logitrack.enums.ShipmentStatus;
import com.logitrack.exception.AccessForbiddenException;
import com.logitrack.exception.BusinessRuleException;
import com.logitrack.exception.ResourceNotFoundException;
import com.logitrack.repository.BookingRepository;
import com.logitrack.repository.TrackingCheckpointRepository;
import com.logitrack.service.InvoiceService;
import com.logitrack.service.TrackingService;

import lombok.RequiredArgsConstructor;

@Service
@Transactional(readOnly = true)
@RequiredArgsConstructor
public class TrackingServiceImpl implements TrackingService {

	private final BookingRepository bookingRepository;
	private final TrackingCheckpointRepository checkpointRepository;
	private final InvoiceService invoiceService;

	@Override
	public List<Booking> bookingsForTransporter(Long transporterId) {
		return bookingRepository.findByTransporterIdOrderByCreatedOnDesc(transporterId);
	}

	@Override
	public Booking getForTransporter(Long bookingId, Long transporterId) {
		Booking booking = bookingRepository.findById(bookingId)
				.orElseThrow(() -> new ResourceNotFoundException("Invalid booking id - booking not found!"));
		if (!booking.getTransporter().getId().equals(transporterId)) {
			throw new AccessForbiddenException("This booking belongs to another transport owner");
		}
		return booking;
	}

	@Override
	public Optional<Booking> findByShipment(Long shipmentId) {
		return bookingRepository.findByShipmentId(shipmentId);
	}

	@Override
	public List<TrackingCheckpoint> checkpoints(Long bookingId) {
		return checkpointRepository.findByBookingIdOrderBySequenceNo(bookingId);
	}

	@Override
	@Transactional
	public Booking dispatch(Long bookingId, DispatchForm form, Long transporterId) {
		Booking booking = getForTransporter(bookingId, transporterId);
		Shipment shipment = booking.getShipment();
		if (booking.getStatus() != BookingStatus.CONFIRMED) {
			throw new BusinessRuleException("This booking is already dispatched");
		}
		// business rule: vehicle must be able to carry the cargo
		if (form.getVehicleCapacityKg() < shipment.getWeightKg()) {
			throw new BusinessRuleException(String.format(
					"Vehicle capacity (%.0f kg) is less than the shipment weight (%.0f kg)",
					form.getVehicleCapacityKg(), shipment.getWeightKg()));
		}
		booking.setVehicleNumber(form.getVehicleNumber().trim().toUpperCase());
		booking.setVehicleType(form.getVehicleType());
		booking.setVehicleCapacityKg(form.getVehicleCapacityKg());
		booking.setDriverName(form.getDriverName());
		booking.setDriverPhone(form.getDriverPhone());
		booking.setDispatchedOn(LocalDateTime.now());
		booking.setStatus(BookingStatus.DISPATCHED);
		shipment.setStatus(ShipmentStatus.DISPATCHED);

		// fixed checkpoints: picked up -> in transit -> arrived (saved by cascade)
		booking.addCheckpoint(new TrackingCheckpoint(1, "Picked up", shipment.getPickupCity()));
		booking.addCheckpoint(new TrackingCheckpoint(2, "In transit", "On the way"));
		booking.addCheckpoint(new TrackingCheckpoint(3, "Arrived at destination", shipment.getDropCity()));
		return booking;
	}

	@Override
	@Transactional
	public String markReached(Long checkpointId, String remarks, Long transporterId) {
		TrackingCheckpoint checkpoint = checkpointRepository.findById(checkpointId)
				.orElseThrow(() -> new ResourceNotFoundException("Invalid checkpoint id!"));
		Booking booking = getForTransporter(checkpoint.getBooking().getId(), transporterId);
		if (booking.getStatus() != BookingStatus.DISPATCHED) {
			throw new BusinessRuleException("Checkpoints can be updated only for dispatched bookings");
		}
		if (checkpoint.isReached()) {
			throw new BusinessRuleException("This checkpoint is already marked as reached");
		}
		// business rule: checkpoints are reached in order
		boolean previousPending = booking.getCheckpoints().stream()
				.anyMatch(c -> c.getSequenceNo() < checkpoint.getSequenceNo() && !c.isReached());
		if (previousPending) {
			throw new BusinessRuleException("Please update the checkpoints in order");
		}
		checkpoint.setReached(true);
		checkpoint.setReachedAt(LocalDateTime.now());
		checkpoint.setRemarks(remarks);
		booking.getShipment().setStatus(ShipmentStatus.IN_TRANSIT);
		return "Checkpoint '" + checkpoint.getName() + " - " + checkpoint.getLocation() + "' updated";
	}

	@Override
	@Transactional
	public Booking confirmDelivery(Long bookingId, DeliveryForm form, Long transporterId) {
		Booking booking = getForTransporter(bookingId, transporterId);
		Shipment shipment = booking.getShipment();
		if (booking.getStatus() != BookingStatus.DISPATCHED) {
			throw new BusinessRuleException("Only dispatched bookings can be delivered");
		}
		// business rule: deliver only after the final checkpoint is reached
		boolean allReached = !booking.getCheckpoints().isEmpty()
				&& booking.getCheckpoints().stream().allMatch(TrackingCheckpoint::isReached);
		if (!allReached) {
			throw new BusinessRuleException("Delivery can be confirmed only after the shipment reaches the destination");
		}
		if (form.getDeliveredQuantity() > shipment.getQuantity()) {
			throw new BusinessRuleException("Delivered quantity cannot be more than shipped quantity ("
					+ shipment.getQuantity() + ")");
		}
		booking.setReceiverName(form.getReceiverName());
		booking.setDeliveredQuantity(form.getDeliveredQuantity());
		booking.setDeliveryRemarks(form.getRemarks());
		booking.setDeliveredOn(LocalDateTime.now());
		booking.setStatus(BookingStatus.DELIVERED);
		shipment.setStatus(ShipmentStatus.DELIVERED);
		invoiceService.generate(booking);
		return booking;
	}
}
