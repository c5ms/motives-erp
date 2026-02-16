package com.motiveschina.erp.application.converter;

import com.motiveschina.erp.application.model.dto.BulkBudgetDto;
import com.motiveschina.erp.application.model.dto.BulkBudgetItemDto;
import com.motiveschina.erp.application.model.dto.BulkBudgetMaterialDto;
import com.motiveschina.erp.application.model.dto.BulkOrderDto;
import com.motiveschina.erp.application.model.vo.BulkBomVo;
import com.motiveschina.erp.application.model.vo.BulkBudgetVo;
import com.motiveschina.erp.application.model.vo.BulkQuotationItemVo;
import com.motiveschina.erp.application.model.vo.CustomerVo;
import com.motiveschina.erp.application.model.vo.MaterialVo;
import com.motiveschina.erp.domain.bulk.bom.BulkBomRepository;
import com.motiveschina.erp.domain.bulk.budget.BulkBudget;
import com.motiveschina.erp.domain.bulk.budget.BulkBudgetItem;
import com.motiveschina.erp.domain.bulk.budget.BulkBudgetItemRepository;
import com.motiveschina.erp.domain.bulk.budget.BulkBudgetMaterial;
import com.motiveschina.erp.domain.bulk.budget.BulkBudgetRepository;
import com.motiveschina.erp.domain.bulk.order.BulkOrder;
import com.motiveschina.erp.domain.bulk.quotation.BulkQuotationItemRepository;
import com.motiveschina.erp.domain.sys.material.MaterialRepository;
import com.motiveschina.erp.domain.sys.partner.CustomerRepository;
import lombok.RequiredArgsConstructor;
import org.modelmapper.ModelMapper;
import org.springframework.stereotype.Component;
import org.springframework.transaction.annotation.Transactional;

import java.util.Optional;

@Component
@RequiredArgsConstructor
@Transactional(readOnly = true)
public class BulkBudgetConverter {

    private final BulkBudgetRepository bulkBudgetRepository;
    private final BulkBudgetItemRepository bulkBudgetItemRepository;
    private final CustomerRepository customerRepository;
    private final MaterialRepository materialRepository;
    private final BulkBomRepository bulkBomRepository;
    private final BulkQuotationItemRepository bulkQuotationItemRepository;
    private final ModelMapper modelMapper;

    public Optional<BulkBudgetVo> toVo(Long id) {
        if (id == null) return Optional.empty();
        return bulkBudgetRepository.findById(id).map(this::toVo);
    }

    public BulkBudgetVo toVo(BulkBudget budget) {
        if (budget == null) return null;
        return BulkBudgetVo.builder()
            .id(budget.getId())
            .no(budget.getNo())
            .styleNo(budget.getStyleNo())
            .status(budget.getStatus())
            .remark(budget.getRemark())
            .build();
    }

    public BulkBudgetDto toDto(BulkBudget budget) {
        return toDto(budget, true);
    }

    public BulkBudgetDto toSimpleDto(BulkBudget budget) {
        return toDto(budget, false);
    }

    public BulkBudgetDto toDto(BulkBudget budget, boolean withDetail) {
        if (budget == null) return null;
        var customerId = budget.getCustomer() != null ? budget.getCustomer().getId() : null;
        var dto = new BulkBudgetDto()
            .setId(budget.getId())
            .setVersion(budget.getVersion())
            .setNo(budget.getNo())
            .setCustomerId(customerId)
            .setCustomer(Optional.ofNullable(customerId).flatMap(customerRepository::findById).map(c -> modelMapper.map(c, CustomerVo.class)).orElse(null))
            .setStyleNo(budget.getStyleNo())
            .setStatus(budget.getStatus())
            .setRemark(budget.getRemark())
            .setFabricFee(budget.getFabricFee())
            .setAccessoryFee(budget.getAccessoryFee())
            .setExchangeRate(budget.getExchangeRate())
            .setTaxRate(budget.getTaxRate())
            .setCreateAt(budget.getCreateAt())
            .setUpdateAt(budget.getUpdateAt());
        if (withDetail) {
            dto.setMaterials(budget.getMaterials() != null ? budget.getMaterials().stream().map(this::toBulkBudgetMaterialDto).toList() : null);
            dto.setItems(bulkBudgetItemRepository.findByBudgetId(budget.getId()).stream().map(this::toBulkBudgetItemDto).toList());
        }
        return dto;
    }

    private BulkBudgetMaterialDto toBulkBudgetMaterialDto(BulkBudgetMaterial material) {
        if (material == null) return null;
        var materialId = material.getMaterial() != null ? material.getMaterial().getId() : null;
        return modelMapper.map(material, BulkBudgetMaterialDto.class)
            .setMaterialId(materialId)
            .setMaterial(Optional.ofNullable(materialId).flatMap(materialRepository::findById).map(m -> modelMapper.map(m, MaterialVo.class)).orElse(null));
    }

    private BulkBudgetItemDto toBulkBudgetItemDto(BulkBudgetItem item) {
        if (item == null) return null;
        var budget = item.getBudget();
        var bulkOrder = item.getBulkOrder();
        return modelMapper.map(item, BulkBudgetItemDto.class)
            .setBudgetId(budget != null ? budget.getId() : null)
            .setBulkOrderId(bulkOrder != null ? bulkOrder.getId() : null)
            .setBulkOrder(toBulkOrderDto(bulkOrder));
    }

    private BulkOrderDto toBulkOrderDto(BulkOrder bulkOrder) {
        if (bulkOrder == null) return null;
        return modelMapper.map(bulkOrder, BulkOrderDto.class)
            .setQuotationItem(Optional.ofNullable(bulkOrder.getQuotationItemId()).flatMap(bulkQuotationItemRepository::findById).map(e -> modelMapper.map(e, BulkQuotationItemVo.class)).orElse(null))
            .setBom(Optional.ofNullable(bulkOrder.getBomId()).flatMap(bulkBomRepository::findById).map(e -> modelMapper.map(e, BulkBomVo.class)).orElse(null))
            .setBudget(Optional.ofNullable(bulkOrder.getBudgetId()).flatMap(bulkBudgetRepository::findById).map(e -> modelMapper.map(e, BulkBudgetVo.class)).orElse(null));
    }
}

