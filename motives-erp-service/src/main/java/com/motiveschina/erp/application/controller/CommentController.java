package com.motiveschina.erp.application.controller;

import com.motiveschina.erp.application.converter.CommentConverter;
import com.motiveschina.erp.application.model.dto.CommentDto;
import com.motiveschina.erp.application.model.query.CommentQuery;
import com.motiveschina.erp.application.service.CommentService;
import com.motiveschina.erp.framework.core.PageResult;
import io.swagger.v3.oas.annotations.Operation;
import io.swagger.v3.oas.annotations.Parameter;
import io.swagger.v3.oas.annotations.tags.Tag;
import jakarta.validation.Valid;
import lombok.RequiredArgsConstructor;
import org.springdoc.core.annotations.ParameterObject;
import org.springframework.data.domain.Pageable;
import org.springframework.data.domain.Sort;
import org.springframework.data.web.PageableDefault;
import org.springframework.web.bind.annotation.*;

import java.util.Optional;

@RestController
@Tag(name = "评论管理", description = "评论的管理接口")
@RequiredArgsConstructor
public class CommentController {

    private final CommentService commentService;
    private final CommentConverter commentConverter;

    @Operation(summary = "根据ID获取")
    @GetMapping("comment.getById")
    public Optional<CommentDto> getById(@Parameter(description = "ID") @RequestParam Long id) {
        return commentConverter.toDto(id);
    }

    @Operation(summary = "分页查询")
    @GetMapping("comment.query")
    public PageResult<CommentDto> query(@ParameterObject CommentQuery query,
                                        @ParameterObject @PageableDefault(sort = "id", direction = Sort.Direction.DESC) Pageable pageable) {
        var result = commentService.query(query, pageable);
        return PageResult.of(result.getContent(), result.getTotalElements()).map(commentConverter::toDto);
    }

    @Operation(summary = "保存")
    @PostMapping("comment.save")
    public CommentDto save(@Valid @RequestBody CommentDto dto) {
        var comment = commentService.save(dto);
        return commentConverter.toDto(comment);
    }

    @Operation(summary = "回复")
    @PostMapping("comment.reply")
    public CommentDto reply(@Valid @RequestBody CommentDto dto) {
        var comment = commentService.reply(dto);
        return commentConverter.toDto(comment);
    }

    @Operation(summary = "删除")
    @PostMapping("comment.delete")
    public void delete(@Parameter(description = "ID") @RequestParam Long id) {
        commentService.delete(id);
    }
}
