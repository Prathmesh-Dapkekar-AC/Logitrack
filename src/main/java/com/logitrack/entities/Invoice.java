package com.logitrack.entities;

import java.time.LocalDate;

import com.logitrack.enums.PaymentStatus;

import jakarta.persistence.Column;
import jakarta.persistence.Entity;
import jakarta.persistence.EnumType;
import jakarta.persistence.Enumerated;
import jakarta.persistence.JoinColumn;
import jakarta.persistence.OneToOne;
import jakarta.persistence.Table;
import lombok.Getter;
import lombok.NoArgsConstructor;
import lombok.Setter;
import lombok.ToString;

/**
 * Simple invoice generated automatically when delivery is confirmed.
 */
@Entity
@Table(name = "invoices")
@Getter
@Setter
@NoArgsConstructor
@ToString(callSuper = true)
public class Invoice extends BaseEntity {

	@Column(name = "invoice_number", length = 30, unique = true)
	private String invoiceNumber;

	@OneToOne(optional = false)
	@JoinColumn(name = "booking_id", nullable = false, unique = true)
	@ToString.Exclude
	private Booking booking;

	@Column(nullable = false)
	private double amount;

	@Column(name = "tax_percent")
	private double taxPercent;

	@Column(name = "tax_amount")
	private double taxAmount;

	@Column(name = "total_amount", nullable = false)
	private double totalAmount;

	@Column(name = "issued_on")
	private LocalDate issuedOn;

	@Enumerated(EnumType.STRING)
	@Column(name = "payment_status", length = 20, nullable = false)
	private PaymentStatus paymentStatus = PaymentStatus.UNPAID;
}
