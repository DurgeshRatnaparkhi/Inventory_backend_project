package com.inventry.mapper;

import com.fasterxml.jackson.core.type.TypeReference;
import com.fasterxml.jackson.databind.ObjectMapper;
import com.inventry.dto.WarehouseHistoryDto;
import com.inventry.model.WarehouseHistory;

public class WarehouseHistoryMapper {

    private static final ObjectMapper objectMapper = new ObjectMapper();

    public static WarehouseHistoryDto toDto(WarehouseHistory entity) {
        WarehouseHistoryDto dto = new WarehouseHistoryDto();
        dto.setId(entity.getId());
        dto.setWarehouseId(entity.getWarehouseId());
        dto.setAction(entity.getAction());
        dto.setChangedBy(entity.getChangedBy());
        dto.setChangedAt(entity.getChangedAt());

        try {
            if (entity.getOldData() != null) {
                dto.setOldData(objectMapper.readValue(
                        entity.getOldData(), new TypeReference<>() {}));
            }
            if (entity.getNewData() != null) {
                dto.setNewData(objectMapper.readValue(
                        entity.getNewData(), new TypeReference<>() {}));
            }
        } catch (Exception e) {
            e.printStackTrace();
        }

        return dto;
    }
}
