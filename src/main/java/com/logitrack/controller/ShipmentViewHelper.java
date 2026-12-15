package com.logitrack.controller;

import java.util.Comparator;
import java.util.List;

import org.springframework.stereotype.Component;
import org.springframework.ui.Model;

import com.logitrack.entities.Booking;
import com.logitrack.entities.Quotation;
import com.logitrack.entities.Shipment;
import com.logitrack.entities.TrackingCheckpoint;
import com.logitrack.service.InvoiceService;
import com.logitrack.service.QuotationService;
import com.logitrack.service.TrackingService;

import lombok.RequiredArgsConstructor;

/**
 * Fills the model for the shipment details page (shared by shipper and admin pages):
 * quotation comparison + booking + tracking nodes + invoice.
 */
@Component
@RequiredArgsConstructor
public class ShipmentViewHelper {

	private final QuotationService quotationService;
	private final TrackingService trackingService;
	private final InvoiceService invoiceService;

	public void fillDetails(Shipment shipment, Model map) {
		List<Quotation> quotations = quotationService.forShipment(shipment.getId()); // sorted by price
		map.addAttribute("shipment", shipment);
		map.addAttribute("quotations", quotations);
		if (!quotations.isEmpty()) {
			map.addAttribute("lowestId", quotations.get(0).getId());
			map.addAttribute("fastestId", quotations.stream()
					.min(Comparator.comparingInt(Quotation::getEstimatedDays)).get().getId());
		}
		Booking booking = trackingService.findByShipment(shipment.getId()).orElse(null);
		map.addAttribute("booking", booking);
		if (booking != null) {
			fillTracking(booking, map);
			map.addAttribute("invoice", invoiceService.findByBooking(booking.getId()).orElse(null));
		}
	}

	public void fillTracking(Booking booking, Model map) {
		List<TrackingCheckpoint> checkpoints = trackingService.checkpoints(booking.getId());
		map.addAttribute("checkpoints", checkpoints);
		map.addAttribute("nextCheckpointId", checkpoints.stream()
				.filter(c -> !c.isReached()).map(TrackingCheckpoint::getId).findFirst().orElse(null));
		map.addAttribute("allReached", !checkpoints.isEmpty()
				&& checkpoints.stream().allMatch(TrackingCheckpoint::isReached));
	}
}
