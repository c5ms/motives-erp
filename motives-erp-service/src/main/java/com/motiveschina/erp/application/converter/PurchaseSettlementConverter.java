package com.motiveschina.erp.application.converter;

import cn.hutool.core.bean.BeanUtil;
import cn.hutool.core.collection.CollUtil;
import com.motiveschina.erp.application.actions.PurchaseSettlementAction;
import com.motiveschina.erp.application.model.dto.PurchaseOrderFeeDto;
import com.motiveschina.erp.application.model.dto.MaterialBatchDto;
import com.motiveschina.erp.application.model.dto.OtherFeeDto;
import com.motiveschina.erp.application.model.dto.PurchaseSettlementDto;
import com.motiveschina.erp.application.model.dto.PurchaseSettlementFeeDto;
import com.motiveschina.erp.application.model.dto.PurchaseSettlementPickReceiptItemDto;
import com.motiveschina.erp.application.model.dto.SettlementReceiptGroupDto;
import com.motiveschina.erp.application.model.vo.BulkOrderVo;
import com.motiveschina.erp.application.model.vo.CustomerVo;
import com.motiveschina.erp.application.model.vo.FactoryVo;
import com.motiveschina.erp.application.model.vo.PurchaseOrderVo;
import com.motiveschina.erp.application.model.vo.MaterialReceiptVo;
import com.motiveschina.erp.application.model.vo.MaterialVo;
import com.motiveschina.erp.application.model.vo.ProductionMaterialRequestVo;
import com.motiveschina.erp.application.model.vo.ProductionScheduleVo;
import com.motiveschina.erp.application.model.vo.StyleVo;
import com.motiveschina.erp.application.model.vo.SupplierVo;
import com.motiveschina.erp.domain.purchase.order.PurchaseOrder;
import com.motiveschina.erp.domain.purchase.order.PurchaseOrderFee;
import com.motiveschina.erp.domain.material.receive.MaterialBatch;
import com.motiveschina.erp.domain.material.receive.MaterialReceipt;
import com.motiveschina.erp.domain.material.receive.MaterialReceiptRepository;
import com.motiveschina.erp.domain.financial.otherfee.OtherFeeRepository;
import com.motiveschina.erp.application.converter.OtherFeeConverter;
import com.motiveschina.erp.domain.financial.settlement.PurchaseSettlement;
import com.motiveschina.erp.framework.utils.AmountUtil;
import com.motiveschina.erp.domain.financial.settlement.PurchaseSettlementFee;
import com.motiveschina.erp.framework.core.DomainRoot;
import com.motiveschina.erp.framework.core.action.ActionManager;
import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Component;

import java.math.BigDecimal;
import java.util.Collections;
import java.util.List;
import java.util.Optional;

@Component
@RequiredArgsConstructor
public class PurchaseSettlementConverter {

    private final MaterialReceiptRepository receiptRepository;
    private final OtherFeeRepository otherFeeRepository;
    private final OtherFeeConverter otherFeeConverter;
    private final ActionManager actionManager;

    public PurchaseSettlementDto toDto(PurchaseSettlement settlement) {
        if (settlement == null) return null;
        var dto = BeanUtil.copyProperties(settlement, PurchaseSettlementDto.class,
            PurchaseSettlement.Fields.supplier,
            PurchaseSettlement.Fields.purchaseOrder,
            PurchaseSettlement.Fields.settlementFees);

        dto.setSupplierId(Optional.ofNullable(settlement.getSupplier()).map(DomainRoot::getId).orElse(null));
        dto.setSupplier(Optional.ofNullable(settlement.getSupplier())
            .map(s -> BeanUtil.copyProperties(s, SupplierVo.class))
            .orElse(null));

        dto.setPurchaseOrderId(Optional.ofNullable(settlement.getPurchaseOrder()).map(DomainRoot::getId).orElse(null));
        dto.setPurchaseOrder(Optional.ofNullable(settlement.getPurchaseOrder()).map(this::toContractVo).orElse(null));

        var receipts = receiptRepository.findByPurchaseSettlement_Id(settlement.getId());
        dto.setReceipts(receipts.stream()
            .map(r -> BeanUtil.copyProperties(r, MaterialReceiptVo.class))
            .toList());

        dto.setReceiptGroups(buildReceiptGroups(receipts));

        dto.setSettlementFees(CollUtil.isNotEmpty(settlement.getSettlementFees())
            ? settlement.getSettlementFees().stream().map(this::toSettlementFeeDto).toList()
            : Collections.emptyList());

        // 填充已关联费用列表
        if (CollUtil.isNotEmpty(settlement.getOtherFeeIds())) {
            var fees = otherFeeRepository.findByPurchaseSettlementId(settlement.getId());
            dto.setOtherFees(fees.stream().map(otherFeeConverter::toDto).toList());
        } else {
            dto.setOtherFees(Collections.emptyList());
        }

        dto.setAction(actionManager.getPermission(settlement, PurchaseSettlementAction.class));

        return dto;
    }

