package com.portal.service;

import java.util.Map;

public interface DashboardService {
    Map<String, Object> getDashboard(Long userId);
}
