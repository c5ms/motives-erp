package com.motiveschina.erp.application.converter;

import cn.hutool.core.bean.BeanUtil;
import com.motiveschina.erp.application.actions.SinosureAction;
import com.motiveschina.erp.application.model.dto.SinosureDto;
import com.motiveschina.erp.application.model.dto.SinosureBulkShipmentDto;
import com.motiveschina.erp.domain.sys.user.DingDeptRepository;
import com.motiveschina.erp.domain.sys.user.UserRepository;
import com.motiveschina.erp.domain.shipment.sinosure.Sinosure;
import com.motiveschina.erp.framework.core.action.ActionManager;
import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Component;

/**
 * 出口险单据转换器
 * 定位：数据转换层
 */
@Component
@RequiredArgsConstructor
public class SinosureConverter {

    private final ActionManager actionManager;
    private final UserRepository userRepository;
    private final DingDeptRepository dingDeptRepository;
    private final SinosureBulkShipmentConverter sinosureBulkShipmentConverter;

    public SinosureDto toQueryResult(Sinosure entity) {
        if (entity == null) return null;

        var dto = new SinosureDto();
        BeanUtil.copyProperties(entity, dto);

        if (entity.getCreateBy() != null) {
            userRepository.findById(entity.getCreateBy())
                .ifPresent(user -> {
                    dto.setCreator(user.getName());
                    if (user.getDingDeptId() != null) {
                        dingDeptRepository.findByDeptId(user.getDingDeptId())
                            .ifPresent(dept -> dto.setCreateDeptName(dept.getName()));
                    }
                });
        }

        dto.setAction(actionManager.getPermission(entity, SinosureAction.class));

        return dto;
    }

    public SinosureDto toDto(Sinosure entity) {
        if (entity == null) return null;

        var dto = new SinosureDto();
        BeanUtil.copyProperties(entity, dto);

        if (entity.getCreateBy() != null) {
            userRepository.findById(entity.getCreateBy())
                .ifPresent(user -> {
                    dto.setCreator(user.getName());
                    if (user.getDingDeptId() != null) {
                        dingDeptRepository.findByDeptId(user.getDingDeptId())
                            .ifPresent(dept -> dto.setCreateDeptName(dept.getName()));
                    }
                });
        }

        dto.setAction(actionManager.getPermission(entity, SinosureAction.class));

        if (entity.getBulkShipments() != null && !entity.getBulkShipments().isEmpty()) {
            var bulkShipments = entity.getBulkShipments().stream()
                .map(sinosureBulkShipmentConverter::toDto)
                .toList();
            dto.setBulkShipments(bulkShipments);
        }

        return dto;
    }
}