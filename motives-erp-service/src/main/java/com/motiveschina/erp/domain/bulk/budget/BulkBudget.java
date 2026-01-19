package com.motiveschina.erp.domain.bulk.budget;

import com.motiveschina.erp.domain.bulk.order.BulkOrderBudgetStatus;
import com.motiveschina.erp.domain.common.material.MaterialCategory;
import com.motiveschina.erp.domain.common.partner.Customer;
import com.motiveschina.erp.domain.shared.constants.DomainConstants;
import com.motiveschina.erp.domain.shared.no.No;
import com.motiveschina.erp.domain.shared.no.NoJpaConverter;
import com.motiveschina.erp.framework.core.AbstractDomainRoot;
import com.motiveschina.erp.framework.core.ErrorCode;
import com.motiveschina.erp.framework.core.SimpleErrorCode;
import com.motiveschina.erp.framework.utils.AssertionUtils;
import jakarta.persistence.*;
import lombok.Getter;
import lombok.Setter;
import lombok.experimental.FieldNameConstants;

import java.math.BigDecimal;
import java.util.ArrayList;
import java.util.List;
import java.util.Objects;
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

    public static final ErrorCode INVALID_STATUS = SimpleErrorCode.of("INVALID_STATUS", "无效的状态");

    /**
     * 计划编号
     */
    @Convert(converter = NoJpaConverter.class)
    @Column(name = "no", unique = true, length = 50)
    private No no;

    /**
     * 对应客户
     */
    @ManyToOne(fetch = FetchType.LAZY)
    @JoinColumn(name = "customer_id", nullable = false)
    private Customer customer;

    /**
     * 款号
     */
    @Column(name = "style_no", length = 50)
    private String styleNo;

    /**
     * 订单状态
     */
    @Enumerated(EnumType.STRING)
    @Column(name = "status", length = 20)
    private BulkBudgetStatus status = BulkBudgetStatus.DRAFT;

    /**
     * 备注
     */
    @Column(name = "remark")
    private String remark;

    /**
     * 面料费
     */
    @Column(name = "fabric_fee", precision = DomainConstants.DECIMAL_PRECISION, scale = DomainConstants.DECIMAL_SCALE)
    private BigDecimal fabricFee;

    /**
     * 辅料费
     */
    @Column(name = "accessory_fee", precision = DomainConstants.DECIMAL_PRECISION, scale = DomainConstants.DECIMAL_SCALE)
    private BigDecimal accessoryFee;


    @OneToMany(mappedBy = "budget", cascade = CascadeType.ALL)
    private List<BulkBudgetItem> items = new ArrayList<>();

    /**
     * 物料清单
     */
    @OneToMany(mappedBy = "budget", cascade = CascadeType.ALL)
    @OrderBy("id")
    private List<BulkBudgetMaterial> materials = new ArrayList<>();

    public void submit(List<BulkBudgetItem> items) {
        for (BulkBudgetItem item : items) {
            var order = item.getBulkOrder();
            order.setBudgetCost(item.getTotalFee());
            order.setBudgetGp(item.getGp());
            order.setBulkBudgetItemId(item.getId());
            order.setBudgetStatus(BulkOrderBudgetStatus.COMPLETED);
        }
        this.setStatus(BulkBudgetStatus.EFFECTIVE);
    }

    public void revoke(List<BulkBudgetItem> items) {
        AssertionUtils.must(this.status == BulkBudgetStatus.EFFECTIVE, INVALID_STATUS);
        for (BulkBudgetItem item : items) {
            var order = item.getBulkOrder();
            order.setBudgetStatus(BulkOrderBudgetStatus.DRAFT);
        }
        this.setStatus(BulkBudgetStatus.REVOKED);
    }

    public void tidy() {
        {
            var fabricFee = BigDecimal.ZERO;
            var accessoryFee = BigDecimal.ZERO;

            for (BulkBudgetMaterial material : this.getMaterials()) {
                if (material.getAmount() == null) {
                    continue;
                }
                if (material.getCategory() == MaterialCategory.FABRIC) {
                    fabricFee = fabricFee.add(material.getAmount());
                } else if (material.getCategory() == MaterialCategory.ACCESSORY) {
                    accessoryFee = accessoryFee.add(material.getAmount());
                }
            }

            this.setFabricFee(fabricFee);
            this.setAccessoryFee(accessoryFee);
        }


        for (var item : items) {
            var orderId = item.getBulkOrder().getId();
            var fabricFee = materials.stream()
                .filter(m -> m.getMaterial().getCategory() == MaterialCategory.FABRIC)
                .filter(m -> m.getOrderIds().contains(orderId))
                .map(BulkBudgetMaterial::getAmount)
                .reduce(BigDecimal.ZERO, BigDecimal::add);
            var accessoryFee = materials.stream()
                .filter(m -> m.getMaterial().getCategory() == MaterialCategory.ACCESSORY)
                .filter(m -> m.getOrderIds().contains(orderId))
                .map(BulkBudgetMaterial::getAmount)
                .reduce(BigDecimal.ZERO, BigDecimal::add);
            item.setFabricFee(fabricFee);
            item.setAccessoryFee(accessoryFee);
            item.calculate();
        }

    }

    public Optional<BulkBudgetMaterial> findMaterial(Long materialId) {
        return materials.stream()
            .filter(m -> Objects.equals(m.getId(), materialId))
            .findFirst();
    }

    public BulkBudgetMaterial createNewMaterial() {
        var material = new BulkBudgetMaterial();
        material.setBudget(this);
        materials.add(material);
        return material;
    }
}
