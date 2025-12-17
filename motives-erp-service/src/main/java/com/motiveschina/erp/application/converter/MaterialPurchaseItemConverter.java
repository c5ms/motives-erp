package com.motiveschina.erp.application.converter;

import cn.hutool.extra.spring.SpringUtil;
import com.motiveschina.erp.application.model.dto.MaterialPurchaseItemDto;
import com.motiveschina.erp.application.model.vo.MaterialPlanVo;
import com.motiveschina.erp.application.model.vo.SalesOrderVo;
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

        // 根据materialPlanId查询MaterialPlan获取demandQty、acquiredQty、pendingQty
        BigDecimal demandQty = null;
        BigDecimal acquiredQty = null;
        BigDecimal pendingQty = null;
        if (item.getMaterialPlanId() != null) {
            Optional<MaterialPlanVo> materialPlanOpt = materialPlanConverter.toVo(item.getMaterialPlanId());
            if (materialPlanOpt.isPresent()) {
                MaterialPlanVo materialPlanVo = materialPlanOpt.get();
                demandQty = materialPlanVo.getDemandQty();
                acquiredQty = materialPlanVo.getAcquiredQty();
                pendingQty = materialPlanVo.getPendingQty();
            }
        }

        // 根据salesOrderId查询销售订单信息
        var salesOrderConverter = SpringUtil.getBean(SalesOrderConverter.class);
        String salesOrderNo = null;
        String salesOrderCustomerOrderNo = null;
        String salesOrderStyleNo = null;
        if (item.getSalesOrderId() != null) {
            Optional<SalesOrderVo> salesOrderOpt = salesOrderConverter.toVo(item.getSalesOrderId());
            if (salesOrderOpt.isPresent()) {
                SalesOrderVo salesOrderVo = salesOrderOpt.get();
                salesOrderNo = salesOrderVo.getNo() != null ? salesOrderVo.getNo().toString() : null;
                salesOrderCustomerOrderNo = salesOrderVo.getCustomerOrderNo();
                if (salesOrderVo.getCustomerOrderItemNo() != null && !salesOrderVo.getCustomerOrderItemNo().isEmpty()) {
                    salesOrderCustomerOrderNo = salesOrderCustomerOrderNo + "-" + salesOrderVo.getCustomerOrderItemNo();
                }
                salesOrderStyleNo = salesOrderVo.getStyleNo();
            }
        }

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
}

