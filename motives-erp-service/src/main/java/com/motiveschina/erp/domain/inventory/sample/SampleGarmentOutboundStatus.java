package com.motiveschina.erp.domain.inventory.sample;

import com.motiveschina.erp.framework.core.DomainEnum;
import lombok.AllArgsConstructor;
import lombok.Getter;

@Getter
@AllArgsConstructor
public enum SampleGarmentOutboundStatus implements DomainEnum {
    /** 草稿 - 可编辑、可删除，未提交 */
    DRAFT,
    /** 已提交 - 等待办结，办结后扣减库存 */
    SUBMITTED,
    /** 已执行 - 已扣减库存，已发出（原名 COMPLETED） */
    EXECUTED,
    /** 已签收 - 对方确认接收，流程结束 */
    RECEIVED
}