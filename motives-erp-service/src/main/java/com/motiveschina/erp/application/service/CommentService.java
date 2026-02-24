package com.motiveschina.erp.application.service;

import com.motiveschina.erp.application.model.dto.CommentDto;
import com.motiveschina.erp.application.model.query.CommentQuery;
import com.motiveschina.erp.application.service.support.ServiceUtils;
import com.motiveschina.erp.domain.sys.comment.Comment;
import com.motiveschina.erp.domain.sys.comment.CommentImportance;
import com.motiveschina.erp.domain.sys.comment.CommentLevel;
import com.motiveschina.erp.domain.sys.comment.CommentRepository;
import com.motiveschina.erp.framework.core.Specifications;
import com.motiveschina.erp.framework.utils.AssertionUtils;
import lombok.RequiredArgsConstructor;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.util.Objects;
import java.util.Optional;

@Service
@RequiredArgsConstructor
public class CommentService {

    private final CommentRepository commentRepository;

    @Transactional(readOnly = true)
    public Page<Comment> query(CommentQuery query, Pageable pageable) {
        var spec = Specifications.query(Comment.class)
            .and(Objects.nonNull(query.getBusinessType()), (root, q, b) -> b.equal(root.get("businessType"), query.getBusinessType()))
            .and(Objects.nonNull(query.getBusinessId()), (root, q, b) -> b.equal(root.get("businessId"), query.getBusinessId()))
            .getSpec();
        return commentRepository.findAll(spec, pageable);
    }

    @Transactional(rollbackFor = Exception.class)
    public Comment save(CommentDto dto) {
        long currentUserId = ServiceUtils.getCurrentUser().getId();
        Comment c = Optional.ofNullable(dto.getId())
            .map(commentRepository::require)
            .orElseGet(Comment::new);

        if (c.getId() != null) {
            AssertionUtils.must(Objects.equals(c.getCreateBy(), currentUserId), "只能修改自己发起的评论");
        }

        if (c.getId() == null) {
            c.setBusinessType(dto.getBusinessType());
            c.setBusinessId(dto.getBusinessId());
            c.setParentId(dto.getParentId() != null ? dto.getParentId() : 0L);
            c.setLevel(dto.getLevel() != null ? dto.getLevel() : CommentLevel.COMMENT);
        }
        c.setContent(dto.getContent());
        c.setIsImportant(dto.getIsImportant() != null ? dto.getIsImportant() : CommentImportance.NORMAL);
        return commentRepository.save(c);
    }

    @Transactional(rollbackFor = Exception.class)
    public Comment reply(CommentDto dto) {
        AssertionUtils.must(dto.getParentId() != null && dto.getParentId() > 0, "回复必须指定父评论ID");
        Comment parent = commentRepository.require(dto.getParentId());
        Comment c = new Comment();
        c.setBusinessType(parent.getBusinessType());
        c.setBusinessId(parent.getBusinessId());
        c.setParentId(parent.getId());
        c.setLevel(CommentLevel.REPLY);
        c.setContent(dto.getContent());
        c.setIsImportant(dto.getIsImportant() != null ? dto.getIsImportant() : CommentImportance.NORMAL);
        return commentRepository.save(c);
    }

    @Transactional(rollbackFor = Exception.class)
    public void delete(Long id) {
        Comment c = commentRepository.require(id);
        long currentUserId = ServiceUtils.getCurrentUser().getId();
        AssertionUtils.must(Objects.equals(c.getCreateBy(), currentUserId), "只能删除自己发起的评论");
        commentRepository.delete(c);
    }
}
