package com.motiveschina.erp.domain.order;

import com.motiveschina.erp.domain.common.material.MaterialCategory;
import com.motiveschina.erp.domain.common.partner.Customer;
import com.motiveschina.erp.domain.shared.constants.DomainConstants;
import com.motiveschina.erp.domain.shared.no.No;
import com.motiveschina.erp.domain.shared.no.NoJpaConverter;
import com.motiveschina.erp.framework.core.AbstractDomainRoot;
import com.motiveschina.erp.framework.core.ErrorCode;
import com.motiveschina.erp.framework.core.SimpleErrorCode;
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
    @Column(name = "style_no", nullable = false, length = 50)
    private String styleNo;


    /**
     * 订单状态
     */
    @Enumerated(EnumType.STRING)
    @Column(name = "status", nullable = false, length = 20)
    private BulkBudgetStatus status = BulkBudgetStatus.DRAFT;

    /**
     * 备注
     */
    @Column(name = "remark")
    private String remark;

    /**
     * 相关订单
     */
    @JoinColumn(name = "bulk_budget_id")
    @OneToMany(cascade = {CascadeType.MERGE, CascadeType.PERSIST})
    private List<BulkOrder> orders = new ArrayList<>();

    /**
     * 面料费
     */
    @Column(name = "fabric_fee", precision = DomainConstants.DECIMAL_PRECISION, scale = DomainConstants.DECIMAL_SCALE)
    private java.math.BigDecimal fabricFee;

    /**
     * 辅料费
     */
    @Column(name = "accessory_fee", precision = DomainConstants.DECIMAL_PRECISION, scale = DomainConstants.DECIMAL_SCALE)
    private java.math.BigDecimal accessoryFee;

    /**
     * 详情模式
     */
    @Column(name = "detail_mode", nullable = false)
    private boolean detailMode = false;

    /**
     * 物料清单
     */
    @OneToMany(mappedBy = "budget", cascade = CascadeType.ALL)
    @OrderBy("id")
    private List<BulkBudgetMaterial> materials = new ArrayList<>();

    public Optional<BulkOrder> findOrder(Long bulkOrderId) {
        return orders.stream()
            .filter(order -> Objects.equals(order.getId(), bulkOrderId))
            .findFirst();
    }

    public void submit() {
        for (BulkOrder order : this.getOrders()) {
            if (!order.isBudgetCompleted()) {
                order.submitBudget();
            }
        }
        this.setStatus(BulkBudgetStatus.EFFECTIVE);
    }

    public void calculateFeesFromMaterials() {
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
