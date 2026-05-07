package com.motiveschina.erp.application.converter;

import cn.hutool.core.bean.BeanUtil;
import com.motiveschina.erp.application.model.dto.SampleBomDto;
import com.motiveschina.erp.application.model.dto.SampleBomSkuConfigDto;
import com.motiveschina.erp.application.model.vo.MaterialVo;
import com.motiveschina.erp.domain.develop.bom.SampleBom;
import com.motiveschina.erp.domain.develop.bom.SampleBomSkuConfig;
import com.motiveschina.erp.domain.develop.material.SampleMaterialRequest;
import com.motiveschina.erp.domain.develop.material.SampleMaterialRequestRepository;
import com.motiveschina.erp.domain.develop.material.SampleMaterialRequestStatus;
import com.motiveschina.erp.domain.sys.material.MaterialRepository;
import com.motiveschina.erp.framework.core.DomainRoot;
import org.modelmapper.ModelMapper;
import org.springframework.stereotype.Component;

import java.util.List;
import java.util.Optional;

/**
 * 样品BOM转换器
 */
@Component
public class SampleBomConverter {

    private final ModelMapper modelMapper;
    private final MaterialRepository materialRepository;
    private final SampleMaterialRequestRepository sampleMaterialRequestRepository;

    public SampleBomConverter(ModelMapper modelMapper, 
                              MaterialRepository materialRepository,
                              SampleMaterialRequestRepository sampleMaterialRequestRepository) {
        this.modelMapper = modelMapper;
        this.materialRepository = materialRepository;
        this.sampleMaterialRequestRepository = sampleMaterialRequestRepository;
    }

    public SampleBomDto toDto(SampleBom entity) {
        if (entity == null) return null;

        var dto = new SampleBomDto();
        BeanUtil.copyProperties(entity, dto);

        dto.setMaterialId(Optional.ofNullable(entity.getMaterial())
            .map(DomainRoot::getId)
            .orElse(null));

        dto.setMaterial(Optional.ofNullable(entity.getMaterial())
            .map(m -> modelMapper.map(m, MaterialVo.class))
            .orElse(null));

        dto.setSkuConfigs(toSkuConfigDtoList(entity.getSkuConfigs()));
        dto.setTotalDemandQty(entity.getTotalDemandQty());

        // 样料申请单统计
        var requests = sampleMaterialRequestRepository.findBySampleBomId(entity.getId());
        dto.setHasMaterialRequests(!requests.isEmpty());
        dto.setTotalRequestCount(requests.size());
        dto.setCompletedRequestCount(
            (int) requests.stream()
                .filter(r -> r.getStatus() == SampleMaterialRequestStatus.COMPLETED)
                .count()
        );

        return dto;
    }

    private List<SampleBomSkuConfigDto> toSkuConfigDtoList(List<SampleBomSkuConfig> configs) {
        if (configs == null || configs.isEmpty()) return List.of();

        return configs.stream()
            .map(this::toSkuConfigDto)
            .toList();
    }

    private SampleBomSkuConfigDto toSkuConfigDto(SampleBomSkuConfig config) {
        if (config == null) return null;

        var dto = new SampleBomSkuConfigDto();
        dto.setSampleOrderItemId(config.getSampleOrderItemId());
        dto.setMaterialId(config.getMaterialId());
        dto.setDemandQty(config.getDemandQty());

        if (config.getMaterialId() != null) {
            materialRepository.findById(config.getMaterialId())
                .ifPresent(material -> dto.setMaterial(modelMapper.map(material, MaterialVo.class)));
        }

        return dto;
    }
}