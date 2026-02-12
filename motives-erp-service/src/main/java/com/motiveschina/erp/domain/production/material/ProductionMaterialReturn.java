package com.motiveschina.erp.domain.production.material;

import com.motiveschina.erp.domain.common.material.Material;
import com.motiveschina.erp.domain.common.partner.Customer;
import com.motiveschina.erp.domain.common.partner.Factory;
import com.motiveschina.erp.domain.shared.no.No;
import com.motiveschina.erp.domain.shared.no.NoJpaConverter;
import com.motiveschina.erp.framework.core.AbstractDomainRoot;
import com.motiveschina.erp.framework.utils.AssertionUtils;
import jakarta.persistence.*;
import org.apache.commons.collections4.CollectionUtils;
import lombok.Getter;
import lombok.Setter;
import lombok.experimental.FieldNameConstants;

import java.math.BigDecimal;
import java.util.ArrayList;
import java.util.List;

// 生产和料单，用于生产之后核算余料
@Entity
@Table(name = "production_material_return")
@Getter
@Setter
@FieldNameConstants
public class ProductionMaterialReturn extends AbstractDomainRoot {

    // 和料单号
    @Convert(converter = NoJpaConverter.class)
    @Column(name = "no", unique = true, length = 50)
    private No no;

    // 工厂
    @ManyToOne(fetch = FetchType.LAZY)
    @JoinColumn(name = "factory_id")
    private Factory factory;

    // 客户
    @ManyToOne(fetch = FetchType.LAZY)
    @JoinColumn(name = "customer_id")
    private Customer customer;

    // 大货订单ID
    @Column(name = "bulk_order_id")
    private Long bulkOrderId;

    // 生产排产ID
    @Column(name = "production_schedule_id")
    private Long productionScheduleId;

    // 状态
    @Enumerated(EnumType.STRING)
    @Column(name = "status", length = 20)
    private ProductionMaterialReturnStatus status = ProductionMaterialReturnStatus.PENDING;

    // 和料项目
    @OneToMany(mappedBy = "productionMaterialReturn", cascade = CascadeType.ALL, orphanRemoval = true)
    private List<ProductionMaterialReturnItem> items = new ArrayList<>();

    public ProductionMaterialReturnItem createItem(Long inventoryId,
                                                  Material material,
                                                  BigDecimal receivedQty,
                                                  BigDecimal expectedConsumeQty) {
        var item = new ProductionMaterialReturnItem();
        item.setProductionMaterialReturn(this);
        item.setMaterial( material);
        item.setInventoryId(inventoryId);
        item.setReceivedQty(receivedQty);
        item.setExpectedConsumeQty(expectedConsumeQty);
        this.items.add(item);
        return item;
    }

    /**
     * 提交和料单：校验实际余量后计算实际消耗并置为已完成。
     * 调用方负责按 actualConsumeQty 扣减对应库存。
     */
    public void submit() {
        AssertionUtils.must(this.status == ProductionMaterialReturnStatus.PENDING, "只有待完成状态的和料单可提交");
        AssertionUtils.must(CollectionUtils.isNotEmpty(this.items), "和料单明细不能为空");
        for (ProductionMaterialReturnItem item : this.items) {
            AssertionUtils.must(item.getActualRemainQty() != null, "请填写实际剩余数量");
            var received = item.getReceivedQty() != null ? item.getReceivedQty() : BigDecimal.ZERO;
            var actualRemain = item.getActualRemainQty();
            AssertionUtils.must(actualRemain.compareTo(BigDecimal.ZERO) >= 0 && actualRemain.compareTo(received) <= 0, "实际剩余数量须在 0 与领料数量之间");
            item.tidyActualConsume();
        }
        this.status = ProductionMaterialReturnStatus.COMPLETED;
    }

    public void addItem(ProductionMaterialReturnItem item) {
        this.items.add(item);
        item.setProductionMaterialReturn(this);
        item.tidyActualConsume();
    }
}
