package com.logitrack.service.impl;

import java.util.List;

import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import com.logitrack.dto.QuotationForm;
import com.logitrack.entities.Booking;
import com.logitrack.entities.Quotation;
import com.logitrack.entities.Shipment;
import com.logitrack.entities.User;
import com.logitrack.enums.QuotationStatus;
import com.logitrack.enums.Role;
import com.logitrack.enums.ShipmentStatus;
import com.logitrack.exception.AccessForbiddenException;
import com.logitrack.exception.BusinessRuleException;
import com.logitrack.exception.ResourceNotFoundException;
import com.logitrack.repository.BookingRepository;
import com.logitrack.repository.QuotationRepository;
import com.logitrack.repository.ShipmentRepository;
import com.logitrack.repository.UserRepository;
import com.logitrack.service.QuotationService;

import lombok.RequiredArgsConstructor;

@Service
@Transactional(readOnly = true)
@RequiredArgsConstructor
public class QuotationServiceImpl implements QuotationService {

	private final QuotationRepository quotationRepository;
	private final ShipmentRepository shipmentRepository;
	private final UserRepository userRepository;
	private final BookingRepository bookingRepository;

	@Override
	@Transactional
	public Quotation submit(Long shipmentId, QuotationForm form, Long transporterId) {
		Shipment shipment = shipmentRepository.findById(shipmentId)
				.orElseThrow(() -> new ResourceNotFoundException("Invalid shipment id - shipment not found!"));
		if (shipment.getStatus() != ShipmentStatus.OPEN) {
			throw new BusinessRuleException("This shipment is no longer accepting quotations");
		}
		// business rule: one quotation per transporter per shipment
		if (quotationRepository.existsByShipmentIdAndTransporterId(shipmentId, transporterId)) {
			throw new BusinessRuleException("You have already sent a quotation for this shipment");
		}
		User transporter = userRepository.findById(transporterId)
				.filter(u -> u.getRole() == Role.ROLE_TRANSPORTER)
				.orElseThrow(() -> new AccessForbiddenException("Only transport owners can send quotations"));

		Quotation quotation = new Quotation();
		quotation.setShipment(shipment);
		quotation.setTransporter(transporter);
		quotation.setPrice(form.getPrice());
		quotation.setEstimatedDays(form.getEstimatedDays());
		quotation.setVehicleType(form.getVehicleType());
		quotation.setRemarks(form.getRemarks());
		return quotationRepository.save(quotation);
	}

	@Override
	public List<Quotation> forShipment(Long shipmentId) {
		return quotationRepository.findByShipmentIdOrderByPriceAsc(shipmentId);
	}

	@Override
	public List<Quotation> forTransporter(Long transporterId) {
		return quotationRepository.findByTransporterIdOrderByCreatedOnDesc(transporterId);
	}

	@Override
	public List<Long> quotedShipmentIds(Long transporterId) {
		return quotationRepository.findQuotedShipmentIds(transporterId);
	}

	@Override
	@Transactional
	public Booking accept(Long quotationId, Long shipperId) {
		Quotation accepted = quotationRepository.findById(quotationId)
				.orElseThrow(() -> new ResourceNotFoundException("Invalid quotation id - quotation not found!"));
		Shipment shipment = accepted.getShipment();
		if (!shipment.getOwner().getId().equals(shipperId)) {
			throw new AccessForbiddenException("You can accept quotations only for your own shipments");
		}
		// business rule: only one accepted quotation per shipment
		if (shipment.getStatus() != ShipmentStatus.OPEN || bookingRepository.existsByShipmentId(shipment.getId())) {
			throw new BusinessRuleException("A quotation is already accepted for this shipment");
		}
		if (accepted.getStatus() != QuotationStatus.PENDING) {
			throw new BusinessRuleException("This quotation is no longer available");
		}

		// 1. accept this one, reject the others
		accepted.setStatus(QuotationStatus.ACCEPTED);
		quotationRepository.findByShipmentIdOrderByPriceAsc(shipment.getId()).stream()
				.filter(q -> !q.getId().equals(accepted.getId()) && q.getStatus() == QuotationStatus.PENDING)
				.forEach(q -> q.setStatus(QuotationStatus.REJECTED));

		// 2. shipment is booked
		shipment.setStatus(ShipmentStatus.BOOKED);

		// 3. create the booking
		Booking booking = new Booking();
		booking.setShipment(shipment);
		booking.setQuotation(accepted);
		booking.setTransporter(accepted.getTransporter());
		booking.setAgreedPrice(accepted.getPrice());
		booking = bookingRepository.save(booking);
		booking.setBookingNumber(String.format("LT-BK-%05d", booking.getId()));
		return booking;
	}
}
