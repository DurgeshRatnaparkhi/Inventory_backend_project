package com.inventry.controller;

import com.inventry.dto.AuditLogDTO;
import com.inventry.model.AuditLog;
import com.inventry.model.Product;
import com.inventry.model.User;
import com.inventry.model.Warehouse;
import com.inventry.repository.ProductRepository;
import com.inventry.repository.UserRepository;
import com.inventry.repository.WarehouseRepository;
import com.inventry.service.AuditLogService;
import io.swagger.v3.oas.annotations.Operation;
import io.swagger.v3.oas.annotations.responses.ApiResponse;
import io.swagger.v3.oas.annotations.tags.Tag;
import lombok.RequiredArgsConstructor;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;
import org.springframework.http.ResponseEntity;
import org.springframework.security.access.prepost.PreAuthorize;
import org.springframework.security.core.Authentication;
import org.springframework.web.bind.annotation.*;

import java.util.List;

/**
 * Controller responsible for handling audit log operations.
 * Supports fetching all logs or manager-specific logs with pagination.
 */
@RestController
@RequestMapping("/audit-logs")
@RequiredArgsConstructor
@Tag(name = "Audit Log Management", description = "APIs for viewing and managing system audit logs for admins and managers")
public class AuditLogController {

    private final AuditLogService auditLogService;
    private final UserRepository userRepository;
    private final ProductRepository productRepository;
    private final WarehouseRepository warehouseRepository;

    /**
     * Get all audit logs with pagination
     * Example: GET /audit-logs?page=0&size=10&sort=timestamp,desc
     */
    @Operation(
            summary = "Fetch all audit logs",
            description = "Retrieves a paginated list of all system audit logs. Accessible by ADMIN, AUDITOR, and MANAGER roles."
    )

    @GetMapping
    public ResponseEntity<Page<AuditLogDTO>> getAllLogs(Authentication authentication, Pageable pageable) {

        String currentUsername = authentication.getName();
        User currentUser = userRepository.findByUsername(currentUsername)
                .orElseThrow(() -> new RuntimeException("User not found"));

        Page<AuditLog> logs = auditLogService.getAllLogs(pageable);

        Page<AuditLogDTO> dtoPage = logs.map(log -> {
            User logUser = log.getUserId() != null
                    ? userRepository.findById(log.getUserId()).orElse(null)
                    : null;

            Product product = log.getProductId() != null
                    ? productRepository.findById(log.getProductId()).orElse(null)
                    : null;

            Warehouse warehouse = log.getWarehouseId() != null
                    ? warehouseRepository.findById(log.getWarehouseId()).orElse(null)
                    : null;

            String entityName = log.getEntityName();
            if ("CANCEL".equalsIgnoreCase(log.getAction())) {
                entityName = "Cancelled-" + entityName;
            }

            return new AuditLogDTO(
                    log.getId(),
                    entityName,
                    log.getAction(),
                    logUser != null ? logUser.getName() : currentUser.getName(),
                    product != null ? product.getName() : "Unknown",
                    log.getQuantity(),
                    warehouse != null ? warehouse.getName() : "Unknown",
                    log.getTimestamp()
            );
        });

        return ResponseEntity.ok(dtoPage);
    }

    /**
     * Manager-specific logs for their warehouses with pagination
     * Example: GET /audit-logs/my-warehouses?page=0&size=10&sort=timestamp,desc
     */
    @Operation(
            summary = "Fetch manager-specific audit logs",
            description = "Retrieves audit logs related only to the warehouses managed by the currently authenticated MANAGER."
    )

    @PreAuthorize("hasRole('MANAGER')")
    @GetMapping("/my-warehouses")
    public ResponseEntity<Page<AuditLogDTO>> getLogsForManagerWarehouses(Authentication authentication,
                                                                         Pageable pageable) {

        String username = authentication.getName();
        User user = userRepository.findByUsername(username)
                .orElseThrow(() -> new RuntimeException("User not found"));

        if (user.getWarehouses() == null || user.getWarehouses().isEmpty()) {
            return ResponseEntity.ok(Page.empty(pageable));
        }

        List<Long> warehouseIds = user.getWarehouses().stream()
                .map(Warehouse::getId)
                .toList();

        Page<AuditLog> logs = auditLogService.getLogsForWarehouses(warehouseIds, pageable);

        Page<AuditLogDTO> dtoPage = logs.map(log -> {
            User logUser = log.getUserId() != null
                    ? userRepository.findById(log.getUserId()).orElse(null)
                    : null;

            Product product = log.getProductId() != null
                    ? productRepository.findById(log.getProductId()).orElse(null)
                    : null;

            Warehouse warehouse = log.getWarehouseId() != null
                    ? warehouseRepository.findById(log.getWarehouseId()).orElse(null)
                    : null;

            String entityName = log.getEntityName();
            if ("CANCEL".equalsIgnoreCase(log.getAction())) {
                entityName = "Cancelled-" + entityName;
            }

            return new AuditLogDTO(
                    log.getId(),
                    entityName,
                    log.getAction(),
                    logUser != null ? logUser.getName() : user.getName(),
                    product != null ? product.getName() : "Unknown",
                    log.getQuantity(),
                    warehouse != null ? warehouse.getName() : "Unknown",
                    log.getTimestamp()
            );
        });

        return ResponseEntity.ok(dtoPage);
    }
}
