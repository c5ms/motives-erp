package com.motiveschina.erp.application.converter;

import com.motiveschina.erp.application.model.dto.MaterialPurchaseDto;
import com.motiveschina.erp.application.model.vo.BulkOrderVo;
import com.motiveschina.erp.application.model.vo.CustomerVo;
import com.motiveschina.erp.application.model.vo.FactoryVo;
import com.motiveschina.erp.application.model.vo.MaterialPurchaseContractVo;
import com.motiveschina.erp.application.model.vo.MaterialPurchaseOrderVo;
import com.motiveschina.erp.application.model.vo.MaterialPurchaseVo;
import com.motiveschina.erp.application.model.vo.MaterialVo;
import com.motiveschina.erp.application.model.vo.SupplierVo;
import com.motiveschina.erp.domain.bulk.order.BulkOrderRepository;
import com.motiveschina.erp.domain.material.contract.MaterialPurchaseContractRepository;
import com.motiveschina.erp.domain.material.order.MaterialPurchaseOrderRepository;
import com.motiveschina.erp.domain.material.purchase.MaterialPurchase;
import com.motiveschina.erp.domain.material.purchase.MaterialPurchaseRepository;
import com.motiveschina.erp.domain.material.receive.MaterialPurchaseReturnRepository;
import com.motiveschina.erp.domain.material.receive.MaterialPurchaseReturnStatus;
import com.motiveschina.erp.domain.sys.material.MaterialRepository;
import com.motiveschina.erp.domain.sys.partner.CustomerRepository;
import com.motiveschina.erp.domain.sys.partner.FactoryRepository;
import com.motiveschina.erp.domain.sys.partner.SupplierRepository;
import lombok.RequiredArgsConstructor;
import org.modelmapper.ModelMapper;
import org.springframework.stereotype.Component;
import org.springframework.transaction.annotation.Transactional;

import java.util.Optional;

@Component
@RequiredArgsConstructor
@Transactional(readOnly = true)
public class MaterialPurchaseConverter {

    private final ModelMapper modelMapper;

    private final BulkOrderRepository bulkOrderRepository;
    private final MaterialPurchaseRepository materialPurchaseRepository;
    private final MaterialPurchaseContractRepository materialPurchaseContractRepository;
    private final MaterialPurchaseOrderRepository materialPurchaseOrderRepository;

    public Optional<MaterialPurchaseDto> toDto(Long id) {
        if (id == null) {
            return Optional.empty();
        }
        return materialPurchaseRepository.findById(id).map(this::toDto);
    }

    public MaterialPurchaseDto toDto(MaterialPurchase schedule) {
        if (schedule == null) {
            return null;
        }

        // 使用 ModelMapper 映射基础字段
        return modelMapper.map(schedule, MaterialPurchaseDto.class)

            .setBulkOrder(Optional.ofNullable(schedule.getBulkOrderId())
                .flatMap(bulkOrderRepository::findById)
                .map((element) -> modelMapper.map(element, BulkOrderVo.class))
                .orElse(null))

            .setPurchaseOrder(Optional.ofNullable(schedule.getPurchaseOrderId())
                .flatMap(materialPurchaseOrderRepository::findById)
                .map((element) -> modelMapper.map(element, MaterialPurchaseOrderVo.class))
                .orElse(null))

            .setContract(Optional.ofNullable(schedule.getContractId())
                .flatMap(materialPurchaseContractRepository::findById)
                .map((element) -> modelMapper.map(element, MaterialPurchaseContractVo.class))
                .orElse(null))
            .setContract(
                Optional.ofNullable(schedule.getContractId())
                    .flatMap(materialPurchaseContractRepository::findById)
                    .map((element) -> modelMapper.map(element, MaterialPurchaseContractVo.class))
                    .orElse(null)
            )
            ;

    }

    public Optional<MaterialPurchaseVo> toVo(Long id) {
        if (id == null) {
            return Optional.empty();
        }
        return materialPurchaseRepository.findById(id).map(this::toVo);
    }

    public MaterialPurchaseVo toVo(MaterialPurchase schedule) {
        if (schedule == null) {
            return null;
        }

        // 使用 ModelMapper 映射基础字段
        return modelMapper.map(schedule, MaterialPurchaseVo.class);
    }


}
