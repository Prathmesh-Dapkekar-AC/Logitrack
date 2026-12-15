package com.logitrack.entities;

import java.time.LocalDate;
import java.util.ArrayList;
import java.util.List;

import com.logitrack.enums.ShipmentStatus;

import jakarta.persistence.Column;
import jakarta.persistence.Entity;
import jakarta.persistence.EnumType;
import jakarta.persistence.Enumerated;
import jakarta.persistence.JoinColumn;
import jakarta.persistence.ManyToOne;
import jakarta.persistence.OneToMany;
import jakarta.persistence.Table;
import lombok.Getter;
import lombok.NoArgsConstructor;
import lombok.Setter;
import lombok.ToString;

/**
 * A transport request created by a shipper (ROLE_USER).
 * One shipper -> many shipments, one shipment -> many quotations.
 */
@Entity
@Table(name = "shipments")
@Getter
@Setter
@NoArgsConstructor
@ToString(callSuper = true)
public class Shipment extends BaseEntity {

	@Column(length = 100, nullable = false)
	private String title;

	@Column(name = "cargo_type", length = 40)
	private String cargoType;

	@Column(name = "weight_kg", nullable = false)
	private double weightKg;

	@Column(nullable = false)
	private int quantity; // number of packages

	@Column(name = "pickup_city", length = 40, nullable = false)
	private String pickupCity;

	@Column(name = "pickup_address")
	private String pickupAddress;

	@Column(name = "drop_city", length = 40, nullable = false)
	private String dropCity;

	@Column(name = "drop_address")
	private String dropAddress;

	@Column(name = "pickup_date")
	private LocalDate pickupDate;

	private Double budget; // optional expected budget

	@Enumerated(EnumType.STRING)
	@Column(length = 20, nullable = false)
	private ShipmentStatus status = ShipmentStatus.OPEN;

	// owning side of shipper -> shipments (FK on the many side)
	@ManyToOne
	@JoinColumn(name = "owner_id", nullable = false)
	@ToString.Exclude
	private User owner;

	// inverse side, FK already in quotations table
	@OneToMany(mappedBy = "shipment")
	@ToString.Exclude
	private List<Quotation> quotations = new ArrayList<>();

	public String getRoute() {
		return pickupCity + " → " + dropCity;
	}
}
