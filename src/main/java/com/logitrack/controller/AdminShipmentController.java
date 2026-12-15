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
import com.logitrack.enums.Role;
import com.logitrack.enums.ShipmentStatus;
import com.logitrack.exception.BusinessRuleException;
import com.logitrack.security.AuthUser;
import com.logitrack.service.ShipmentService;
import com.logitrack.service.UserService;

import jakarta.validation.Valid;
import lombok.RequiredArgsConstructor;

/**
 * Admin - full CRUD on shipments (entity 2 of 2 with Thymeleaf CRUD).
 */
@Controller
@RequestMapping("/admin/shipments")
@RequiredArgsConstructor
public class AdminShipmentController {

	private final ShipmentService shipmentService;
	private final UserService userService;
	private final ShipmentViewHelper viewHelper;

	@GetMapping
	public String listShipments(@RequestParam(required = false) String keyword,
			@RequestParam(required = false) ShipmentStatus status, Model map) {
		map.addAttribute("shipments", shipmentService.search(null, status, keyword));
		map.addAttribute("keyword", keyword);
		map.addAttribute("status", status);
		map.addAttribute("statuses", ShipmentStatus.values());
		return "admin/shipments/list";
	}

	@GetMapping("/{id}")
	public String shipmentDetails(@PathVariable Long id, Model map) {
		viewHelper.fillDetails(shipmentService.getById(id), map);
		return "shipment/details";
	}

	@GetMapping("/add")
	public String renderAddForm(Model map) {
		map.addAttribute("shipmentForm", new ShipmentForm());
		return showForm(map, "/admin/shipments/add", "Add Shipment");
	}

	@PostMapping("/add")
	public String processAddForm(@Valid @ModelAttribute("shipmentForm") ShipmentForm form, BindingResult result,
			@AuthenticationPrincipal AuthUser me, Model map, RedirectAttributes flash) {
		if (result.hasErrors()) {
			return showForm(map, "/admin/shipments/add", "Add Shipment");
		}
		try {
			shipmentService.create(form, me);
		} catch (BusinessRuleException e) {
			result.reject("shipment.add", e.getMessage());
			return showForm(map, "/admin/shipments/add", "Add Shipment");
		}
		flash.addFlashAttribute("msg", "Shipment added successfully");
		return "redirect:/admin/shipments";
	}

	@GetMapping("/edit/{id}")
	public String renderEditForm(@PathVariable Long id, Model map) {
		map.addAttribute("shipmentForm", shipmentService.toForm(shipmentService.getById(id)));
		return showForm(map, "/admin/shipments/edit/" + id, "Edit Shipment");
	}

	@PostMapping("/edit/{id}")
	public String processEditForm(@PathVariable Long id, @Valid @ModelAttribute("shipmentForm") ShipmentForm form,
			BindingResult result, @AuthenticationPrincipal AuthUser me, Model map, RedirectAttributes flash) {
		if (result.hasErrors()) {
			return showForm(map, "/admin/shipments/edit/" + id, "Edit Shipment");
		}
		try {
			shipmentService.update(id, form, me);
		} catch (BusinessRuleException e) {
			result.reject("shipment.edit", e.getMessage());
			return showForm(map, "/admin/shipments/edit/" + id, "Edit Shipment");
		}
		flash.addFlashAttribute("msg", "Shipment updated successfully");
		return "redirect:/admin/shipments";
	}

	// soft delete: status = CANCELLED
	@GetMapping("/delete/{id}")
	public String deleteShipment(@PathVariable Long id, @AuthenticationPrincipal AuthUser me,
			RedirectAttributes flash) {
		try {
			flash.addFlashAttribute("msg", shipmentService.cancel(id, me));
		} catch (BusinessRuleException e) {
			flash.addFlashAttribute("error", e.getMessage());
		}
		return "redirect:/admin/shipments";
	}

	private String showForm(Model map, String action, String title) {
		map.addAttribute("formAction", action);
		map.addAttribute("formTitle", title);
		map.addAttribute("shippers", userService.activeByRole(Role.ROLE_USER));
		map.addAttribute("adminMode", true);
		return "shipment/form";
	}
}
