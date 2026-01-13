package com.motiveschina.erp.application.converter;

import com.motiveschina.erp.application.model.dto.DingDeptDto;
import com.motiveschina.erp.domain.common.user.DingDept;
import com.motiveschina.erp.domain.common.user.DingDeptRepository;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.stereotype.Component;
import org.springframework.transaction.annotation.Transactional;

import java.util.Optional;

@Slf4j
@Component
@RequiredArgsConstructor
@Transactional(readOnly = true)
public class DingDeptConvertor {
    private final DingDeptRepository dingDeptRepository;

    public Optional<DingDeptDto> toDto(Long id) {
        if (null == id) {
            return Optional.empty();
        }
        return dingDeptRepository.findByDeptId(id).map(this::toDto);
    }

    /**
     * 将DingDept实体转换为DingDeptDto
     *
     * @param dingDept DingDept实体
     * @return DingDeptDto
     */
    public DingDeptDto toDto(DingDept dingDept) {
        if (dingDept == null) {
            return null;
        }
        DingDeptDto dto = new DingDeptDto();
        dto.setId(dingDept.getId());
        dto.setName(dingDept.getName());
        dto.setDeptId(dingDept.getDeptId());
        dto.setParentId(dingDept.getParentId());
        return dto;
    }
}
