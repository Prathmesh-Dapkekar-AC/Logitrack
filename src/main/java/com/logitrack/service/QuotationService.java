package com.logitrack.service;

import java.util.List;

import com.logitrack.dto.QuotationForm;
import com.logitrack.entities.Booking;
import com.logitrack.entities.Quotation;

public interface QuotationService {

	Quotation submit(Long shipmentId, QuotationForm form, Long transporterId);

	List<Quotation> forShipment(Long shipmentId);

	List<Quotation> forTransporter(Long transporterId);

	List<Long> quotedShipmentIds(Long transporterId);

	/** Shipper accepts one quotation: others are rejected and a booking is created (one transaction). */
	Booking accept(Long quotationId, Long shipperId);
}