    public PurchaseSettlementDto toDtoWithContractFees(PurchaseSettlement settlement, List<PurchaseOrderFee> contractFees) {
        var dto = toDto(settlement);
        if (CollUtil.isNotEmpty(contractFees)) {
            dto.setContractFees(contractFees.stream()
                .map(this::toContractFeeDto)
                .toList());
        } else {
            dto.setContractFees(Collections.emptyList());
        }
        return dto;
    }

    public PurchaseSettlementDto toDtoWithReceipts(PurchaseSettlement settlement, List<MaterialReceipt> receipts, List<PurchaseOrderFee> contractFees) {
        if (settlement == null) return null;
        var dto = BeanUtil.copyProperties(settlement, PurchaseSettlementDto.class,
            PurchaseSettlement.Fields.supplier,
            PurchaseSettlement.Fields.purchaseOrder,
            PurchaseSettlement.Fields.settlementFees);

        dto.setSupplierId(Optional.ofNullable(settlement.getSupplier()).map(DomainRoot::getId).orElse(null));
        dto.setSupplier(Optional.ofNullable(settlement.getSupplier())
            .map(s -> BeanUtil.copyProperties(s, SupplierVo.class))
            .orElse(null));

        dto.setPurchaseOrderId(Optional.ofNullable(settlement.getPurchaseOrder()).map(DomainRoot::getId).orElse(null));
        dto.setPurchaseOrder(Optional.ofNullable(settlement.getPurchaseOrder()).map(this::toContractVo).orElse(null));

        dto.setReceipts(receipts.stream()
            .map(r -> BeanUtil.copyProperties(r, MaterialReceiptVo.class))
            .toList());

        dto.setReceiptGroups(buildReceiptGroups(receipts));

        dto.setSettlementFees(CollUtil.isNotEmpty(settlement.getSettlementFees())
            ? settlement.getSettlementFees().stream().map(this::toSettlementFeeDto).toList()
            : Collections.emptyList());

        if (CollUtil.isNotEmpty(contractFees)) {
            dto.setContractFees(contractFees.stream()
                .map(this::toContractFeeDto)
                .toList());
        } else {
            dto.setContractFees(Collections.emptyList());
        }

        // 填充已关联费用列表
        if (CollUtil.isNotEmpty(settlement.getOtherFeeIds())) {
            var otherFees = otherFeeRepository.findByPurchaseSettlementId(settlement.getId());
            dto.setOtherFees(otherFees.stream().map(otherFeeConverter::toDto).toList());
        } else {
            dto.setOtherFees(Collections.emptyList());
        }

        dto.setAction(actionManager.getPermission(settlement, PurchaseSettlementAction.class));

        return dto;
    }

    private PurchaseOrderVo toContractVo(PurchaseOrder contract) {
        var vo = BeanUtil.copyProperties(contract, PurchaseOrderVo.class);
        if (contract.getAmount() != null) {
            BeanUtil.copyProperties(contract.getAmount(), vo);
        }
        return vo;
    }

    private List<SettlementReceiptGroupDto> buildReceiptGroups(List<MaterialReceipt> receipts) {
        if (CollUtil.isEmpty(receipts)) {
            return Collections.emptyList();
        }
        return receipts.stream().map(receipt -> {
            var group = new SettlementReceiptGroupDto();
            group.setReceipt(BeanUtil.copyProperties(receipt, MaterialReceiptVo.class));
            if (CollUtil.isNotEmpty(receipt.getItems())) {
                var itemDtos = receipt.getItems().stream()
                    .map(this::toBatchDto)
                    .toList();
                group.setItems(itemDtos);
                group.setTotalSettledAmount(itemDtos.stream()
                    .map(MaterialBatchDto::getSettledAmount)
                    .filter(java.util.Objects::nonNull)
                    .map(AmountUtil::roundMoney)
                    .reduce(BigDecimal.ZERO, BigDecimal::add));
            } else {
                group.setItems(Collections.emptyList());
                group.setTotalSettledAmount(BigDecimal.ZERO);
            }
            return group;
        }).toList();
    }

