package com.motiveschina.erp.application.converter;

import cn.hutool.core.bean.BeanUtil;
import cn.hutool.core.collection.CollUtil;
import com.motiveschina.erp.application.actions.MaterialPurchaseSettlementAction;
import com.motiveschina.erp.application.model.dto.MaterialPurchaseContractFeeDto;
import com.motiveschina.erp.application.model.dto.MaterialPurchaseReceiptItemDto;
import com.motiveschina.erp.application.model.dto.MaterialPurchaseSettlementDto;
import com.motiveschina.erp.application.model.dto.MaterialPurchaseSettlementFeeDto;
import com.motiveschina.erp.application.model.dto.MaterialPurchaseSettlementPickReceiptItemDto;
import com.motiveschina.erp.application.model.dto.SettlementReceiptGroupDto;
import com.motiveschina.erp.application.model.vo.BulkOrderVo;
import com.motiveschina.erp.application.model.vo.CustomerVo;
import com.motiveschina.erp.application.model.vo.FactoryVo;
import com.motiveschina.erp.application.model.vo.MaterialPurchaseContractVo;
import com.motiveschina.erp.application.model.vo.MaterialPurchaseReceiptVo;
import com.motiveschina.erp.application.model.vo.MaterialVo;
import com.motiveschina.erp.application.model.vo.ProductionMaterialRequestVo;
import com.motiveschina.erp.application.model.vo.ProductionScheduleVo;
import com.motiveschina.erp.application.model.vo.StyleVo;
import com.motiveschina.erp.application.model.vo.SupplierVo;
import com.motiveschina.erp.domain.material.purchase.MaterialPurchaseContract;
import com.motiveschina.erp.domain.material.purchase.MaterialPurchaseContractFee;
import com.motiveschina.erp.domain.material.receive.MaterialPurchaseReceipt;
import com.motiveschina.erp.domain.material.receive.MaterialPurchaseReceiptItem;
import com.motiveschina.erp.domain.material.receive.MaterialPurchaseReceiptRepository;
import com.motiveschina.erp.domain.financial.settlement.MaterialPurchaseSettlement;
import com.motiveschina.erp.domain.financial.settlement.MaterialPurchaseSettlementFee;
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
public class MaterialPurchaseSettlementConverter {

    private final MaterialPurchaseReceiptRepository receiptRepository;
    private final ActionManager actionManager;

    public MaterialPurchaseSettlementDto toDto(MaterialPurchaseSettlement settlement) {
        if (settlement == null) return null;
        var dto = BeanUtil.copyProperties(settlement, MaterialPurchaseSettlementDto.class,
            MaterialPurchaseSettlement.Fields.supplier,
            MaterialPurchaseSettlement.Fields.contract,
            MaterialPurchaseSettlement.Fields.settlementFees);

        dto.setSupplierId(Optional.ofNullable(settlement.getSupplier()).map(DomainRoot::getId).orElse(null));
        dto.setSupplier(Optional.ofNullable(settlement.getSupplier())
            .map(s -> BeanUtil.copyProperties(s, SupplierVo.class))
            .orElse(null));

        dto.setContractId(Optional.ofNullable(settlement.getContract()).map(DomainRoot::getId).orElse(null));
        dto.setContract(Optional.ofNullable(settlement.getContract()).map(this::toContractVo).orElse(null));

        var receipts = receiptRepository.findBySettlementId(settlement.getId());
        dto.setReceipts(receipts.stream()
            .map(r -> BeanUtil.copyProperties(r, MaterialPurchaseReceiptVo.class))
            .toList());

        dto.setReceiptGroups(buildReceiptGroups(receipts));

        dto.setSettlementFees(CollUtil.isNotEmpty(settlement.getSettlementFees())
            ? settlement.getSettlementFees().stream().map(this::toSettlementFeeDto).toList()
            : Collections.emptyList());

        dto.setAction(actionManager.getPermission(settlement, MaterialPurchaseSettlementAction.class));

        return dto;
    }

