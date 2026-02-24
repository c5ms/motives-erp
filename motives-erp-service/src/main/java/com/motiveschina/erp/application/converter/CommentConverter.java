package com.motiveschina.erp.application.converter;

import com.motiveschina.erp.application.model.dto.CommentDto;
import com.motiveschina.erp.domain.sys.comment.Comment;
import com.motiveschina.erp.domain.sys.comment.CommentRepository;
import com.motiveschina.erp.domain.sys.user.DingUserRepository;
import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Component;
import org.springframework.transaction.annotation.Transactional;

import java.util.Optional;

@Component
@RequiredArgsConstructor
@Transactional(readOnly = true)
public class CommentConverter {

    private final CommentRepository commentRepository;
    private final DingUserRepository dingUserRepository;

    public Optional<CommentDto> toDto(Long id) {
        if (id == null) return Optional.empty();
        return commentRepository.findById(id).map(this::toDto);
    }

    public CommentDto toDto(Comment c) {
        if (c == null) return null;
        String createByName = null;
        String createByAvatar = null;
        if (c.getCreateBy() != null) {
            var user = dingUserRepository.findById(c.getCreateBy()).orElse(null);
            if (user != null) {
                createByName = user.getName();
                createByAvatar = user.getAvatar();
            }
        }
        return CommentDto.builder()
            .id(c.getId())
            .businessType(c.getBusinessType())
            .businessId(c.getBusinessId())
            .parentId(c.getParentId())
            .level(c.getLevel())
            .content(c.getContent())
            .isImportant(c.getIsImportant())
            .createBy(c.getCreateBy())
            .createByName(createByName)
            .createByAvatar(createByAvatar)
            .createAt(c.getCreateAt())
            .updateAt(c.getUpdateAt())
            .build();
    }
}