    public PurchaseSettlementPickReceiptItemDto toPickBatchRow(MaterialBatch item) {
        var dto = new PurchaseSettlementPickReceiptItemDto();
        dto.setMaterialBatchId(item.getId());
        if (item.getPurchaseSettlement() != null) {
            dto.setSettlementId(item.getPurchaseSettlement().getId());
            dto.setSettlementNo(item.getPurchaseSettlement().getNo() != null ? item.getPurchaseSettlement().getNo().toString() : null);
        }
        if (item.getMaterialReceipt() != null) {
            dto.setMaterialReceiptId(item.getMaterialReceipt().getId());
            dto.setMaterialReceiptNo(item.getMaterialReceipt().getNo() != null ? item.getMaterialReceipt().getNo().toString() : null);
            if (item.getMaterialReceipt().getPurchaseOrder() != null && item.getMaterialReceipt().getPurchaseOrder().getNo() != null) {
                dto.setContractNo(item.getMaterialReceipt().getPurchaseOrder().getNo().toString());
            }
        }
        dto.setMaterialBatch(toBatchDto(item));
        return dto;
    }

    private PurchaseSettlementFeeDto toSettlementFeeDto(PurchaseSettlementFee fee) {
        if (fee == null) return null;
        var dto = BeanUtil.copyProperties(fee, PurchaseSettlementFeeDto.class);
        if (fee.getPurchaseSettlement() != null) {
            dto.setPurchaseSettlementId(fee.getPurchaseSettlement().getId());
        }
        if (fee.getMaterialReceipt() != null) {
            dto.setMaterialReceiptId(fee.getMaterialReceipt().getId());
        }
        if (fee.getMaterialBatch() != null) {
            dto.setItemId(fee.getMaterialBatch().getId());
        }
        return dto;
    }

    private PurchaseOrderFeeDto toContractFeeDto(PurchaseOrderFee fee) {
        if (fee == null) return null;
        var dto = BeanUtil.copyProperties(fee, PurchaseOrderFeeDto.class);
        if (fee.getPurchaseOrder() != null) {
            dto.setOrderId(fee.getPurchaseOrder().getId());
        }
        return dto;
    }

    private MaterialBatchDto toBatchDto(MaterialBatch item) {
        if (item == null) return null;
        var dto = BeanUtil.copyProperties(item, MaterialBatchDto.class,
            MaterialBatch.Fields.purchaseSettlement);
        if (item.getPurchaseOrderEntry() != null) {
            dto.setPurchaseOrderEntryId(item.getPurchaseOrderEntry().getId());
        }
        if (item.getMaterial() != null) {
            dto.setMaterialId(item.getMaterial().getId());
            dto.setMaterial(BeanUtil.copyProperties(item.getMaterial(), MaterialVo.class));
        }
        if (item.getSupplier() != null) {
            dto.setSupplierId(item.getSupplier().getId());
            dto.setSupplier(BeanUtil.copyProperties(item.getSupplier(), SupplierVo.class));
        }
        if (item.getMaterialReceipt() != null) {
            dto.setMaterialReceiptId(item.getMaterialReceipt().getId());
            dto.setMaterialReceiptNo(item.getMaterialReceipt().getNo() != null ? item.getMaterialReceipt().getNo().toString() : null);
            dto.setMaterialReceiptBatchDate(item.getMaterialReceipt().getBatchDate());
        }
        if (item.getProductionMaterialRequest() != null) {
            dto.setProductionMaterialRequestId(item.getProductionMaterialRequest().getId());
            dto.setProductionMaterialRequest(BeanUtil.copyProperties(item.getProductionMaterialRequest(), ProductionMaterialRequestVo.class));
        }
        if (item.getProductionSchedule() != null) {
            dto.setProductionScheduleId(item.getProductionSchedule().getId());
            dto.setProductionSchedule(BeanUtil.copyProperties(item.getProductionSchedule(), ProductionScheduleVo.class));
        }
        if (item.getReceiveFactory() != null) {
            dto.setReceiveFactoryId(item.getReceiveFactory().getId());
            dto.setReceiveFactory(BeanUtil.copyProperties(item.getReceiveFactory(), FactoryVo.class));
        }
        if (item.getCustomer() != null) {
            dto.setCustomerId(item.getCustomer().getId());
            dto.setCustomer(BeanUtil.copyProperties(item.getCustomer(), CustomerVo.class));
        }
        if (item.getStyle() != null) {
            dto.setStyleId(item.getStyle().getId());
            dto.setStyle(BeanUtil.copyProperties(item.getStyle(), StyleVo.class));
        }
        if (item.getBulkOrder() != null) {
            dto.setBulkOrderId(item.getBulkOrder().getId());
            dto.setBulkOrder(BeanUtil.copyProperties(item.getBulkOrder(), BulkOrderVo.class));
        }

        dto.setFees(Collections.emptyList());

        return dto;
    }
}
