package com.motiveschina.erp.application.converter;

import com.motiveschina.erp.application.model.dto.InventoryLogDto;
import com.motiveschina.erp.domain.inventory.InventoryLog;
import lombok.RequiredArgsConstructor;
import org.modelmapper.ModelMapper;
import org.springframework.stereotype.Component;

import java.util.List;

@Component
@RequiredArgsConstructor
public class InventoryLogConverter {

    private final ModelMapper modelMapper;

    public InventoryLogDto toDto(InventoryLog log) {
        if (log == null) {
            return null;
        }
        return modelMapper.map(log, InventoryLogDto.class);
    }

    public List<InventoryLogDto> toDtos(List<InventoryLog> logs) {
        if (logs == null || logs.isEmpty()) {
            return List.of();
        }
        return logs.stream().map(this::toDto).toList();
    }
}
