package com.logitrack.service;

import java.util.List;
import java.util.Optional;

import com.logitrack.entities.Booking;
import com.logitrack.entities.Invoice;
import com.logitrack.security.AuthUser;

public interface InvoiceService {

	Invoice generate(Booking booking);

	Optional<Invoice> findByBooking(Long bookingId);

	Invoice getForViewer(Long invoiceId, AuthUser me);

	List<Invoice> listFor(AuthUser me);

	String markPaid(Long invoiceId, AuthUser me);
}
