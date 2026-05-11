package com.motiveschina.erp.domain.inventory.sample;

import com.motiveschina.erp.framework.core.DomainEnum;
import lombok.AllArgsConstructor;
import lombok.Getter;

@Getter
@AllArgsConstructor
public enum SampleGarmentInboundStatus implements DomainEnum {
    /** 草稿 - 可编辑、可删除，未提交 */
    DRAFT,
    /** 已提交 - 等待办结，办结后生成库存 */
    SUBMITTED,
    /** 已执行 - 已生成样衣库存，不可撤销（原名 COMPLETED） */
    EXECUTED,
    /** 已关闭 - 取消入库流程，不生成库存 */
    CLOSED
}