package com.motiveschina.erp.application.converter;

import com.motiveschina.erp.application.model.dto.*;
import com.motiveschina.erp.application.model.vo.MaterialVo;
import com.motiveschina.erp.domain.bulk.bom.BulkBom;
import com.motiveschina.erp.domain.bulk.bom.BulkBomGroup;
import com.motiveschina.erp.domain.bulk.bom.BulkMaterial;
import com.motiveschina.erp.domain.bulk.bom.BulkMaterialConsumption;
import com.motiveschina.erp.domain.bulk.bom.BulkMaterialSkuConfig;
import com.motiveschina.erp.domain.sys.material.MaterialRepository;
import com.motiveschina.erp.domain.sys.partner.CustomerRepository;
import lombok.RequiredArgsConstructor;
import org.modelmapper.ModelMapper;
import org.springframework.stereotype.Component;
import org.springframework.transaction.annotation.Transactional;

import java.util.List;
import java.util.Optional;

@Component
@RequiredArgsConstructor
@Transactional(readOnly = true)
public class BulkBomConverter {

    private final ModelMapper modelMapper;

    public BulkBomDto toDto(BulkBom bom) {
        if (bom == null) return null;
        return modelMapper.map(bom, BulkBomDto.class);
    }

}
