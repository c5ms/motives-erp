package com.motiveschina.erp.domain.bulk.vas;

import com.motiveschina.erp.domain.shared.constants.DomainConstants;
import com.motiveschina.erp.domain.sys.material.Material;
import com.motiveschina.erp.framework.core.AbstractDomainRoot;
import jakarta.persistence.*;
import lombok.Getter;
import lombok.Setter;
import lombok.experimental.FieldNameConstants;

import java.math.BigDecimal;

@Entity
@Table(name = "vas_bom_item")
@Getter
@Setter
@FieldNameConstants
public class VasBomItem extends AbstractDomainRoot {

    @ManyToOne(fetch = FetchType.LAZY)
    @JoinColumn(name = "vas_bom_id")
    private VasBom vasBom;

    @Column(name = "sku_code", length = 200)
    private String skuCode;

    @ManyToOne(fetch = FetchType.LAZY)
    @JoinColumn(name = "material_id")
    private Material material;

    @Enumerated(EnumType.STRING)
    @Column(name = "status", length = 20)
    private VasBomItemStatus status = VasBomItemStatus.DRAFT;

    @Column(name = "usage_name", length = 100)
    private String usageName;

    @Column(name = "quantity", precision = DomainConstants.DECIMAL_PRECISION, scale = DomainConstants.DECIMAL_SCALE)
    private BigDecimal quantity = BigDecimal.ZERO;

    @Column(name = "is_purchased", columnDefinition = "boolean default false")
    private Boolean isPurchased = false;

    @Column(name = "remark")
    private String remark;

    /**
     * 根据采购数量更新采购完成状态
     * <p>
     * 当已采购数量 >= 计划数量时，标记为已采购完成
     * </p>
     *
     * @param purchasedQty 已采购数量（按需求比例分配）
     */
    public void updatePurchasedQty(BigDecimal purchasedQty) {
        this.isPurchased = purchasedQty != null
            && purchasedQty.compareTo(this.quantity) >= 0;
    }

    public boolean isConfirmed() {
        return this.status == VasBomItemStatus.CONFIRMED;
    }

    public boolean canConfirm() {
        return this.material != null && this.status != VasBomItemStatus.CONFIRMED;
    }

    public boolean canRevoke() {
        return this.status == VasBomItemStatus.CONFIRMED && !Boolean.TRUE.equals(this.isPurchased);
    }

    public boolean canModify() {
        return !Boolean.TRUE.equals(this.isPurchased) && this.status != VasBomItemStatus.CONFIRMED;
    }

    public boolean canDelete() {
        return !Boolean.TRUE.equals(this.isPurchased) && this.status != VasBomItemStatus.CONFIRMED;
    }

    public void confirm() {
        this.status = VasBomItemStatus.CONFIRMED;
    }

    public void revoke() {
        this.status = VasBomItemStatus.CANCELED;
    }
}