package com.inventry.service.serviceimpl;

import com.inventry.model.AuditLog;
import com.inventry.model.User;
import com.inventry.repository.AuditLogRepository;
import com.inventry.repository.UserRepository;
import com.inventry.service.AuditLogService;
import lombok.RequiredArgsConstructor;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;
import org.springframework.security.core.Authentication;
import org.springframework.security.core.context.SecurityContextHolder;
import org.springframework.stereotype.Service;

import java.time.LocalDateTime;
import java.util.List;

@Service
@RequiredArgsConstructor
public class AuditLogServiceImpl implements AuditLogService {

    private final AuditLogRepository auditLogRepository;
    private final UserRepository userRepository;

    @Override
    public void logAction(String entityName,
                          String action,
                          Long userId,
                          Long productId,
                          Integer quantity,
                          Long warehouseId) {

        //  Always resolve userId from JWT if not provided
        if (userId == null) {
            Authentication auth = SecurityContextHolder.getContext().getAuthentication();
            if (auth == null || !auth.isAuthenticated()) {
                throw new RuntimeException("Unauthenticated action, cannot log user");
            }
            String username = auth.getName(); // JWT username
            User user = userRepository.findByUsername(username)
                    .orElseThrow(() -> new RuntimeException("User not found in DB"));
            userId = user.getId();
        }

        AuditLog log = AuditLog.builder()
                .entityName(entityName)
                .action(action) // CREATE, CANCEL, UPDATE, DELETE
                .userId(userId)
                .productId(productId)
                .quantity(quantity)
                .warehouseId(warehouseId)
                .timestamp(LocalDateTime.now()) // auto-log time
                .build();

        auditLogRepository.save(log);
    }

    @Override
    public List<AuditLog> getAllLogs() {
        return auditLogRepository.findAll();
    }

    @Override
    public List<AuditLog> getLogsForWarehouse(Long warehouseId) {
        return auditLogRepository.findByWarehouseId(warehouseId);
    }

    @Override
    public List<AuditLog> getLogsForWarehouses(List<Long> warehouseIds) {
        return auditLogRepository.findByWarehouseIdIn(warehouseIds);
    }


    // ---------- With pagination ----------
    @Override
    public Page<AuditLog> getAllLogs(Pageable pageable) {
        return auditLogRepository.findAll(pageable);
    }

    @Override
    public Page<AuditLog> getLogsForWarehouse(Long warehouseId, Pageable pageable) {
        return auditLogRepository.findByWarehouseId(warehouseId, pageable);
    }

    @Override
    public Page<AuditLog> getLogsForWarehouses(List<Long> warehouseIds, Pageable pageable) {
        return auditLogRepository.findByWarehouseIdIn(warehouseIds, pageable);
    }
}
