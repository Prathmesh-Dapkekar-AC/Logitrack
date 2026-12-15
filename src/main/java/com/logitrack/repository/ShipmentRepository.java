package com.logitrack.repository;

import java.util.Collection;
import java.util.List;

import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;

import com.logitrack.entities.Shipment;
import com.logitrack.enums.ShipmentStatus;

public interface ShipmentRepository extends JpaRepository<Shipment, Long> {

	/**
	 * One search query used by shipper, transporter and admin screens.
	 * Any parameter passed as null is ignored. keyword must already be "%text%" in lower case.
	 */
	@Query("""
			select s from Shipment s
			where (:ownerId is null or s.owner.id = :ownerId)
			  and (:status is null or s.status = :status)
			  and (:kw is null or lower(s.title) like :kw or lower(s.pickupCity) like :kw
			       or lower(s.dropCity) like :kw or lower(s.cargoType) like :kw)
			order by s.createdOn desc
			""")
	List<Shipment> search(@Param("ownerId") Long ownerId, @Param("status") ShipmentStatus status,
			@Param("kw") String keyword);

	long countByStatus(ShipmentStatus status);

	long countByStatusIn(Collection<ShipmentStatus> statuses);

	long countByOwnerId(Long ownerId);

	long countByOwnerIdAndStatus(Long ownerId, ShipmentStatus status);

	long countByOwnerIdAndStatusIn(Long ownerId, Collection<ShipmentStatus> statuses);
}
