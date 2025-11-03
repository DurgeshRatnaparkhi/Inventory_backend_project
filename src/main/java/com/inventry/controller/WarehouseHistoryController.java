package com.inventry.controller;

import com.inventry.dto.WarehouseHistoryDto;
import com.inventry.model.WarehouseHistory;
import com.inventry.repository.WarehouseHistoryRepository;
import com.inventry.service.WarehouseService;
import com.fasterxml.jackson.databind.ObjectMapper;
import io.swagger.v3.oas.annotations.Operation;
import io.swagger.v3.oas.annotations.tags.Tag;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.PageRequest;
import org.springframework.data.domain.Pageable;
import org.springframework.http.ResponseEntity;
import org.springframework.security.access.prepost.PreAuthorize;
import org.springframework.web.bind.annotation.*;

import java.util.LinkedHashMap;
import java.util.List;
import java.util.Map;

@RestController
@RequestMapping("/api/warehouses")
@Tag(
        name = "Warehouse History Management",
        description = "This controller manages Warehouse History data — including listing paginated history and formatted history details."
)
public class WarehouseHistoryController {

    @Autowired
    private WarehouseHistoryRepository repository;

    @Autowired
    private WarehouseService service;

    private final ObjectMapper objectMapper = new ObjectMapper();

    //  Get Paginated Warehouse History
    @PreAuthorize("hasAnyRole('ADMIN')")
    @GetMapping("/all-history")
    @Operation(
            summary = "Get All Warehouse History (Paginated)",
            description = "This API returns paginated warehouse history records with details like warehouseId, action type, changedBy, and change timestamps."
    )
    public ResponseEntity<Page<Map<String, Object>>> getAllHistory(
            @RequestParam(defaultValue = "0") int page,
            @RequestParam(defaultValue = "10") int size
    ) {
        Pageable pageable = PageRequest.of(page, size);
        Page<WarehouseHistory> list = repository.findAll(pageable);

        Page<Map<String, Object>> result = list.map(h -> {
            try {
                Map<String, Object> map = new LinkedHashMap<>();
                map.put("id", h.getId());
                map.put("warehouseId", h.getWarehouseId());
                map.put("action", h.getAction());
                map.put("changedBy", h.getChangedBy());
                map.put("changedAt", h.getChangedAt());
                map.put("oldData", h.getOldData() != null ? objectMapper.readValue(h.getOldData(), Map.class) : null);
                map.put("newData", h.getNewData() != null ? objectMapper.readValue(h.getNewData(), Map.class) : null);
                return map;
            } catch (Exception e) {
                throw new RuntimeException(e);
            }
        });

        return ResponseEntity.ok(result);
    }

    // Get All Formatted Warehouse History
    @PreAuthorize("hasAnyRole('ADMIN')")
    @GetMapping("/formatted-history")
    @Operation(
            summary = "Get Formatted Warehouse History",
            description = "This API returns a formatted version of warehouse history for easier frontend display. It uses a WarehouseHistoryDto response format."
    )
    public ResponseEntity<List<WarehouseHistoryDto>> getAllFormattedHistory() {
        return ResponseEntity.ok(service.getFormattedHistory());
    }
}
