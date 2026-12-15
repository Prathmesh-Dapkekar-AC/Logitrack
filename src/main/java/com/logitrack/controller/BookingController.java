package com.logitrack.controller;

import org.springframework.security.core.annotation.AuthenticationPrincipal;
import org.springframework.stereotype.Controller;
import org.springframework.ui.Model;
import org.springframework.validation.BindingResult;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.ModelAttribute;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RequestParam;
import org.springframework.web.servlet.mvc.support.RedirectAttributes;

import com.logitrack.dto.DeliveryForm;
import com.logitrack.dto.DispatchForm;
import com.logitrack.entities.Booking;
import com.logitrack.exception.BusinessRuleException;
import com.logitrack.security.AuthUser;
import com.logitrack.service.InvoiceService;
import com.logitrack.service.TrackingService;

import jakarta.validation.Valid;
import lombok.RequiredArgsConstructor;

/**
 * Transport owner: booking -> dispatch (vehicle + driver) -> checkpoint updates -> delivery confirmation.
 */
@Controller
@RequestMapping("/transporter")
@RequiredArgsConstructor
public class BookingController {

	private final TrackingService trackingService;
	private final InvoiceService invoiceService;
	private final ShipmentViewHelper viewHelper;

	@GetMapping("/bookings")
	public String myBookings(@AuthenticationPrincipal AuthUser me, Model map) {
		map.addAttribute("bookings", trackingService.bookingsForTransporter(me.getId()));
		return "transporter/bookings";
	}

	@GetMapping("/bookings/{id}")
	public String bookingDetails(@PathVariable Long id, @AuthenticationPrincipal AuthUser me, Model map) {
		map.addAttribute("dispatchForm", new DispatchForm());
		map.addAttribute("deliveryForm", new DeliveryForm());
		return showBooking(id, me, map);
	}

	@PostMapping("/bookings/{id}/dispatch")
	public String dispatch(@PathVariable Long id, @Valid @ModelAttribute("dispatchForm") DispatchForm form,
			BindingResult result, @AuthenticationPrincipal AuthUser me, Model map, RedirectAttributes flash) {
		if (result.hasErrors()) {
			map.addAttribute("deliveryForm", new DeliveryForm());
			return showBooking(id, me, map);
		}
		try {
			trackingService.dispatch(id, form, me.getId());
		} catch (BusinessRuleException e) {
			result.reject("dispatch.failed", e.getMessage());
			map.addAttribute("deliveryForm", new DeliveryForm());
			return showBooking(id, me, map);
		}
		flash.addFlashAttribute("msg", "Vehicle and driver assigned. Shipment dispatched.");
		return "redirect:/transporter/bookings/" + id;
	}

	@PostMapping("/checkpoints/{checkpointId}/reach")
	public String markReached(@PathVariable Long checkpointId, @RequestParam Long bookingId,
			@RequestParam(required = false) String remarks, @AuthenticationPrincipal AuthUser me,
			RedirectAttributes flash) {
		try {
			flash.addFlashAttribute("msg", trackingService.markReached(checkpointId, remarks, me.getId()));
		} catch (BusinessRuleException e) {
			flash.addFlashAttribute("error", e.getMessage());
		}
		return "redirect:/transporter/bookings/" + bookingId;
	}

	@PostMapping("/bookings/{id}/deliver")
	public String deliver(@PathVariable Long id, @Valid @ModelAttribute("deliveryForm") DeliveryForm form,
			BindingResult result, @AuthenticationPrincipal AuthUser me, Model map, RedirectAttributes flash) {
		if (result.hasErrors()) {
			map.addAttribute("dispatchForm", new DispatchForm());
			return showBooking(id, me, map);
		}
		try {
			trackingService.confirmDelivery(id, form, me.getId());
		} catch (BusinessRuleException e) {
			result.reject("delivery.failed", e.getMessage());
			map.addAttribute("dispatchForm", new DispatchForm());
			return showBooking(id, me, map);
		}
		flash.addFlashAttribute("msg", "Delivery confirmed. Invoice generated.");
		return "redirect:/transporter/bookings/" + id;
	}

	private String showBooking(Long id, AuthUser me, Model map) {
		Booking booking = trackingService.getForTransporter(id, me.getId());
		map.addAttribute("booking", booking);
		map.addAttribute("shipment", booking.getShipment());
		viewHelper.fillTracking(booking, map);
		map.addAttribute("invoice", invoiceService.findByBooking(booking.getId()).orElse(null));
		return "transporter/booking-details";
	}
}
