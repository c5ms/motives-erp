package com.motiveschina.erp.application.converter;

import com.motiveschina.erp.application.model.dto.UserDto;
import com.motiveschina.erp.domain.common.user.User;
import com.motiveschina.erp.domain.common.user.UserRepository;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.modelmapper.ModelMapper;
import org.springframework.stereotype.Component;
import org.springframework.transaction.annotation.Transactional;

import java.util.Optional;

@Slf4j
@Component
@RequiredArgsConstructor
@Transactional(readOnly = true)
public class UserConverter {

    private final UserRepository userRepository;
    private final ModelMapper modelMapper;

    public UserDto toDto(User user) {
        if (user == null) {
            return null;
        }

        return UserDto.builder()
            .id(user.getId())
            .username(user.getUsername())
            .realName(user.getRealName())
            .email(user.getEmail())
            .mobile(user.getMobile())
            .departmentId(user.getDepartmentId())
            .enabled(user.getEnabled())
            .lastLoginTime(user.getLastLoginTime())
            .roles(user.getRoles())
            .build();
    }

}
