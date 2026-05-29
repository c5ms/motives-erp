package com.motiveschina.erp.domain.sample.borrow;

import com.motiveschina.erp.framework.core.DomainEnum;
import lombok.AllArgsConstructor;
import lombok.Getter;

/**
 * 样衣借样单状态（结果域）
 *
 * <pre>
 * 表达单据本身的确认/审批结果：
 * DRAFT → EFFECTIVE
 * </pre>
 */
@Getter
@AllArgsConstructor
public enum SampleGarmentBorrowStatus implements DomainEnum {
    /**
     * 草稿
     */
    DRAFT,
    /**
     * 已提交（待审核）
     */
    EFFECTIVE,
    /**
     * 已审核
     */
    APPROVED,
    /**
     * 已办结
     */
    COMPLETED
}
