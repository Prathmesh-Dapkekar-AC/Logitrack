package com.logitrack.controller.api;

import java.util.List;

import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.security.core.annotation.AuthenticationPrincipal;
import org.springframework.web.bind.annotation.DeleteMapping;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.PutMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RequestParam;
import org.springframework.web.bind.annotation.RestController;

import com.logitrack.dto.ApiResponse;
import com.logitrack.dto.ShipmentForm;
import com.logitrack.dto.ShipmentResponse;
import com.logitrack.entities.Shipment;
import com.logitrack.enums.ShipmentStatus;
import com.logitrack.security.AuthUser;
import com.logitrack.service.ShipmentService;

import jakarta.validation.Valid;
import lombok.RequiredArgsConstructor;

/**
 * REST API for the Shipment resource (tested in Postman).
 * Same service layer as the Thymeleaf pages; entities are never returned, only DTOs.
 */
@RestController
@RequestMapping("/api/shipments")
@RequiredArgsConstructor
public class ShipmentRestController {

	private final ShipmentService shipmentService;

	// GET /api/shipments?keyword=pune&status=OPEN
	@GetMapping
	public ResponseEntity<List<ShipmentResponse>> listShipments(@AuthenticationPrincipal AuthUser me,
			@RequestParam(required = false) String keyword, @RequestParam(required = false) ShipmentStatus status) {
		List<Shipment> shipments = switch (me.getRole()) {
			case ROLE_ADMIN -> shipmentService.search(null, status, keyword);
			case ROLE_USER -> shipmentService.search(me.getId(), status, keyword);
			case ROLE_TRANSPORTER -> shipmentService.openShipments(keyword);
		};
		return ResponseEntity.ok(shipments.stream().map(shipmentService::toResponse).toList());
	}

	// GET /api/shipments/{id}
	@GetMapping("/{id}")
	public ResponseEntity<ShipmentResponse> getShipment(@PathVariable Long id, @AuthenticationPrincipal AuthUser me) {
		return ResponseEntity.ok(shipmentService.toResponse(shipmentService.getForViewer(id, me)));
	}

	// POST /api/shipments -> 201 Created
	@PostMapping
	public ResponseEntity<ShipmentResponse> createShipment(@RequestBody @Valid ShipmentForm form,
			@AuthenticationPrincipal AuthUser me) {
		Shipment shipment = shipmentService.create(form, me);
		return ResponseEntity.status(HttpStatus.CREATED).body(shipmentService.toResponse(shipment));
	}

	// PUT /api/shipments/{id}
	@PutMapping("/{id}")
	public ResponseEntity<ShipmentResponse> updateShipment(@PathVariable Long id, @RequestBody @Valid ShipmentForm form,
			@AuthenticationPrincipal AuthUser me) {
		return ResponseEntity.ok(shipmentService.toResponse(shipmentService.update(id, form, me)));
	}

	// DELETE /api/shipments/{id} -> soft delete (CANCELLED)
	@DeleteMapping("/{id}")
	public ResponseEntity<ApiResponse> deleteShipment(@PathVariable Long id, @AuthenticationPrincipal AuthUser me) {
		return ResponseEntity.ok(new ApiResponse("success", shipmentService.cancel(id, me)));
	}
}
