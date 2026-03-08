package com.motiveschina.erp.domain.sys.comment;

import com.motiveschina.erp.framework.core.AbstractDomainRoot;
import jakarta.persistence.Column;
import jakarta.persistence.Convert;
import jakarta.persistence.Entity;
import jakarta.persistence.Table;
import lombok.Getter;
import lombok.Setter;

@Entity
@Table(name = "sys_comment")
@Getter
@Setter
public class Comment extends AbstractDomainRoot {

    @Column(name = "order_no", length = 64)
    private String orderNo;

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
