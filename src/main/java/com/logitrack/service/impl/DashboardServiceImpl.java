package com.logitrack.service.impl;

import java.util.LinkedHashMap;
import java.util.List;
import java.util.Map;

import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import com.logitrack.enums.BookingStatus;
import com.logitrack.enums.QuotationStatus;
import com.logitrack.enums.Role;
import com.logitrack.enums.ShipmentStatus;
import com.logitrack.repository.BookingRepository;
import com.logitrack.repository.InvoiceRepository;
import com.logitrack.repository.QuotationRepository;
import com.logitrack.repository.ShipmentRepository;
import com.logitrack.repository.UserRepository;
import com.logitrack.service.DashboardService;

import lombok.RequiredArgsConstructor;

@Service
@Transactional(readOnly = true)
@RequiredArgsConstructor
public class DashboardServiceImpl implements DashboardService {

	private static final List<ShipmentStatus> ACTIVE = List.of(ShipmentStatus.BOOKED, ShipmentStatus.DISPATCHED,
			ShipmentStatus.IN_TRANSIT);

	private final UserRepository userRepository;
	private final ShipmentRepository shipmentRepository;
	private final QuotationRepository quotationRepository;
	private final BookingRepository bookingRepository;
	private final InvoiceRepository invoiceRepository;

	@Override
	public Map<String, Object> adminStats() {
		Map<String, Object> stats = new LinkedHashMap<>();
		stats.put("shippers", userRepository.countByRole(Role.ROLE_USER));
		stats.put("transporters", userRepository.countByRole(Role.ROLE_TRANSPORTER));
		stats.put("openShipments", shipmentRepository.countByStatus(ShipmentStatus.OPEN));
		stats.put("activeShipments", shipmentRepository.countByStatusIn(ACTIVE));
		stats.put("delivered", shipmentRepository.countByStatus(ShipmentStatus.DELIVERED));
		stats.put("billed", invoiceRepository.totalBilled());
		return stats;
	}

	@Override
	public Map<String, Object> shipperStats(Long shipperId) {
		Map<String, Object> stats = new LinkedHashMap<>();
		stats.put("total", shipmentRepository.countByOwnerId(shipperId));
		stats.put("open", shipmentRepository.countByOwnerIdAndStatus(shipperId, ShipmentStatus.OPEN));
		stats.put("pendingQuotes", quotationRepository.countForShipper(shipperId, QuotationStatus.PENDING));
		stats.put("active", shipmentRepository.countByOwnerIdAndStatusIn(shipperId, ACTIVE));
		stats.put("delivered", shipmentRepository.countByOwnerIdAndStatus(shipperId, ShipmentStatus.DELIVERED));
		return stats;
	}

	@Override
	public Map<String, Object> transporterStats(Long transporterId) {
		Map<String, Object> stats = new LinkedHashMap<>();
		stats.put("openRequests", shipmentRepository.countByStatus(ShipmentStatus.OPEN));
		stats.put("pendingQuotes", quotationRepository.countByTransporterIdAndStatus(transporterId, QuotationStatus.PENDING));
		stats.put("toDispatch", bookingRepository.countByTransporterIdAndStatus(transporterId, BookingStatus.CONFIRMED));
		stats.put("onRoad", bookingRepository.countByTransporterIdAndStatus(transporterId, BookingStatus.DISPATCHED));
		stats.put("delivered", bookingRepository.countByTransporterIdAndStatus(transporterId, BookingStatus.DELIVERED));
		stats.put("earned", invoiceRepository.totalEarned(transporterId));
		return stats;
	}
}
