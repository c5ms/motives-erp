package com.motiveschina.erp.application.converter;

import com.motiveschina.erp.application.model.dto.BulkTechnicDto;
import com.motiveschina.erp.application.model.vo.SysFileVo;
import com.motiveschina.erp.application.model.vo.BulkTechnicVo;
import com.motiveschina.erp.domain.common.file.SysFileRepository;
import com.motiveschina.erp.domain.bulk.technic.BulkTechnic;
import com.motiveschina.erp.domain.bulk.technic.BulkTechnicRepository;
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
public class BulkTechnicConverter {

    private final BulkTechnicRepository bulkTechnicRepository;
    private final CustomerConverter customerConverter;
    private final SysFileConverter sysFileConverter;
    private final SysFileRepository sysFileRepository;

    public Optional<BulkTechnicDto> toDto(Long id) {
        if (id == null) {
            return Optional.empty();
        }
        return bulkTechnicRepository.findById(id).map(this::toDto);
    }

    public Optional<BulkTechnicDto> toDtoByNo(No no) {
        return bulkTechnicRepository.findByNo(no).map(this::toDto);
    }

    public BulkTechnicDto toDto(BulkTechnic bulkTechnic) {
        if (bulkTechnic == null) {
            return null;
        }
        return BulkTechnicDto.builder()
            .id(bulkTechnic.getId())
            .version(bulkTechnic.getVersion())
            .no(bulkTechnic.getNo())
            .customerId(bulkTechnic.getCustomer() != null ? bulkTechnic.getCustomer().getId() : null)
            .customer(customerConverter.toVo(bulkTechnic.getCustomer() != null ? bulkTechnic.getCustomer().getId() : null).orElse(null))
            .styleNo(bulkTechnic.getStyleNo())
            .remark(bulkTechnic.getRemark())
            .description(bulkTechnic.getDescription())
            .fileIds(bulkTechnic.getFiles())
            .status(bulkTechnic.getStatus())
            .createAt(bulkTechnic.getCreateAt())
            .updateAt(bulkTechnic.getUpdateAt())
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

    public Optional<BulkTechnicVo> toVo(Long id) {
        if (id == null) {
            return Optional.empty();
        }
        return bulkTechnicRepository.findById(id).map(this::toVo);
    }

    public BulkTechnicVo toVo(BulkTechnic bulkTechnic) {
        if (bulkTechnic == null) {
            return null;
        }
        return BulkTechnicVo.builder()
            .id(bulkTechnic.getId())
            .no(bulkTechnic.getNo())
            .styleNo(bulkTechnic.getStyleNo())
            .build();
    }

}
