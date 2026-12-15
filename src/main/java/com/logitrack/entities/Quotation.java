package com.logitrack.entities;

import com.logitrack.enums.QuotationStatus;

import jakarta.persistence.Column;
import jakarta.persistence.Entity;
import jakarta.persistence.EnumType;
import jakarta.persistence.Enumerated;
import jakarta.persistence.JoinColumn;
import jakarta.persistence.ManyToOne;
import jakarta.persistence.Table;
import jakarta.persistence.UniqueConstraint;
import lombok.Getter;
import lombok.NoArgsConstructor;
import lombok.Setter;
import lombok.ToString;

/**
 * Price offer sent by a transport owner for a shipment.
 * Business rule: one quotation per transporter per shipment (composite unique key).
 */
@Entity
@Table(name = "quotations",
		uniqueConstraints = @UniqueConstraint(columnNames = { "shipment_id", "transporter_id" }))
@Getter
@Setter
@NoArgsConstructor
@ToString(callSuper = true)
public class Quotation extends BaseEntity {

	@ManyToOne
	@JoinColumn(name = "shipment_id", nullable = false)
	@ToString.Exclude
	private Shipment shipment;

	@ManyToOne
	@JoinColumn(name = "transporter_id", nullable = false)
	@ToString.Exclude
	private User transporter;

	@Column(nullable = false)
	private double price;

	@Column(name = "estimated_days", nullable = false)
	private int estimatedDays;

	@Column(name = "vehicle_type", length = 40)
	private String vehicleType;

	private String remarks;

	@Enumerated(EnumType.STRING)
	@Column(length = 20, nullable = false)
	private QuotationStatus status = QuotationStatus.PENDING;
}
