package com.inventry.dto;

import lombok.Data;
import java.util.List;

@Data
public class WarehouseDto {
    private Long id;
    private String name;
    private String code;
    private String location;
    private String city;
    private String state;
    private String createdBy;
    private String updatedBy;
    private String managerName;

    // List of stock entries in this warehouse
    private List<StockResponse> stockEntries;
}
