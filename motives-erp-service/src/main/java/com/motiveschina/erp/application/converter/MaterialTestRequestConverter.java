package com.motiveschina.erp.application.converter;

import cn.hutool.core.bean.BeanUtil;
import com.motiveschina.erp.application.actions.MaterialTestRequestAction;
import com.motiveschina.erp.application.model.dto.MaterialTestRequestDto;
import com.motiveschina.erp.application.model.vo.BulkOrderVo;
import com.motiveschina.erp.application.model.vo.CustomerVo;
import com.motiveschina.erp.application.model.vo.MaterialVo;
import com.motiveschina.erp.application.model.vo.ThirdCompanyVo;
import com.motiveschina.erp.domain.material.testing.MaterialTestRequest;
import com.motiveschina.erp.framework.core.DomainRoot;
import com.motiveschina.erp.framework.core.action.ActionManager;
import lombok.RequiredArgsConstructor;
import org.modelmapper.ModelMapper;
import org.springframework.stereotype.Component;

import java.util.Optional;

@Component
@RequiredArgsConstructor
public class MaterialTestRequestConverter {

    private final ModelMapper modelMapper;
    private final ActionManager actionManager;

    public MaterialTestRequestDto toQueryResult(MaterialTestRequest request) {
        if (request == null) return null;

        var dto = new MaterialTestRequestDto();
        BeanUtil.copyProperties(request, dto);

        dto.setTestOrgId(Optional.ofNullable(request.getTestOrg()).map(DomainRoot::getId).orElse(null));
        dto.setTestOrg(Optional.ofNullable(request.getTestOrg()).map(t -> modelMapper.map(t, ThirdCompanyVo.class)).orElse(null));

        dto.setBulkOrderId(Optional.ofNullable(request.getBulkOrder()).map(DomainRoot::getId).orElse(null));
        dto.setBulkOrder(Optional.ofNullable(request.getBulkOrder()).map(b -> modelMapper.map(b, BulkOrderVo.class)).orElse(null));

        dto.setMaterialId(Optional.ofNullable(request.getMaterial()).map(DomainRoot::getId).orElse(null));
        dto.setMaterial(Optional.ofNullable(request.getMaterial()).map(m -> modelMapper.map(m, MaterialVo.class)).orElse(null));

        dto.setCustomerId(Optional.ofNullable(request.getCustomer()).map(DomainRoot::getId).orElse(null));
        dto.setCustomer(Optional.ofNullable(request.getCustomer()).map(c -> modelMapper.map(c, CustomerVo.class)).orElse(null));

        dto.setAction(actionManager.getPermission(request, MaterialTestRequestAction.class));

        return dto;
    }

    public MaterialTestRequestDto toDto(MaterialTestRequest request) {
        return toQueryResult(request);
    }
}