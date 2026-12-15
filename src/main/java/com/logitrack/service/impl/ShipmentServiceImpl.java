package com.logitrack.service.impl;

import java.util.List;

import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import com.logitrack.dto.ShipmentForm;
import com.logitrack.dto.ShipmentResponse;
import com.logitrack.entities.Shipment;
import com.logitrack.entities.User;
import com.logitrack.enums.QuotationStatus;
import com.logitrack.enums.Role;
import com.logitrack.enums.ShipmentStatus;
import com.logitrack.exception.AccessForbiddenException;
import com.logitrack.exception.BusinessRuleException;
import com.logitrack.exception.ResourceNotFoundException;
import com.logitrack.repository.ShipmentRepository;
import com.logitrack.repository.UserRepository;
import com.logitrack.security.AuthUser;
import com.logitrack.service.ShipmentService;

import lombok.RequiredArgsConstructor;

@Service
@Transactional(readOnly = true)
@RequiredArgsConstructor
public class ShipmentServiceImpl implements ShipmentService {

	private final ShipmentRepository shipmentRepository;
	private final UserRepository userRepository;

	@Override
	public List<Shipment> search(Long ownerId, ShipmentStatus status, String keyword) {
		return shipmentRepository.search(ownerId, status, toLike(keyword));
	}

	@Override
	public List<Shipment> openShipments(String keyword) {
		return search(null, ShipmentStatus.OPEN, keyword);
	}

	@Override
	public Shipment getById(Long id) {
		return shipmentRepository.findById(id)
				.orElseThrow(() -> new ResourceNotFoundException("Invalid shipment id - shipment not found!"));
	}

	@Override
	public Shipment getForViewer(Long id, AuthUser me) {
		Shipment shipment = getById(id);
		boolean allowed = me.isAdmin()
				|| shipment.getOwner().getId().equals(me.getId())
				|| (me.isTransporter() && shipment.getStatus() == ShipmentStatus.OPEN);
		if (!allowed) {
			throw new AccessForbiddenException("You are not allowed to access this shipment");
		}
		return shipment;
	}

	@Override
	@Transactional
	public Shipment create(ShipmentForm form, AuthUser me) {
		Long ownerId = me.isAdmin() ? form.getOwnerId() : me.getId();
		if (ownerId == null) {
			throw new BusinessRuleException("Please select the shipper (owner) of this shipment");
		}
		Shipment shipment = new Shipment();
		copy(form, shipment);
		shipment.setOwner(findShipper(ownerId));
		return shipmentRepository.save(shipment);
	}

	@Override
	@Transactional
	public Shipment update(Long id, ShipmentForm form, AuthUser me) {
		if (!me.isAdmin()) {
			throw new BusinessRuleException("Shipment details cannot be edited once the request is submitted");
		}
		Shipment shipment = getOwnedOrAdmin(id, me);
		if (shipment.getStatus() != ShipmentStatus.OPEN) {
			throw new BusinessRuleException("Only OPEN shipments can be edited (current status: "
					+ shipment.getStatus() + ")");
		}
		copy(form, shipment);
		if (me.isAdmin() && form.getOwnerId() != null
				&& !form.getOwnerId().equals(shipment.getOwner().getId())) {
			shipment.setOwner(findShipper(form.getOwnerId()));
		}
		return shipment; // dirty checking
	}

	@Override
	@Transactional
	public String cancel(Long id, AuthUser me) {
		Shipment shipment = getOwnedOrAdmin(id, me);
		if (shipment.getStatus() != ShipmentStatus.OPEN) {
			throw new BusinessRuleException("Only shipments that are not booked yet can be cancelled");
		}
		shipment.setStatus(ShipmentStatus.CANCELLED); // soft delete
		// close pending quotations (lazy collection loaded inside the transaction)
		shipment.getQuotations().stream()
				.filter(q -> q.getStatus() == QuotationStatus.PENDING)
				.forEach(q -> q.setStatus(QuotationStatus.REJECTED));
		return "Shipment #" + shipment.getId() + " cancelled";
	}

	@Override
	public ShipmentForm toForm(Shipment s) {
		ShipmentForm form = new ShipmentForm();
		form.setId(s.getId());
		form.setTitle(s.getTitle());
		form.setCargoType(s.getCargoType());
		form.setWeightKg(s.getWeightKg());
		form.setQuantity(s.getQuantity());
		form.setPickupCity(s.getPickupCity());
		form.setPickupAddress(s.getPickupAddress());
		form.setDropCity(s.getDropCity());
		form.setDropAddress(s.getDropAddress());
		form.setPickupDate(s.getPickupDate());
		form.setBudget(s.getBudget());
		form.setOwnerId(s.getOwner().getId());
		return form;
	}

	@Override
	public ShipmentResponse toResponse(Shipment s) {
		return new ShipmentResponse(s.getId(), s.getTitle(), s.getCargoType(), s.getWeightKg(), s.getQuantity(),
				s.getPickupCity(), s.getPickupAddress(), s.getDropCity(), s.getDropAddress(), s.getPickupDate(),
				s.getBudget(), s.getStatus(), s.getOwner().getId(), s.getOwner().getFullName(), s.getCreatedOn());
	}

	private Shipment getOwnedOrAdmin(Long id, AuthUser me) {
		Shipment shipment = getById(id);
		if (!me.isAdmin() && !shipment.getOwner().getId().equals(me.getId())) {
			throw new AccessForbiddenException("You can change only your own shipments");
		}
		return shipment;
	}

	private User findShipper(Long ownerId) {
		return userRepository.findById(ownerId)
				.filter(u -> u.getRole() == Role.ROLE_USER && u.isStatus())
				.orElseThrow(() -> new BusinessRuleException("Shipment owner must be an active shipper"));
	}

	private void copy(ShipmentForm form, Shipment s) {
		s.setTitle(form.getTitle().trim());
		s.setCargoType(form.getCargoType());
		s.setWeightKg(form.getWeightKg());
		s.setQuantity(form.getQuantity());
		s.setPickupCity(form.getPickupCity().trim());
		s.setPickupAddress(form.getPickupAddress());
		s.setDropCity(form.getDropCity().trim());
		s.setDropAddress(form.getDropAddress());
		s.setPickupDate(form.getPickupDate());
		s.setBudget(form.getBudget());
	}

	private String toLike(String keyword) {
		return (keyword == null || keyword.isBlank()) ? null : "%" + keyword.trim().toLowerCase() + "%";
	}
}
