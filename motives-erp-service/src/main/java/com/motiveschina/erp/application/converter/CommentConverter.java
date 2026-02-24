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
        return new CommentDto()
            .setId(c.getId())
            .setBusinessType(c.getBusinessType())
            .setBusinessId(c.getBusinessId())
            .setParentId(c.getParentId())
            .setLevel(c.getLevel())
            .setContent(c.getContent())
            .setIsImportant(c.getIsImportant())
            .setCreateBy(c.getCreateBy())
            .setCreateByName(createByName)
            .setCreateByAvatar(createByAvatar)
            .setCreateAt(c.getCreateAt())
            .setUpdateAt(c.getUpdateAt())
            ;
    }
}
