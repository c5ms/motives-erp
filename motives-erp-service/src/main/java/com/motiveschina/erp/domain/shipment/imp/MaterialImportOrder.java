package com.motiveschina.erp.domain.shipment.imp;

import com.motiveschina.erp.domain.core.model.GoodType;
import com.motiveschina.erp.domain.core.no.OrderNo;
import com.motiveschina.erp.domain.core.no.OrderNoJpaConverter;
import com.motiveschina.erp.domain.sys.company.Company;
import com.motiveschina.erp.domain.sys.partner.Supplier;
import com.motiveschina.erp.framework.core.AbstractDomainRoot;
import com.motiveschina.erp.framework.utils.AssertionUtils;
import jakarta.persistence.*;
import lombok.Getter;
import lombok.Setter;
import lombok.experimental.FieldNameConstants;

import java.math.BigDecimal;
import java.util.ArrayList;
import java.util.List;

/**
 * 进口单
 * <p>
 * 业务定位：负责公司进口报关业务的单据
 */
@Table(name = "material_import_order")
@Entity
@Getter
@Setter
@FieldNameConstants
public class MaterialImportOrder extends AbstractDomainRoot {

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

    // 用户输入 往来账户 必填 创建后不可修改
    @ManyToOne(fetch = FetchType.LAZY)
    @JoinColumn(name = "company_id", nullable = false)
    private Company company;

    // 用户输入 供应商 必填 创建后不可修改
    @ManyToOne(fetch = FetchType.LAZY)
    @JoinColumn(name = "supplier_id", nullable = false)
    private Supplier supplier;

    // 用户输入 币种 必填 创建后不可修改
    @Column(name = "currency", length = 10, nullable = false)
    private String currency;

    // 状态机控制 只能通过方法修改
    @Enumerated(EnumType.STRING)
    @Column(name = "status", length = 20)
    private MaterialImportOrderStatus status = MaterialImportOrderStatus.DRAFT;

    // 下游关联 物料进口明细列表
    @OneToMany(mappedBy = "materialImportOrder", cascade = CascadeType.ALL, orphanRemoval = true)
    private List<MaterialImport> materialImports = new ArrayList<>();

    // ==================== 汇总字段 ====================

    @Column(name = "material_count")
    private Integer materialCount;

    @Column(name = "total_import_qty", precision = 20, scale = 4)
    private BigDecimal totalImportQty;

    @Column(name = "total_amount", precision = 20, scale = 4)
    private BigDecimal totalAmount;

    // ==================== 业务方法 ====================

    // 规则：仅草稿可提交
    public void submit() {
        AssertionUtils.must(this.status == MaterialImportOrderStatus.DRAFT, "仅草稿可提交");
        this.status = MaterialImportOrderStatus.SUBMITTED;
    }

    // 规则：仅已提交可完成
    public void complete() {
        AssertionUtils.must(this.status == MaterialImportOrderStatus.SUBMITTED, "仅已提交可完成");
        this.status = MaterialImportOrderStatus.COMPLETED;
    }

    // 规则：已提交可撤销到草稿，已完成可撤销到已提交
    public void revoke() {
        if (this.status == MaterialImportOrderStatus.SUBMITTED) {
            this.status = MaterialImportOrderStatus.DRAFT;
        } else if (this.status == MaterialImportOrderStatus.COMPLETED) {
            this.status = MaterialImportOrderStatus.SUBMITTED;
        } else {
            AssertionUtils.must(false, "只有已提交或已完成可撤销");
        }
    }

    public boolean canDelete() {
        return this.status == MaterialImportOrderStatus.DRAFT;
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

    // ==================== 汇总计算 ====================

    public void calculateSummary() {
        if (materialImports == null || materialImports.isEmpty()) {
            this.materialCount = 0;
            this.totalImportQty = BigDecimal.ZERO;
            this.totalAmount = BigDecimal.ZERO;
            return;
        }

        this.materialCount = materialImports.size();
        
        this.totalImportQty = materialImports.stream()
            .map(MaterialImport::getImportQty)
            .filter(qty -> qty != null)
            .reduce(BigDecimal.ZERO, BigDecimal::add);
        
        this.totalAmount = materialImports.stream()
            .map(MaterialImport::getTotalAmount)
            .filter(amt -> amt != null)
            .reduce(BigDecimal.ZERO, BigDecimal::add);
    }
}