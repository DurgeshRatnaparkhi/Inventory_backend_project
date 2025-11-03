package com.inventry.service;

import com.inventry.model.AuditLog;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;

import java.util.List;

public interface AuditLogService {

    // Log an action performed on an entity by a user
    void logAction(String entityName,
                   String action,
                   Long userId,
                   Long productId,
                   Integer quantity,
                   Long warehouseId);

    // Fetch all audit logs without pagination
    List<AuditLog> getAllLogs();

    // Fetch audit logs for a specific warehouse without pagination
    List<AuditLog> getLogsForWarehouse(Long warehouseId);

    // Fetch audit logs for multiple warehouses without pagination
    List<AuditLog> getLogsForWarehouses(List<Long> warehouseIds);

    // Fetch all audit logs with pagination support
    Page<AuditLog> getAllLogs(Pageable pageable);

    // Fetch audit logs for a specific warehouse with pagination
    Page<AuditLog> getLogsForWarehouse(Long warehouseId, Pageable pageable);

    // Fetch audit logs for multiple warehouses with pagination
    Page<AuditLog> getLogsForWarehouses(List<Long> warehouseIds, Pageable pageable);
}
