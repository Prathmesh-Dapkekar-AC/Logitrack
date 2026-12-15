package com.logitrack.controller;

import org.springframework.security.core.annotation.AuthenticationPrincipal;
import org.springframework.stereotype.Controller;
import org.springframework.ui.Model;
import org.springframework.web.bind.annotation.GetMapping;

import com.logitrack.enums.BookingStatus;
import com.logitrack.security.AuthUser;
import com.logitrack.service.DashboardService;
import com.logitrack.service.ShipmentService;
import com.logitrack.service.TrackingService;

import lombok.RequiredArgsConstructor;

@Controller
@RequiredArgsConstructor
public class DashboardController {

	private final DashboardService dashboardService;
	private final ShipmentService shipmentService;
	private final TrackingService trackingService;

	@GetMapping("/admin/dashboard")
	public String adminDashboard(Model map) {
		map.addAttribute("stats", dashboardService.adminStats());
		map.addAttribute("recent", shipmentService.search(null, null, null).stream().limit(6).toList());
		return "admin/dashboard";
	}

	@GetMapping("/user/dashboard")
	public String shipperDashboard(@AuthenticationPrincipal AuthUser me, Model map) {
		map.addAttribute("stats", dashboardService.shipperStats(me.getId()));
		map.addAttribute("recent", shipmentService.search(me.getId(), null, null).stream().limit(5).toList());
		return "user/dashboard";
	}

	@GetMapping("/transporter/dashboard")
	public String transporterDashboard(@AuthenticationPrincipal AuthUser me, Model map) {
		map.addAttribute("stats", dashboardService.transporterStats(me.getId()));
		map.addAttribute("requests", shipmentService.openShipments(null).stream().limit(5).toList());
		map.addAttribute("activeBookings", trackingService.bookingsForTransporter(me.getId()).stream()
				.filter(b -> b.getStatus() != BookingStatus.DELIVERED).toList());
		return "transporter/dashboard";
	}
}
