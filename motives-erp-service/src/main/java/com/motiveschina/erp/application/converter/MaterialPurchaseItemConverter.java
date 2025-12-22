package com.motiveschina.erp.application.converter;

import cn.hutool.extra.spring.SpringUtil;
import com.motiveschina.erp.application.model.dto.MaterialPurchaseItemDto;
import com.motiveschina.erp.application.model.vo.MaterialPurchaseItemVo;
import com.motiveschina.erp.domain.purchase.MaterialPurchaseItem;
import com.motiveschina.erp.domain.purchase.MaterialPurchaseItemRepository;
import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Component;
import org.springframework.transaction.annotation.Transactional;

import java.math.BigDecimal;
import java.util.Optional;
import java.util.stream.Collectors;

@Component
@RequiredArgsConstructor
@Transactional(readOnly = true)
public class MaterialPurchaseItemConverter {

    private final MaterialPurchaseItemRepository materialPurchaseItemRepository;

    public Optional<MaterialPurchaseItemDto> toDto(Long id) {
        if (id == null) {
            return Optional.empty();
        }
        return materialPurchaseItemRepository.findById(id).map(this::toDto);
    }

    public MaterialPurchaseItemDto toDto(MaterialPurchaseItem item) {
        if (item == null) {
            return null;
        }

        var materialPurchaseDetailConverter = SpringUtil.getBean(MaterialPurchaseDetailConverter.class);
        var materialPlanConverter = SpringUtil.getBean(MaterialPlanConverter.class);
        var salesOrderConverter = SpringUtil.getBean(SalesOrderConverter.class);

        // 根据 materialPlanId 查询需求数量信息
        var materialPlanVo = Optional.ofNullable(item.getMaterialPlanId())
            .flatMap(materialPlanConverter::toVo)
            .orElse(null);

        BigDecimal demandQty = materialPlanVo != null ? materialPlanVo.getDemandQty() : null;
        BigDecimal acquiredQty = materialPlanVo != null ? materialPlanVo.getAcquiredQty() : null;
        BigDecimal pendingQty = materialPlanVo != null ? materialPlanVo.getPendingQty() : null;

        // 根据 salesOrderId 查询销售订单信息
        var salesOrderVo = Optional.ofNullable(item.getSalesOrderId())
            .flatMap(salesOrderConverter::toVo)
            .orElse(null);

        String salesOrderNo = salesOrderVo != null && salesOrderVo.getNo() != null ? salesOrderVo.getNo().toString() : null;
        String salesOrderCustomerOrderNo = salesOrderVo != null ? salesOrderVo.getCustomerOrderNo() : null;
        if (salesOrderVo != null && salesOrderVo.getCustomerOrderItemNo() != null && !salesOrderVo.getCustomerOrderItemNo().isEmpty()) {
            salesOrderCustomerOrderNo = (salesOrderCustomerOrderNo != null ? salesOrderCustomerOrderNo : "") + "-" + salesOrderVo.getCustomerOrderItemNo();
        }
        String salesOrderStyleNo = salesOrderVo != null ? salesOrderVo.getStyleNo() : null;

        return MaterialPurchaseItemDto.builder()
            .id(item.getId())
            .version(item.getVersion())
            .materialPlanId(item.getMaterialPlanId())
            .salesOrderId(item.getSalesOrderId())
            .materialCategory(item.getMaterialCategory())
            .demandQty(demandQty)
            .acquiredQty(acquiredQty)
            .pendingQty(pendingQty)
            .quantity(item.getQuantity())
            .materialPurchaseOrderId(item.getMaterialPurchaseOrder() != null ? item.getMaterialPurchaseOrder().getId() : null)
            .totalAmountWithTax(item.getMaterialPurchaseItemFee() != null ? item.getMaterialPurchaseItemFee().getTotalAmountWithTax() : null)
            .totalAmount(item.getMaterialPurchaseItemFee() != null ? item.getMaterialPurchaseItemFee().getTotalAmount() : null)
            .taxAmount(item.getMaterialPurchaseItemFee() != null ? item.getMaterialPurchaseItemFee().getTaxAmount() : null)
            .salesOrderNo(salesOrderNo)
            .salesOrderCustomerOrderNo(salesOrderCustomerOrderNo)
            .salesOrderStyleNo(salesOrderStyleNo)
            .details(item.getDetails() != null ? item.getDetails().stream().map(materialPurchaseDetailConverter::toDto).collect(Collectors.toList()) : null)
            .build();
    }

    public Optional<MaterialPurchaseItemVo> toVo(Long id) {
        if (id == null) {
            return Optional.empty();
        }
        return materialPurchaseItemRepository.findById(id).map(this::toVo);
    }

    public MaterialPurchaseItemVo toVo(MaterialPurchaseItem item) {
        if (item == null) {
            return null;
        }
        return MaterialPurchaseItemVo.builder()
            .id(item.getId())
            .build();
    }
}

