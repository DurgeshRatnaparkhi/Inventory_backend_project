package com.inventry.dto;

import lombok.Getter;
import lombok.Setter;

import java.time.LocalDateTime;
import java.util.Map;

@Getter
@Setter
public class WarehouseHistoryDto {
    private Long id;
    private Long warehouseId;
    private String action;
    private String changedBy;
    private LocalDateTime changedAt;

    private Map<String, Object> oldData;  //  Parsed JSON
    private Map<String, Object> newData;  // Parsed JSON
}

