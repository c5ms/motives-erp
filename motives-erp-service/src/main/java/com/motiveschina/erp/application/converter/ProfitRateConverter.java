package com.motiveschina.erp.application.converter;

import cn.hutool.core.bean.BeanUtil;
import com.motiveschina.erp.application.model.dto.ProfitRateDto;
import com.motiveschina.erp.application.model.vo.CustomerVo;
import com.motiveschina.erp.application.model.vo.DingDeptVo;
import com.motiveschina.erp.domain.sys.profit.ProfitRate;
import com.motiveschina.erp.domain.sys.profit.ProfitRateBizType;
import com.motiveschina.erp.domain.sys.partner.Customer;
import com.motiveschina.erp.domain.sys.user.identity.DingDept;
import lombok.RequiredArgsConstructor;
import org.modelmapper.ModelMapper;
import org.springframework.stereotype.Component;

import java.util.Optional;

/**
 * 利润率配置转换器
 * 定位：数据转换层
 */
@Component
@RequiredArgsConstructor
public class ProfitRateConverter {

    private final ModelMapper modelMapper;

    /**
     * 实体转DTO
     * 场景：查询利润率配置
     */
    public ProfitRateDto toDto(ProfitRate entity) {
        if (entity == null) return null;

        var dto = new ProfitRateDto();
        BeanUtil.copyProperties(entity, dto, ProfitRate.Fields.customer, ProfitRate.Fields.department);

        dto.setCustomerId(Optional.ofNullable(entity.getCustomer())
            .map(Customer::getId)
            .orElse(null));

        dto.setCustomer(Optional.ofNullable(entity.getCustomer())
            .map(c -> modelMapper.map(c, CustomerVo.class))
            .orElse(null));

        dto.setDepartmentId(Optional.ofNullable(entity.getDepartment())
            .map(DingDept::getId)
            .orElse(null));

        dto.setDepartment(Optional.ofNullable(entity.getDepartment())
            .map(d -> modelMapper.map(d, DingDeptVo.class))
            .orElse(null));

        dto.setBizType(Optional.ofNullable(entity.getBizType())
            .map(ProfitRateBizType::name)
            .orElse(null));

        return dto;
    }
}
