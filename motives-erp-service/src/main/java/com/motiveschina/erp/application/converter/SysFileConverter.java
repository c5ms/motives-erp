package com.motiveschina.erp.application.converter;

import com.motiveschina.erp.application.model.dto.SysFileDto;
import com.motiveschina.erp.application.model.vo.SysFileVo;
import com.motiveschina.erp.domain.common.file.SysFile;
import com.motiveschina.erp.domain.common.file.SysFileRepository;
import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Component;
import org.springframework.transaction.annotation.Transactional;

import java.util.Optional;

@Component
@RequiredArgsConstructor
@Transactional(readOnly = true)
public class SysFileConverter {

    private final SysFileRepository sysFileRepository;

    public Optional<SysFileDto> toDto(Long id) {
        if (id == null) {
            return Optional.empty();
        }
        return sysFileRepository.findById(id).map(this::toDto);
    }

    public SysFileDto toDto(SysFile sysFile) {
        if (sysFile == null) {
            return null;
        }
        return SysFileDto.builder()
            .id(sysFile.getId())
            .version(sysFile.getVersion())
            .name(sysFile.getName())
            .size(sysFile.getSize())
            .extension(sysFile.getExtension())
            .root(sysFile.getRoot())
            .directory(sysFile.getDirectory())
            .contentType(sysFile.getContentType())
            .storePath(sysFile.getStorePath())
            .path(sysFile.getPath())
            .hash(sysFile.getHash())
            .originalName(sysFile.getOriginalName())
            .createAt(sysFile.getCreateAt())
            .updateAt(sysFile.getUpdateAt())
            .build();
    }

    public SysFileVo toVo(SysFile sysFile) {
        if (sysFile == null) {
            return null;
        }
        return SysFileVo.builder()
            .id(sysFile.getId())
            .name(sysFile.getName())
            .path(sysFile.getPath())
            .originalName(sysFile.getOriginalName())
            .build();
    }
}
