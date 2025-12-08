package com.motiveschina.erp.domain.common.clause;

import com.motiveschina.erp.framework.core.AbstractDomainRoot;
import com.motiveschina.erp.framework.core.ErrorCode;
import com.motiveschina.erp.framework.core.SimpleErrorCode;
import com.motiveschina.erp.framework.utils.AssertionUtils;
import jakarta.persistence.Column;
import jakarta.persistence.Entity;
import jakarta.persistence.Lob;
import jakarta.persistence.Table;
import lombok.Getter;
import lombok.Setter;
import lombok.experimental.FieldNameConstants;

/**
 * 条款
 * <li>描述某一协议/合同或者跟某种三方进行签约的时候进行一些条款约束，包括但不限于签订合同的时候选择对应条款</li>
 */
@Entity
@Table(name = "com_clause")
@Getter
@Setter
@FieldNameConstants
public class Clause extends AbstractDomainRoot {
    public static final ErrorCode INVALID_STATUS = SimpleErrorCode.of("INVALID_STATUS", "只有草稿状态可以删除");

    @Column(name = "name", nullable = false)
    private String name;

    @Column(name = "type", nullable = false)
    private ClauseType type;

    @Lob
    @Column(name = "content", nullable = false, columnDefinition = "text")
    private String content;

    @Column(name = "status", nullable = false)
    private ClauseStatus status = ClauseStatus.DRAFT;

    public void enable() {
        AssertionUtils.must(this.status == ClauseStatus.DRAFT, INVALID_STATUS);
        this.status = ClauseStatus.ENABLED;
    }

    public void disable() {
        AssertionUtils.must(this.status == ClauseStatus.ENABLED, INVALID_STATUS);
        this.status = ClauseStatus.DISABLED;
    }

    public void submit() {
        AssertionUtils.must(this.status == ClauseStatus.DRAFT, INVALID_STATUS);
        this.status = ClauseStatus.ENABLED;
    }

}
