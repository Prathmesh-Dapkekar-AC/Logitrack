package com.logitrack.repository;

import java.util.List;
import java.util.Optional;

import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;

import com.logitrack.entities.Invoice;

public interface InvoiceRepository extends JpaRepository<Invoice, Long> {

	Optional<Invoice> findByBookingId(Long bookingId);

	boolean existsByBookingId(Long bookingId);

	List<Invoice> findAllByOrderByIdDesc();

	@Query("select i from Invoice i where i.booking.shipment.owner.id = :ownerId order by i.id desc")
	List<Invoice> findForShipper(@Param("ownerId") Long ownerId);

	@Query("select i from Invoice i where i.booking.transporter.id = :tid order by i.id desc")
	List<Invoice> findForTransporter(@Param("tid") Long transporterId);

	@Query("select coalesce(sum(i.totalAmount), 0.0) from Invoice i")
	double totalBilled();

	@Query("select coalesce(sum(i.totalAmount), 0.0) from Invoice i where i.booking.transporter.id = :tid")
	double totalEarned(@Param("tid") Long transporterId);
}
