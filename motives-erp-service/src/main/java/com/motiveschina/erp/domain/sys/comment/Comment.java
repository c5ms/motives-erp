package com.motiveschina.erp.domain.sys.comment;

import com.motiveschina.erp.framework.core.AbstractDomainRoot;
import jakarta.persistence.*;
import lombok.Getter;
import lombok.Setter;

@Entity
@Table(name = "sys_comment")
@Getter
@Setter
public class Comment extends AbstractDomainRoot {

    // 业务归属
    @Enumerated(EnumType.STRING)
    @Column(name = "business_type", length = 32)
    private CommentBusinessType businessType;

    // 业务ID：订单ID/生产单ID/采购单ID/出运ID
    @Column(name = "business_id")
    private Long businessId;

    // 评论层级
    @Column(name = "parent_id")
    private Long parentId;

    @Convert(converter = CommentLevelJpaConverter.class)
    @Column(name = "level")
    private CommentLevel level;

    // 4. 内容
    @Column(name = "content")
    private String content;

    @Convert(converter = CommentImportanceJpaConverter.class)
    @Column(name = "is_important")
    private CommentImportance isImportant;

}
