package com.logitrack.enums;

/**
 * OPEN -> BOOKED -> DISPATCHED -> IN_TRANSIT -> DELIVERED
 * CANCELLED is used as the soft delete of a shipment.
 */
public enum ShipmentStatus {
	OPEN, BOOKED, DISPATCHED, IN_TRANSIT, DELIVERED, CANCELLED
}
