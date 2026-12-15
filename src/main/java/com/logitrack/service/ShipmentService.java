package com.logitrack.service;

import java.util.List;

import com.logitrack.dto.ShipmentForm;
import com.logitrack.dto.ShipmentResponse;
import com.logitrack.entities.Shipment;
import com.logitrack.enums.ShipmentStatus;
import com.logitrack.security.AuthUser;

public interface ShipmentService {

	List<Shipment> search(Long ownerId, ShipmentStatus status, String keyword);

	List<Shipment> openShipments(String keyword);

	Shipment getById(Long id);

	/** Shipment if "me" may see it (admin, owner, or a transporter while it is OPEN). */
	Shipment getForViewer(Long id, AuthUser me);

	Shipment create(ShipmentForm form, AuthUser me);

	Shipment update(Long id, ShipmentForm form, AuthUser me);

	String cancel(Long id, AuthUser me);

	ShipmentForm toForm(Shipment shipment);

	ShipmentResponse toResponse(Shipment shipment);
}
