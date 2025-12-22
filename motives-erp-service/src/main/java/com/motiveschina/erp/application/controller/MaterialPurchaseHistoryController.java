package com.motiveschina.erp.application.controller;

import com.motiveschina.erp.application.converter.MaterialPurchaseHistoryConverter;
import com.motiveschina.erp.application.model.dto.MaterialPurchaseHistoryDto;
import com.motiveschina.erp.domain.common.material.MaterialPurchaseHistory;
import com.motiveschina.erp.domain.common.material.MaterialPurchaseHistoryRepository;
import io.swagger.v3.oas.annotations.Operation;
import io.swagger.v3.oas.annotations.Parameter;
import io.swagger.v3.oas.annotations.tags.Tag;
import lombok.RequiredArgsConstructor;
import org.springframework.data.domain.Sort;
import org.springframework.web.bind.annotation.*;

import java.time.LocalDate;
import java.util.List;

@RestController
@Tag(name = "物料采购历史管理", description = "物料采购历史的管理接口")
@RequiredArgsConstructor
public class MaterialPurchaseHistoryController {

    private final MaterialPurchaseHistoryRepository materialPurchaseHistoryRepository;
    private final MaterialPurchaseHistoryConverter materialPurchaseHistoryConverter;

    @Operation(summary = "根据供应商物料ID查询采购历史")
    @GetMapping("materialPurchaseHistory.queryBySupplierMaterial")
    public List<MaterialPurchaseHistoryDto> queryBySupplierMaterial(@Parameter(description = "供应商物料ID") @RequestParam Long supplierMaterialId) {
        LocalDate now = LocalDate.now();
        LocalDate yearStart = now.minusYears(1);
        List<MaterialPurchaseHistory> result = materialPurchaseHistoryRepository.findBySupplierMaterialIdOrderByPurchaseDateDesc(supplierMaterialId);
        return result.stream()
            .filter(h -> h.getPurchaseDate() != null && !h.getPurchaseDate().isBefore(yearStart) && !h.getPurchaseDate().isAfter(now))
            .map(materialPurchaseHistoryConverter::toDto)
            .toList();
    }
}
