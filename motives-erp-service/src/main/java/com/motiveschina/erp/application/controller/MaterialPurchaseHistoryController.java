package com.motiveschina.erp.application.controller;

import com.motiveschina.erp.application.converter.MaterialPurchaseHistoryConverter;
import com.motiveschina.erp.application.model.dto.MaterialPurchaseHistoryDto;
import com.motiveschina.erp.application.model.query.MaterialPurchaseHistoryQuery;
import com.motiveschina.erp.domain.purchase.MaterialPurchaseHistory;
import com.motiveschina.erp.domain.purchase.MaterialPurchaseHistoryFilter;
import com.motiveschina.erp.domain.purchase.MaterialPurchaseHistoryRepository;
import com.motiveschina.erp.framework.core.PageResult;
import io.swagger.v3.oas.annotations.Operation;
import io.swagger.v3.oas.annotations.Parameter;
import io.swagger.v3.oas.annotations.tags.Tag;
import lombok.RequiredArgsConstructor;
import org.springdoc.core.annotations.ParameterObject;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;
import org.springframework.data.domain.Sort;
import org.springframework.data.web.PageableDefault;
import org.springframework.web.bind.annotation.*;

import java.time.LocalDate;
import java.util.List;

@RestController
@Tag(name = "物料采购历史管理", description = "物料采购历史的管理接口")
@RequiredArgsConstructor
public class MaterialPurchaseHistoryController {

    private final MaterialPurchaseHistoryRepository materialPurchaseHistoryRepository;
    private final MaterialPurchaseHistoryConverter materialPurchaseHistoryConverter;

    @Operation(summary = "分页查询采购历史")
    @GetMapping("materialPurchaseHistory.query")
    public PageResult<MaterialPurchaseHistoryDto> query(@ParameterObject MaterialPurchaseHistoryQuery query,
                                                       @ParameterObject @PageableDefault(sort = "purchaseDate", direction = Sort.Direction.DESC) Pageable pageable) {
        var filter = MaterialPurchaseHistoryFilter.builder()
            .supplierId(query.getSupplierId())
            .supplierMaterialId(query.getSupplierMaterialId())
            .salesOrderId(query.getSalesOrderId())
            .salesOrderItemId(query.getSalesOrderItemId())
            .materialPurchaseOrderId(query.getMaterialPurchaseOrderId())
            .startDate(query.getStartDate())
            .endDate(query.getEndDate())
            .build();
        Page<MaterialPurchaseHistory> result = materialPurchaseHistoryRepository.query(filter, pageable);
        return PageResult.of(result.getContent(), result.getTotalElements()).map(materialPurchaseHistoryConverter::toDto);
    }

    @Operation(summary = "根据供应商物料ID查询采购历史")
    @GetMapping("materialPurchaseHistory.queryBySupplierMaterial")
    public List<MaterialPurchaseHistoryDto> queryBySupplierMaterial(@Parameter(description = "供应商物料ID") @RequestParam Long supplierMaterialId) {
        LocalDate now = LocalDate.now();
        LocalDate yearStart = now.minusYears(1);
        var filter = MaterialPurchaseHistoryFilter.builder()
            .supplierMaterialId(supplierMaterialId)
            .startDate(yearStart)
            .endDate(now)
            .build();
        List<MaterialPurchaseHistory> result = materialPurchaseHistoryRepository.query(filter, Sort.by(Sort.Direction.DESC, "purchaseDate"));
        return result.stream().map(materialPurchaseHistoryConverter::toDto).toList();
    }
}
