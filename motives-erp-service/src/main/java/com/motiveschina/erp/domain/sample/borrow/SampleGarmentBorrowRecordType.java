package com.motiveschina.erp.domain.sample.borrow;

import com.motiveschina.erp.framework.core.DomainEnum;
import lombok.AllArgsConstructor;
import lombok.Getter;

/**
 * 借样操作类型（结果域）
 */
@Getter
@AllArgsConstructor
public enum SampleGarmentBorrowRecordType implements DomainEnum {
    /**
     * 归还
     */
    RETURN,
    /**
     * 丢失
     */
    LOST
}
