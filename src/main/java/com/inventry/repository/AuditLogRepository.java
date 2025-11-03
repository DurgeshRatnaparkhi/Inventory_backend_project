package com.inventry.repository;

import com.inventry.model.AuditLog;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.stereotype.Repository;

import java.util.List;

/**
 * AuditLogRepository provides CRUD operations for the AuditLog entity.
 *
 * Extends JpaRepository to automatically gain standard methods such as:
 * - save() → create or update an audit log record
 * - findById() → fetch an audit log by its ID
 * - findAll() → retrieve all audit log records
 * - deleteById() → remove an audit log by ID
 *
 * Custom Query Methods:
 * - findByWarehouseId(Long warehouseId): Returns all audit logs for a specific warehouse.
 * - findByWarehouseIdIn(List<Long> warehouseIds): Returns all audit logs for a list of warehouses.
 * - findByWarehouseId(Long warehouseId, Pageable pageable): Returns a paginated list of audit logs for a specific warehouse.
 * - findByWarehouseIdIn(List<Long> warehouseIds, Pageable pageable): Returns a paginated list of audit logs for multiple warehouses.
 *
 * Spring Data JPA automatically generates the implementation for these methods at runtime.
 */
@Repository
public interface AuditLogRepository extends JpaRepository<AuditLog, Long> {
    List<AuditLog> findByWarehouseId(Long warehouseId);
    List<AuditLog> findByWarehouseIdIn(List<Long> warehouseIds);

    Page<AuditLog> findByWarehouseId(Long warehouseId, Pageable pageable);
    Page<AuditLog> findByWarehouseIdIn(List<Long> warehouseIds, Pageable pageable);
}
