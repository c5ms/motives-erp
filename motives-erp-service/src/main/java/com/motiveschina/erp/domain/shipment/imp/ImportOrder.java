package com.motiveschina.erp.domain.shipment.imp;

import com.motiveschina.erp.domain.core.model.GoodType;
import com.motiveschina.erp.domain.core.no.OrderNo;
import com.motiveschina.erp.domain.core.no.OrderNoJpaConverter;
import com.motiveschina.erp.framework.core.AbstractDomainRoot;
import com.motiveschina.erp.framework.utils.AssertionUtils;
import jakarta.persistence.*;
import lombok.Getter;
import lombok.Setter;
import lombok.experimental.FieldNameConstants;

import java.util.ArrayList;
import java.util.List;

/**
 * 进口单
 * <p>
 * 业务定位：负责公司进口报关业务的单据
 */
@Table(name = "import_order")
@Entity
@Getter
@Setter
@FieldNameConstants
public class ImportOrder extends AbstractDomainRoot {

    // ==================== 基本信息 ====================

    // 系统生成 进口单号 唯一
    @Convert(converter = OrderNoJpaConverter.class)
    @Column(name = "no", unique = true, length = 50)
    private OrderNo no;

    // 用户输入 货物类型 预留成衣
    @Enumerated(EnumType.STRING)
    @Column(name = "good_type", length = 20)
    private GoodType goodType = GoodType.MATERIAL;

    // 用户输入 备注
    @Column(name = "remark", length = 1000)
    private String remark;

    // 状态机控制 只能通过方法修改
    @Enumerated(EnumType.STRING)
    @Column(name = "status", length = 20)
    private ImportOrderStatus status = ImportOrderStatus.DRAFT;

    // ==================== 业务方法 ====================

    // 规则：仅草稿可提交
    public void submit() {
        AssertionUtils.must(this.status == ImportOrderStatus.DRAFT, "仅草稿可提交");
        this.status = ImportOrderStatus.SUBMITTED;
    }

    // 规则：仅已提交可完成
    public void complete() {
        AssertionUtils.must(this.status == ImportOrderStatus.SUBMITTED, "仅已提交可完成");
        this.status = ImportOrderStatus.COMPLETED;
    }

    // 规则：仅已提交可撤销
    public void revoke() {
        AssertionUtils.must(this.status == ImportOrderStatus.SUBMITTED, "仅已提交可撤销");
        this.status = ImportOrderStatus.DRAFT;
    }

    public boolean canDelete() {
        return this.status == ImportOrderStatus.DRAFT;
    }

    public boolean isDraft() {
        return this.status.isDraft();
    }

    public boolean isSubmitted() {
        return this.status.isSubmitted();
    }

    public boolean isCompleted() {
        return this.status.isCompleted();
    }
}