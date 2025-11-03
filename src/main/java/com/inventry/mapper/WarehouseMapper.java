package com.inventry.mapper;

import com.inventry.dto.CreateWarehouseRequestDto;
import com.inventry.dto.UpdateWarehouseRequestDto;
import com.inventry.dto.WarehouseDto;
import com.inventry.model.Warehouse;

public final class WarehouseMapper {

    private WarehouseMapper() {} // prevent instantiation

    public static WarehouseDto toDto(Warehouse warehouse) {
        WarehouseDto dto = new WarehouseDto();
        dto.setId(warehouse.getId());
        dto.setName(warehouse.getName());
        dto.setCode(warehouse.getCode());
        dto.setLocation(warehouse.getLocation());
        dto.setCity(warehouse.getCity());
        dto.setState(warehouse.getState());
        dto.setCreatedBy(warehouse.getCreatedBy());
        dto.setUpdatedBy(warehouse.getUpdatedBy());
        if (warehouse.getManager() != null) {
            dto.setManagerName(warehouse.getManager().getName());
        } else {
            dto.setManagerName("Not Assigned");
        }
        return dto;
    }

    // ✅ Add this method for creation
    public static Warehouse fromCreateDto(CreateWarehouseRequestDto dto) {
        Warehouse warehouse = new Warehouse();
        warehouse.setName(dto.getName());
        //warehouse.setCode(dto.getCode()); // commented as code is auto generating
        warehouse.setLocation(dto.getLocation());
        warehouse.setCity(dto.getCity());
        warehouse.setState(dto.getState());
        return warehouse;
    }

    public static void updateEntity(Warehouse warehouse, UpdateWarehouseRequestDto dto) {
        warehouse.setName(dto.getName());
        //warehouse.setCode(dto.getCode()); // commented as code is auto generating
        warehouse.setLocation(dto.getLocation());
        warehouse.setCity(dto.getCity());
        warehouse.setState(dto.getState());
    }
}
