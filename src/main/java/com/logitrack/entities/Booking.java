package com.logitrack.entities;

import java.time.LocalDateTime;
import java.util.ArrayList;
import java.util.List;

import com.logitrack.enums.BookingStatus;

import jakarta.persistence.CascadeType;
import jakarta.persistence.Column;
import jakarta.persistence.Entity;
import jakarta.persistence.EnumType;
import jakarta.persistence.Enumerated;
import jakarta.persistence.JoinColumn;
import jakarta.persistence.ManyToOne;
import jakarta.persistence.OneToMany;
import jakarta.persistence.OneToOne;
import jakarta.persistence.OrderBy;
import jakarta.persistence.Table;
import lombok.Getter;
import lombok.NoArgsConstructor;
import lombok.Setter;
import lombok.ToString;

/**
 * Created when the shipper accepts a quotation.
 * Holds dispatch (vehicle + driver) and delivery confirmation details.
 */
@Entity
@Table(name = "bookings")
@Getter
@Setter
@NoArgsConstructor
@ToString(callSuper = true)
public class Booking extends BaseEntity {

	@Column(name = "booking_number", length = 20, unique = true)
	private String bookingNumber;

	@OneToOne(optional = false)
	@JoinColumn(name = "shipment_id", nullable = false, unique = true)
	@ToString.Exclude
	private Shipment shipment;

	@OneToOne(optional = false)
	@JoinColumn(name = "quotation_id", nullable = false, unique = true)
	@ToString.Exclude
	private Quotation quotation;

	@ManyToOne
	@JoinColumn(name = "transporter_id", nullable = false)
	@ToString.Exclude
	private User transporter;

	@Column(name = "agreed_price", nullable = false)
	private double agreedPrice;

	// ---- dispatch details ----
	@Column(name = "vehicle_number", length = 20)
	private String vehicleNumber;

	@Column(name = "vehicle_type", length = 40)
	private String vehicleType;

	@Column(name = "vehicle_capacity_kg")
	private Double vehicleCapacityKg;

	@Column(name = "driver_name", length = 60)
	private String driverName;

	@Column(name = "driver_phone", length = 15)
	private String driverPhone;

	@Column(name = "dispatched_on")
	private LocalDateTime dispatchedOn;

	// ---- delivery confirmation ----
	@Column(name = "receiver_name", length = 60)
	private String receiverName;

	@Column(name = "delivered_quantity")
	private Integer deliveredQuantity;

	@Column(name = "delivery_remarks")
	private String deliveryRemarks;

	@Column(name = "delivered_on")
	private LocalDateTime deliveredOn;

	@Enumerated(EnumType.STRING)
	@Column(length = 20, nullable = false)
	private BookingStatus status = BookingStatus.CONFIRMED;

	@OneToMany(mappedBy = "booking", cascade = CascadeType.ALL, orphanRemoval = true)
	@OrderBy("sequenceNo")
	@ToString.Exclude
	private List<TrackingCheckpoint> checkpoints = new ArrayList<>();

	// helper to keep both sides of the bidirectional association in sync
	public void addCheckpoint(TrackingCheckpoint checkpoint) {
		checkpoints.add(checkpoint);
		checkpoint.setBooking(this);
	}
}
