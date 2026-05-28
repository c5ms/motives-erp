package com.motiveschina.erp.application.service;

import com.motiveschina.erp.application.converter.UserSystemGroupConverter;
import com.motiveschina.erp.application.model.dto.UserSystemGroupDto;
import com.motiveschina.erp.domain.sys.group.UserSystemGroup;
import com.motiveschina.erp.domain.sys.group.UserSystemGroupRepository;
import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.time.LocalDate;
import java.util.Optional;

@Service
@RequiredArgsConstructor
public class UserSystemGroupService {

    private final UserSystemGroupRepository userSystemGroupRepository;
    private final UserSystemGroupConverter userSystemGroupConverter;

    @Transactional(rollbackFor = Exception.class)
    public UserSystemGroupDto set(UserSystemGroupDto dto) {
        var existing = userSystemGroupRepository.findByUserId(dto.getUserId());

        if (existing.isPresent()) {
            var entity = existing.get();
            entity.setSystemGroupId(dto.getSystemGroupId());
            entity.setValidFrom(dto.getValidFrom() != null ? dto.getValidFrom() : LocalDate.now());
            entity.setValidTo(dto.getValidTo());
            userSystemGroupRepository.save(entity);
            return userSystemGroupConverter.toDto(entity);
        }

        var entity = new UserSystemGroup();
        entity.setUserId(dto.getUserId());
        entity.setSystemGroupId(dto.getSystemGroupId());
        entity.setValidFrom(dto.getValidFrom() != null ? dto.getValidFrom() : LocalDate.now());
        entity.setValidTo(dto.getValidTo());

        userSystemGroupRepository.save(entity);
        return userSystemGroupConverter.toDto(entity);
    }

    @Transactional(rollbackFor = Exception.class)
    public void delete(Long userId) {
        userSystemGroupRepository.deleteByUserId(userId);
    }

    @Transactional(readOnly = true)
    public Optional<UserSystemGroupDto> getByUserId(Long userId) {
        return userSystemGroupRepository.findByUserId(userId).map(userSystemGroupConverter::toDto);
    }
}