package com.motiveschina.erp.application.converter;

import com.motiveschina.erp.application.model.dto.TechnicManualDto;
import com.motiveschina.erp.application.model.vo.TechnicManualVo;
import com.motiveschina.erp.domain.shared.no.No;
import com.motiveschina.erp.domain.technic.TechnicManual;
import com.motiveschina.erp.domain.technic.TechnicManualRepository;
import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Component;
import org.springframework.transaction.annotation.Transactional;

import java.util.Optional;

@Component
@RequiredArgsConstructor
@Transactional(readOnly = true)
public class TechnicManualConverter {

    private final TechnicManualRepository technicManualRepository;
    private final CustomerConverter customerConverter;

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
            .techDescription(technicManual.getTechDescription())
            .attachments(technicManual.getAttachments())
            .status(technicManual.getStatus())
            .createAt(technicManual.getCreateAt())
            .updateAt(technicManual.getUpdateAt())
            .build();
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
