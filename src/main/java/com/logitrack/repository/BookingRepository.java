package com.logitrack.repository;

import java.util.List;
import java.util.Optional;

import org.springframework.data.jpa.repository.JpaRepository;

import com.logitrack.entities.Booking;
import com.logitrack.enums.BookingStatus;

public interface BookingRepository extends JpaRepository<Booking, Long> {

	Optional<Booking> findByShipmentId(Long shipmentId);

	boolean existsByShipmentId(Long shipmentId);

	List<Booking> findByTransporterIdOrderByCreatedOnDesc(Long transporterId);

	long countByTransporterIdAndStatus(Long transporterId, BookingStatus status);
}
