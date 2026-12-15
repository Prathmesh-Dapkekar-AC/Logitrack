package com.logitrack.service.impl;

import java.time.LocalDate;
import java.util.List;
import java.util.Optional;

import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import com.logitrack.entities.Booking;
import com.logitrack.entities.Invoice;
import com.logitrack.enums.PaymentStatus;
import com.logitrack.exception.AccessForbiddenException;
import com.logitrack.exception.BusinessRuleException;
import com.logitrack.exception.ResourceNotFoundException;
import com.logitrack.repository.InvoiceRepository;
import com.logitrack.security.AuthUser;
import com.logitrack.service.InvoiceService;

import lombok.RequiredArgsConstructor;

@Service
@Transactional(readOnly = true)
@RequiredArgsConstructor
public class InvoiceServiceImpl implements InvoiceService {

	private static final double GST_PERCENT = 18.0;

	private final InvoiceRepository invoiceRepository;

	@Override
	@Transactional
	public Invoice generate(Booking booking) {
		Optional<Invoice> existing = invoiceRepository.findByBookingId(booking.getId());
		if (existing.isPresent()) {
			return existing.get();
		}
		Invoice invoice = new Invoice();
		invoice.setBooking(booking);
		invoice.setAmount(booking.getAgreedPrice());
		invoice.setTaxPercent(GST_PERCENT);
		invoice.setTaxAmount(round(booking.getAgreedPrice() * GST_PERCENT / 100));
		invoice.setTotalAmount(round(invoice.getAmount() + invoice.getTaxAmount()));
		invoice.setIssuedOn(LocalDate.now());
		invoice = invoiceRepository.save(invoice);
		invoice.setInvoiceNumber(String.format("LT-INV-%05d", invoice.getId()));
		return invoice;
	}

	@Override
	public Optional<Invoice> findByBooking(Long bookingId) {
		return invoiceRepository.findByBookingId(bookingId);
	}

	@Override
	public Invoice getForViewer(Long invoiceId, AuthUser me) {
		Invoice invoice = invoiceRepository.findById(invoiceId)
				.orElseThrow(() -> new ResourceNotFoundException("Invalid invoice id - invoice not found!"));
		Booking booking = invoice.getBooking();
		boolean allowed = me.isAdmin()
				|| booking.getShipment().getOwner().getId().equals(me.getId())
				|| booking.getTransporter().getId().equals(me.getId());
		if (!allowed) {
			throw new AccessForbiddenException("You are not allowed to view this invoice");
		}
		return invoice;
	}

	@Override
	public List<Invoice> listFor(AuthUser me) {
		return switch (me.getRole()) {
			case ROLE_ADMIN -> invoiceRepository.findAllByOrderByIdDesc();
			case ROLE_USER -> invoiceRepository.findForShipper(me.getId());
			case ROLE_TRANSPORTER -> invoiceRepository.findForTransporter(me.getId());
		};
	}

	@Override
	@Transactional
	public String markPaid(Long invoiceId, AuthUser me) {
		Invoice invoice = getForViewer(invoiceId, me);
		if (!invoice.getBooking().getShipment().getOwner().getId().equals(me.getId())) {
			throw new AccessForbiddenException("Only the shipper can pay this invoice");
		}
		if (invoice.getPaymentStatus() == PaymentStatus.PAID) {
			throw new BusinessRuleException("Invoice is already paid");
		}
		invoice.setPaymentStatus(PaymentStatus.PAID); // simulated payment, no gateway
		return "Invoice " + invoice.getInvoiceNumber() + " marked as paid";
	}

	private static double round(double value) {
		return Math.round(value * 100.0) / 100.0;
	}
}
