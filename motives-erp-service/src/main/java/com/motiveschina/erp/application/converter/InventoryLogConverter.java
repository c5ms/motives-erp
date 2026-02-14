package com.motiveschina.erp.application.converter;

import com.motiveschina.erp.application.model.dto.InventoryLogDto;
import com.motiveschina.erp.domain.inventory.InventoryLog;
import org.springframework.stereotype.Component;

import java.util.List;
import java.util.stream.Collectors;

@Component
public class InventoryLogConverter {

    public InventoryLogDto toDto(InventoryLog log) {
        if (log == null) {
            return null;
        }
        return InventoryLogDto.builder()
            .id(log.getId())
            .inventoryId(log.getInventory() != null ? log.getInventory().getId() : null)
            .way(log.getWay() != null ? log.getWay().name() : null)
            .operation(log.getOperation() != null ? log.getOperation().name() : null)
            .logTime(log.getLogTime())
            .changeQty(log.getChangeQty())
            .build();
    }

    public List<InventoryLogDto> toDtos(List<InventoryLog> logs) {
        if (logs == null || logs.isEmpty()) {
            return List.of();
        }
        return logs.stream().map(this::toDto).collect(Collectors.toList());
    }
}