    public MaterialPurchaseSettlementDto toDtoWithContractFees(MaterialPurchaseSettlement settlement, List<MaterialPurchaseContractFee> contractFees) {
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

    public MaterialPurchaseSettlementDto toDtoWithReceipts(MaterialPurchaseSettlement settlement, List<MaterialPurchaseReceipt> receipts, List<MaterialPurchaseContractFee> contractFees) {
        if (settlement == null) return null;
        var dto = BeanUtil.copyProperties(settlement, MaterialPurchaseSettlementDto.class,
            MaterialPurchaseSettlement.Fields.supplier,
            MaterialPurchaseSettlement.Fields.contract,
            MaterialPurchaseSettlement.Fields.settlementFees);

        dto.setSupplierId(Optional.ofNullable(settlement.getSupplier()).map(DomainRoot::getId).orElse(null));
        dto.setSupplier(Optional.ofNullable(settlement.getSupplier())
            .map(s -> BeanUtil.copyProperties(s, SupplierVo.class))
            .orElse(null));

        dto.setContractId(Optional.ofNullable(settlement.getContract()).map(DomainRoot::getId).orElse(null));
        dto.setContract(Optional.ofNullable(settlement.getContract()).map(this::toContractVo).orElse(null));

        dto.setReceipts(receipts.stream()
            .map(r -> BeanUtil.copyProperties(r, MaterialPurchaseReceiptVo.class))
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

        dto.setAction(actionManager.getPermission(settlement, MaterialPurchaseSettlementAction.class));

        return dto;
    }

    private MaterialPurchaseContractVo toContractVo(MaterialPurchaseContract contract) {
        var vo = BeanUtil.copyProperties(contract, MaterialPurchaseContractVo.class);
        if (contract.getAmount() != null) {
            BeanUtil.copyProperties(contract.getAmount(), vo);
        }
        return vo;
    }

    private List<SettlementReceiptGroupDto> buildReceiptGroups(List<MaterialPurchaseReceipt> receipts) {
        if (CollUtil.isEmpty(receipts)) {
            return Collections.emptyList();
        }
        return receipts.stream().map(receipt -> {
            var group = new SettlementReceiptGroupDto();
            group.setReceipt(BeanUtil.copyProperties(receipt, MaterialPurchaseReceiptVo.class));
            if (CollUtil.isNotEmpty(receipt.getItems())) {
                var itemDtos = receipt.getItems().stream()
                    .map(this::toReceiptItemDto)
                    .toList();
                group.setItems(itemDtos);
                group.setTotalSettledAmount(itemDtos.stream()
                    .map(MaterialPurchaseReceiptItemDto::getSettledAmount)
                    .filter(java.util.Objects::nonNull)
                    .reduce(BigDecimal.ZERO, BigDecimal::add));
            } else {
                group.setItems(Collections.emptyList());
                group.setTotalSettledAmount(BigDecimal.ZERO);
            }
            return group;
        }).toList();
    }

    public MaterialPurchaseSettlementPickReceiptItemDto toPickReceiptItemRow(MaterialPurchaseReceiptItem item) {
        var dto = new MaterialPurchaseSettlementPickReceiptItemDto();
        dto.setReceiptItemId(item.getId());
        if (item.getSettlement() != null) {
            dto.setSettlementId(item.getSettlement().getId());
            dto.setSettlementNo(item.getSettlement().getNo() != null ? item.getSettlement().getNo().toString() : null);
        }
        if (item.getReceipt() != null) {
            dto.setReceiptId(item.getReceipt().getId());
            dto.setReceiptNo(item.getReceipt().getNo() != null ? item.getReceipt().getNo().toString() : null);
            if (item.getReceipt().getContract() != null && item.getReceipt().getContract().getNo() != null) {
                dto.setContractNo(item.getReceipt().getContract().getNo().toString());
            }
        }
        dto.setItem(toReceiptItemDto(item));
        return dto;
    }

    private MaterialPurchaseSettlementFeeDto toSettlementFeeDto(MaterialPurchaseSettlementFee fee) {
        if (fee == null) return null;
        var dto = BeanUtil.copyProperties(fee, MaterialPurchaseSettlementFeeDto.class);
        if (fee.getSettlement() != null) {
            dto.setSettlementId(fee.getSettlement().getId());
        }
        if (fee.getReceipt() != null) {
            dto.setReceiptId(fee.getReceipt().getId());
        }
        if (fee.getItem() != null) {
            dto.setItemId(fee.getItem().getId());
        }
        return dto;
    }

    private MaterialPurchaseContractFeeDto toContractFeeDto(MaterialPurchaseContractFee fee) {
        if (fee == null) return null;
        var dto = BeanUtil.copyProperties(fee, MaterialPurchaseContractFeeDto.class);
        if (fee.getContract() != null) {
            dto.setContractId(fee.getContract().getId());
        }
        return dto;
    }

    private MaterialPurchaseReceiptItemDto toReceiptItemDto(MaterialPurchaseReceiptItem item) {
        if (item == null) return null;
        var dto = BeanUtil.copyProperties(item, MaterialPurchaseReceiptItemDto.class);
        if (item.getContractEntry() != null) {
            dto.setContractEntryId(item.getContractEntry().getId());
        }
        if (item.getMaterial() != null) {
            dto.setMaterialId(item.getMaterial().getId());
            dto.setMaterial(BeanUtil.copyProperties(item.getMaterial(), MaterialVo.class));
        }
        if (item.getSupplier() != null) {
            dto.setSupplierId(item.getSupplier().getId());
            dto.setSupplier(BeanUtil.copyProperties(item.getSupplier(), SupplierVo.class));
        }
        if (item.getReceipt() != null) {
            dto.setReceiptId(item.getReceipt().getId());
            dto.setReceiptNo(item.getReceipt().getNo() != null ? item.getReceipt().getNo().toString() : null);
            dto.setReceiptBatchDate(item.getReceipt().getBatchDate());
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
