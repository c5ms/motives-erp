package com.motiveschina.erp.application.converter;

import com.motiveschina.erp.application.model.dto.TechnicManualDto;
import com.motiveschina.erp.application.model.vo.SysFileVo;
import com.motiveschina.erp.application.model.vo.TechnicManualVo;
import com.motiveschina.erp.domain.common.file.SysFileRepository;
import com.motiveschina.erp.domain.production.technic.TechnicManual;
import com.motiveschina.erp.domain.production.technic.TechnicManualRepository;
import com.motiveschina.erp.domain.shared.no.No;
import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Component;
import org.springframework.transaction.annotation.Transactional;

import java.util.Collections;
import java.util.List;
import java.util.Optional;
import java.util.stream.Collectors;

@Component
@RequiredArgsConstructor
@Transactional(readOnly = true)
public class TechnicManualConverter {

    private final TechnicManualRepository technicManualRepository;
    private final CustomerConverter customerConverter;
    private final SysFileConverter sysFileConverter;
    private final SysFileRepository sysFileRepository;

    public Optional<TechnicManualDto> toDto(Long id) {
        if (id == null) {
            return Optional.empty();
        }
        return technicManualRepository.findById(id).map(this::toDto);
    }

    public Optional<TechnicManualDto> toDtoByNo(No no) {
        return technicManualRepository.findByNo(no).map(this::toDto);
    }

    public TechnicManualDto toDto(TechnicManual technicManual) {
        if (technicManual == null) {
            return null;
        }
        return TechnicManualDto.builder()
            .id(technicManual.getId())
            .version(technicManual.getVersion())
            .no(technicManual.getNo())
            .customerId(technicManual.getCustomer() != null ? technicManual.getCustomer().getId() : null)
            .customer(customerConverter.toVo(technicManual.getCustomer() != null ? technicManual.getCustomer().getId() : null).orElse(null))
            .styleNo(technicManual.getStyleNo())
            .remark(technicManual.getRemark())
            .description(technicManual.getDescription())
            .fileIds(technicManual.getFiles())
            .status(technicManual.getStatus())
            .createAt(technicManual.getCreateAt())
            .updateAt(technicManual.getUpdateAt())
            .build();
    }

    private List<SysFileVo> toSysFileVos(List<Long> fileIds) {
        if (fileIds == null || fileIds.isEmpty()) {
            return Collections.emptyList();
        }
        return fileIds.stream()
            .map(sysFileRepository::findById)
            .filter(Optional::isPresent)
            .map(Optional::get)
            .map(sysFileConverter::toVo)
            .filter(java.util.Objects::nonNull)
            .collect(Collectors.toList());
    }

    public Optional<TechnicManualVo> toVo(Long id) {
        if (id == null) {
            return Optional.empty();
        }
        return technicManualRepository.findById(id).map(this::toVo);
    }

    public TechnicManualVo toVo(TechnicManual technicManual) {
        if (technicManual == null) {
            return null;
        }
        return TechnicManualVo.builder()
            .id(technicManual.getId())
            .no(technicManual.getNo())
            .styleNo(technicManual.getStyleNo())
            .build();
    }

}
