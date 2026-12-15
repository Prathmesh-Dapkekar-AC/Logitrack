package com.logitrack.entities;

import java.time.LocalDateTime;

import jakarta.persistence.Column;
import jakarta.persistence.Entity;
import jakarta.persistence.JoinColumn;
import jakarta.persistence.ManyToOne;
import jakarta.persistence.Table;
import lombok.Getter;
import lombok.NoArgsConstructor;
import lombok.Setter;
import lombok.ToString;

/**
 * One node of the shipment journey, e.g. "Picked up - Pune" -> "In transit - Solapur" -> "Arrived - Hyderabad".
 */
@Entity
@Table(name = "tracking_checkpoints")
@Getter
@Setter
@NoArgsConstructor
@ToString(callSuper = true)
public class TrackingCheckpoint extends BaseEntity {

	@ManyToOne
	@JoinColumn(name = "booking_id", nullable = false)
	@ToString.Exclude
	private Booking booking;

	@Column(name = "sequence_no", nullable = false)
	private int sequenceNo;

	@Column(length = 60, nullable = false)
	private String name;

	@Column(length = 60)
	private String location;

	private boolean reached;

	@Column(name = "reached_at")
	private LocalDateTime reachedAt;

	private String remarks;

	public TrackingCheckpoint(int sequenceNo, String name, String location) {
		this.sequenceNo = sequenceNo;
		this.name = name;
		this.location = location;
	}
}
