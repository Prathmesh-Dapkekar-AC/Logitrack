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

import com.logitrack.dto.ShipmentForm;
import com.logitrack.entities.Shipment;
import com.logitrack.enums.ShipmentStatus;
import com.logitrack.exception.BusinessRuleException;
import com.logitrack.security.AuthUser;
import com.logitrack.service.ShipmentService;

import jakarta.validation.Valid;
import lombok.RequiredArgsConstructor;

/**
 * Shipper (ROLE_USER): create, search and follow own shipments.
 */
@Controller
@RequestMapping("/user/shipments")
@RequiredArgsConstructor
public class ShipmentController {

	private final ShipmentService shipmentService;
	private final ShipmentViewHelper viewHelper;

	@GetMapping
	public String myShipments(@AuthenticationPrincipal AuthUser me, @RequestParam(required = false) String keyword,
			@RequestParam(required = false) ShipmentStatus status, Model map) {
		map.addAttribute("shipments", shipmentService.search(me.getId(), status, keyword));
		map.addAttribute("keyword", keyword);
		map.addAttribute("status", status);
		map.addAttribute("statuses", ShipmentStatus.values());
		return "user/shipments";
	}

	@GetMapping("/new")
	public String renderNewForm(Model map) {
		map.addAttribute("shipmentForm", new ShipmentForm());
		return showForm(map, "/user/shipments/new", "Create Shipment Request");
	}

	@PostMapping("/new")
	public String processNewForm(@Valid @ModelAttribute("shipmentForm") ShipmentForm form, BindingResult result,
			@AuthenticationPrincipal AuthUser me, Model map, RedirectAttributes flash) {
		if (result.hasErrors()) {
			return showForm(map, "/user/shipments/new", "Create Shipment Request");
		}
		Shipment shipment = shipmentService.create(form, me);
		flash.addFlashAttribute("msg", "Shipment request published. Transport owners can now send quotations.");
		return "redirect:/user/shipments/" + shipment.getId();
	}

	// a submitted shipment can no longer be edited by the shipper
	@GetMapping("/edit/{id}")
	public String editNotAllowed(@PathVariable Long id, RedirectAttributes flash) {
		flash.addFlashAttribute("error", "Shipment details cannot be edited once the request is submitted");
		return "redirect:/user/shipments/" + id;
	}

	@GetMapping("/cancel/{id}")
	public String cancel(@PathVariable Long id, @AuthenticationPrincipal AuthUser me, RedirectAttributes flash) {
		try {
			flash.addFlashAttribute("msg", shipmentService.cancel(id, me));
		} catch (BusinessRuleException e) {
			flash.addFlashAttribute("error", e.getMessage());
		}
		return "redirect:/user/shipments";
	}

	@GetMapping("/{id}")
	public String details(@PathVariable Long id, @AuthenticationPrincipal AuthUser me, Model map) {
		viewHelper.fillDetails(shipmentService.getForViewer(id, me), map);
		return "shipment/details";
	}

	private String showForm(Model map, String action, String title) {
		map.addAttribute("formAction", action);
		map.addAttribute("formTitle", title);
		map.addAttribute("adminMode", false);
		return "shipment/form";
	}
}
