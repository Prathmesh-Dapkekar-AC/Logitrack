package com.logitrack.service;

import java.util.Map;

public interface DashboardService {

	Map<String, Object> adminStats();

	Map<String, Object> shipperStats(Long shipperId);

	Map<String, Object> transporterStats(Long transporterId);
}
