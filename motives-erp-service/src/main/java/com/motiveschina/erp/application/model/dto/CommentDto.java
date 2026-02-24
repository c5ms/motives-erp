package com.motiveschina.erp.application.model.dto;

import io.swagger.v3.oas.annotations.media.Schema;
import jakarta.validation.constraints.NotNull;
import jakarta.validation.constraints.Size;
import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Data;
import lombok.NoArgsConstructor;

import com.motiveschina.erp.domain.sys.comment.CommentBusinessType;
import com.motiveschina.erp.domain.sys.comment.CommentImportance;
import com.motiveschina.erp.domain.sys.comment.CommentLevel;

import java.time.LocalDateTime;

@Data
@Builder
@NoArgsConstructor
@AllArgsConstructor
@Schema(description = "评论")
public class CommentDto {

    @Schema(description = "ID")
    private Long id;

    @Schema(description = "业务类型：BULK_ORDER=大货订单 DELIVERY=出运 PURCHASE=采购 PRODUCE=加工")
    private CommentBusinessType businessType;

    @Schema(description = "业务ID")
    private Long businessId;

    @Schema(description = "父评论ID，0为一级评论")
    private Long parentId;

    @Schema(description = "层级：COMMENT=评论 REPLY=回复")
    private CommentLevel level;

    @NotNull(message = "内容不能为空")
    @Size(max = 2000, message = "内容长度不能超过2000")
    @Schema(description = "评论内容")
    private String content;

    @Schema(description = "重要程度：NORMAL=普通 IMPORTANT=重要")
    private CommentImportance isImportant;

    @Schema(description = "创建人ID", accessMode = Schema.AccessMode.READ_ONLY)
    private Long createBy;

    @Schema(description = "创建人姓名", accessMode = Schema.AccessMode.READ_ONLY)
    private String createByName;

    @Schema(description = "创建人头像URL", accessMode = Schema.AccessMode.READ_ONLY)
    private String createByAvatar;

    @Schema(description = "创建时间", accessMode = Schema.AccessMode.READ_ONLY)
    private LocalDateTime createAt;

    @Schema(description = "更新时间", accessMode = Schema.AccessMode.READ_ONLY)
    private LocalDateTime updateAt;
}
