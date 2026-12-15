package com.logitrack.controller;

import org.springframework.security.core.annotation.AuthenticationPrincipal;
import org.springframework.stereotype.Controller;
import org.springframework.ui.Model;
import org.springframework.validation.BindingResult;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.ModelAttribute;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestParam;
import org.springframework.web.servlet.mvc.support.RedirectAttributes;

import com.logitrack.dto.QuotationForm;
import com.logitrack.entities.Booking;
import com.logitrack.entities.Quotation;
import com.logitrack.exception.BusinessRuleException;
import com.logitrack.security.AuthUser;
import com.logitrack.service.QuotationService;
import com.logitrack.service.ShipmentService;

import jakarta.validation.Valid;
import lombok.RequiredArgsConstructor;

/**
 * Quotation process:
 * transport owners browse open requests and send a quotation,
 * the shipper compares all quotations and accepts one.
 */
@Controller
@RequiredArgsConstructor
public class QuotationController {

	private final QuotationService quotationService;
	private final ShipmentService shipmentService;

	// ---------- transporter : open requests ----------
	@GetMapping("/transporter/requests")
	public String openRequests(@AuthenticationPrincipal AuthUser me, @RequestParam(required = false) String keyword,
			Model map) {
		map.addAttribute("shipments", shipmentService.openShipments(keyword));
		map.addAttribute("quotedIds", quotationService.quotedShipmentIds(me.getId()));
		map.addAttribute("keyword", keyword);
		return "transporter/requests";
	}

	@GetMapping("/transporter/requests/{shipmentId}")
	public String renderQuoteForm(@PathVariable Long shipmentId, @AuthenticationPrincipal AuthUser me, Model map) {
		map.addAttribute("quotationForm", new QuotationForm());
		return showQuoteForm(shipmentId, me, map);
	}

	@PostMapping("/transporter/requests/{shipmentId}")
	public String processQuoteForm(@PathVariable Long shipmentId,
			@Valid @ModelAttribute("quotationForm") QuotationForm form, BindingResult result,
			@AuthenticationPrincipal AuthUser me, Model map, RedirectAttributes flash) {
		if (result.hasErrors()) {
			return showQuoteForm(shipmentId, me, map);
		}
		try {
			quotationService.submit(shipmentId, form, me.getId());
		} catch (BusinessRuleException e) {
			result.reject("quote.failed", e.getMessage());
			return showQuoteForm(shipmentId, me, map);
		}
		flash.addFlashAttribute("msg", "Quotation sent to the shipper");
		return "redirect:/transporter/quotations";
	}

	@GetMapping("/transporter/quotations")
	public String myQuotations(@AuthenticationPrincipal AuthUser me, Model map) {
		map.addAttribute("quotations", quotationService.forTransporter(me.getId()));
		return "transporter/quotations";
	}

	// ---------- shipper : accept one quotation ----------
	@PostMapping("/user/quotations/{quotationId}/accept")
	public String accept(@PathVariable Long quotationId, @AuthenticationPrincipal AuthUser me,
			RedirectAttributes flash) {
		try {
			Booking booking = quotationService.accept(quotationId, me.getId());
			flash.addFlashAttribute("msg", "Quotation accepted. Booking confirmed with "
					+ booking.getTransporter().getCompanyName() + ".");
			return "redirect:/user/shipments/" + booking.getShipment().getId();
		} catch (BusinessRuleException e) {
			flash.addFlashAttribute("error", e.getMessage());
			return "redirect:/user/shipments";
		}
	}

	private String showQuoteForm(Long shipmentId, AuthUser me, Model map) {
		map.addAttribute("shipment", shipmentService.getForViewer(shipmentId, me));
		map.addAttribute("alreadyQuoted", quotationService.quotedShipmentIds(me.getId()).contains(shipmentId));
		map.addAttribute("quoteCount", quotationService.forShipment(shipmentId).size());
		Quotation mine = quotationService.forShipment(shipmentId).stream()
				.filter(q -> q.getTransporter().getId().equals(me.getId())).findFirst().orElse(null);
		map.addAttribute("myQuote", mine);
		return "transporter/quote-form";
	}
}
