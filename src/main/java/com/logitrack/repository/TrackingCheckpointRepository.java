package com.logitrack.repository;

import java.util.List;

import org.springframework.data.jpa.repository.JpaRepository;

import com.logitrack.entities.TrackingCheckpoint;

public interface TrackingCheckpointRepository extends JpaRepository<TrackingCheckpoint, Long> {

	List<TrackingCheckpoint> findByBookingIdOrderBySequenceNo(Long bookingId);
}
