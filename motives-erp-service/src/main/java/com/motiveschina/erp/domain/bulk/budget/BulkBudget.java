package com.motiveschina.erp.domain.bulk.budget;

import com.motiveschina.erp.domain.bulk.order.BulkOrder;
import com.motiveschina.erp.domain.core.constants.DomainConstants;
import com.motiveschina.erp.domain.core.model.MaterialCategory;
import com.motiveschina.erp.domain.core.no.OrderNo;
import com.motiveschina.erp.domain.core.no.OrderNoJpaConverter;
import com.motiveschina.erp.domain.sys.partner.Customer;
import com.motiveschina.erp.domain.sys.style.Style;
import com.motiveschina.erp.framework.core.AbstractDomainRoot;
import com.motiveschina.erp.framework.utils.AssertionUtils;
import com.motiveschina.erp.framework.utils.AmountUtil;
import jakarta.persistence.*;
import lombok.Getter;
import lombok.Setter;
import lombok.experimental.FieldNameConstants;

import java.math.BigDecimal;
import java.util.ArrayList;
import java.util.List;
import java.util.Optional;

/**
 * 大货预算，用于管理一组订单的预算情况
 */
@Table(name = "bulk_budget")
@Entity
@Getter
@Setter
@FieldNameConstants
public class BulkBudget extends AbstractDomainRoot {

    // 预算编号
    @Convert(converter = OrderNoJpaConverter.class)
    @Column(name = "no", unique = true, length = 50)
    private OrderNo no;

    // 对应客户
    @ManyToOne(fetch = FetchType.LAZY)
    @JoinColumn(name = "customer_id")
    private Customer customer;

    // 款式
    @ManyToOne(fetch = FetchType.LAZY)
    @JoinColumn(name = "style_id")
    private Style style;

    // 预算状态
    @Enumerated(EnumType.STRING)
    @Column(name = "status", length = 20)
    private BulkBudgetStatus status = BulkBudgetStatus.DRAFT;

    // 备注
    @Column(name = "remark")
    private String remark;

    // 面料费
    @Column(name = "fabric_fee", precision = DomainConstants.DECIMAL_PRECISION, scale = DomainConstants.DECIMAL_SCALE)
    private BigDecimal fabricFee;

    // 辅料费
    @Column(name = "accessory_fee", precision = DomainConstants.DECIMAL_PRECISION, scale = DomainConstants.DECIMAL_SCALE)
    private BigDecimal accessoryFee;

    // 汇率
    @Column(name = "exchange_rate", precision = DomainConstants.DECIMAL_PRECISION, scale = DomainConstants.DECIMAL_SCALE)
    private BigDecimal exchangeRate;

    // 税率
    @Column(name = "tax_rate", precision = DomainConstants.DECIMAL_PRECISION, scale = DomainConstants.DECIMAL_SCALE)
    private BigDecimal taxRate;

    // 预算明细列表
    @OneToMany(mappedBy = "budget", cascade = CascadeType.ALL)
    private List<BulkBudgetItem> items = new ArrayList<>();

    // 物料清单
    @OneToMany(mappedBy = "budget", cascade = CascadeType.ALL)
    @OrderBy("id")
    private List<BulkBudgetMaterial> materials = new ArrayList<>();

    public void review() {
        this.setStatus(BulkBudgetStatus.REVIEW);
    }

    public void effective() {
        this.setStatus(BulkBudgetStatus.EFFECTIVE);
    }

    public void refuse() {
        this.setStatus(BulkBudgetStatus.REFUSE);
    }

    public void submit() {
        this.setStatus(BulkBudgetStatus.EFFECTIVE);
    }

    public void revoke() {
        AssertionUtils.must(this.status == BulkBudgetStatus.EFFECTIVE, "只有生效状态可撤销");
        this.setStatus(BulkBudgetStatus.REVOKED);
    }

    public void tidy() {
        this.fabricFee = this.materials.stream()
            .filter(m -> m.getCategory() == MaterialCategory.FABRIC)
            .map(BulkBudgetMaterial::getAmountIncludingTax)
            .map(AmountUtil::roundMoney)
            .reduce(BigDecimal.ZERO, BigDecimal::add);

        this.accessoryFee = this.materials.stream()
            .filter(m -> m.getCategory() == MaterialCategory.ACCESSORY)
            .map(BulkBudgetMaterial::getAmountIncludingTax)
            .map(AmountUtil::roundMoney)
            .reduce(BigDecimal.ZERO, BigDecimal::add);

        for (var item : items) {
            item.setFabricFee(this.fabricFee);
            item.setAccessoryFee(this.accessoryFee);
            item.tidy();
        }

    }

    public Optional<BulkBudgetMaterial> findMaterial(Long materialId) {
        return materials.stream()
            .filter(m -> m.hasTheSameId(materialId))
            .findFirst();
    }

    public Optional<BulkBudgetItem> findItem(Long orderId) {
        return items.stream()
            .filter(m -> m.getBulkOrder().hasTheSameId(orderId))
            .findFirst();
    }

    public BulkBudgetMaterial createNewMaterial() {
        var material = new BulkBudgetMaterial();
        material.setBudget(this);
        materials.add(material);
        return material;
    }

    public BulkBudgetItem createNewItem(BulkOrder order) {
        var item = new BulkBudgetItem();
        item.setBudget(this);
        item.setBulkOrder(order);
        items.add(item);
        return item;
    }
}
