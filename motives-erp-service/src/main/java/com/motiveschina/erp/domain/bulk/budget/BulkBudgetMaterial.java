package com.motiveschina.erp.domain.bulk.budget;

import com.google.common.collect.Lists;
import com.motiveschina.erp.domain.common.material.Material;
import com.motiveschina.erp.domain.common.material.MaterialCategory;
import com.motiveschina.erp.domain.shared.constants.DomainConstants;
import com.motiveschina.erp.framework.core.AbstractDomainRoot;
import com.motiveschina.erp.framework.core.jpa.LongListConverter;
import jakarta.persistence.*;
import lombok.EqualsAndHashCode;
import lombok.Getter;
import lombok.Setter;

import java.math.BigDecimal;
import java.util.List;

@Entity
@Table(name = "bulk_budget_material")
@Getter
@Setter
public class BulkBudgetMaterial extends AbstractDomainRoot {

    @Enumerated(EnumType.STRING)
    @Column(name = "category", nullable = false)
    private MaterialCategory category;

    @ManyToOne(fetch = FetchType.LAZY)
    @JoinColumn(name = "budget_id", nullable = false)
    private BulkBudget budget;

    @Column(name = "style_no")
    private String styleNo;

    @Column(name = "part")
    private String part;

    @ManyToOne(fetch = FetchType.LAZY)
    @JoinColumn(name = "material_id")
    private Material material;

    /**
     * 物料分类
     */
    @Column(name = "type")
    private String type;

    /**
     * 物料描述
     */
    @Column(name = "name", length = 200)
    private String name;

    @Column(name = "remark", length = 500)
    private String remark;

    /**
     * 单耗（每个订单单位需要的物料数量）
     */
    @Column(name = "consumption", precision = DomainConstants.DECIMAL_PRECISION, scale = DomainConstants.DECIMAL_SCALE)
    private BigDecimal consumption;

    /**
     * 损耗(%)
     */
    @Column(name = "loss_rate", precision = 5, scale = 2)
    private BigDecimal lossRate;

    /**
     * 单价（物料的单价，默认从物料获取，可以修改）
     */
    @Column(name = "unit_price", precision = DomainConstants.DECIMAL_PRECISION, scale = DomainConstants.DECIMAL_SCALE)
    private BigDecimal unitPrice;

    /**
     * 适用订单ID列表（JSON格式存储）
     */
    @Convert(converter = LongListConverter.class)
    @Column(name = "order_ids", columnDefinition = "JSON")
    private List<Long> orderIds = Lists.newArrayList();

    /**
     * 预算金额（根据单耗、单价和适用订单数量计算得出）
     */
    @Column(name = "amount", precision = DomainConstants.DECIMAL_PRECISION, scale = DomainConstants.DECIMAL_SCALE)
    private BigDecimal amount = BigDecimal.ZERO;

    public void tidy() {
        // 计算amount：单耗 * 单价 = 件成本
        if (getConsumption() == null || getUnitPrice() == null) {
            setAmount(BigDecimal.ZERO);
        } else {
            // 计算amount（考虑损耗率）
            var consumption = getConsumption();
            setAmount(consumption.multiply(getUnitPrice()));
        }
    }

    /**
     * 构建分组键，用于合并重复的预算物料
     * 根据物料ID、部位和名称进行分组
     */
    public GroupKey buildGroupKey() {
        var materialId = this.material != null ? this.material.getId() : null;
        return new GroupKey(materialId);
    }

    /**
     * 合并另一个预算物料的数据
     * 主要用于合并orderIds，其他字段取最大值或第一个非空值
     */
    public void mergeFrom(BulkBudgetMaterial other) {
        if (other == null) {
            return;
        }

        // 合并orderIds（去重）
        if (other.getOrderIds() != null) {
            for (var orderId : other.getOrderIds()) {
                if (!this.orderIds.contains(orderId)) {
                    this.orderIds.add(orderId);
                }
            }
        }

        // 合并其他字段：取最大值或第一个非空值
        // 单耗：取最大值（因为不同订单明细项可能有不同的单耗）
        if (other.getConsumption() != null) {
            if (this.consumption == null ||
                other.getConsumption().compareTo(this.consumption) > 0) {
                this.consumption = other.getConsumption();
            }
        }

        // 损耗率：取最大值
        if (other.getLossRate() != null) {
            if (this.lossRate == null ||
                other.getLossRate().compareTo(this.lossRate) > 0) {
                this.lossRate = other.getLossRate();
            }
        }

        // 单价：取第一个非空值（通常应该相同）
        if (this.unitPrice == null && other.getUnitPrice() != null) {
            this.unitPrice = other.getUnitPrice();
        }

        // 重新计算amount
        this.tidy();
    }

    @Getter
    @EqualsAndHashCode(of = "value")
    public static class GroupKey {
        private final Long materialId;
        private final String value;

        public GroupKey(Long materialId) {
            this.materialId = materialId;
            this.value = (materialId != null ? materialId.toString() : "null");
        }
    }
}

