package com.logitrack.repository;

import java.util.List;

import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;

import com.logitrack.entities.Quotation;
import com.logitrack.enums.QuotationStatus;

public interface QuotationRepository extends JpaRepository<Quotation, Long> {

	List<Quotation> findByShipmentIdOrderByPriceAsc(Long shipmentId);

	List<Quotation> findByTransporterIdOrderByCreatedOnDesc(Long transporterId);

	boolean existsByShipmentIdAndTransporterId(Long shipmentId, Long transporterId);

	long countByTransporterIdAndStatus(Long transporterId, QuotationStatus status);

	@Query("select q.shipment.id from Quotation q where q.transporter.id = :tid")
	List<Long> findQuotedShipmentIds(@Param("tid") Long transporterId);

	@Query("select count(q) from Quotation q where q.shipment.owner.id = :ownerId and q.status = :status")
	long countForShipper(@Param("ownerId") Long ownerId, @Param("status") QuotationStatus status);
}
