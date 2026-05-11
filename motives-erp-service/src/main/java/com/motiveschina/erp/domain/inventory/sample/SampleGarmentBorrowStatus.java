package com.motiveschina.erp.domain.inventory.sample;

import com.motiveschina.erp.framework.core.DomainEnum;
import lombok.AllArgsConstructor;
import lombok.Getter;

/**
 * 样衣借样单状态
 */
@Getter
@AllArgsConstructor
public enum SampleGarmentBorrowStatus implements DomainEnum {
    /** 草稿 */
    DRAFT,
    /** 已提交 */
    SUBMITTED,
    /** 已借出 - 已借出给借样对象 */
    BORROWED,
    /** 已签收 - 对方确认接收 */
    RECEIVED,
    /** 已完成 - 归还完成 */
    FINISHED
}