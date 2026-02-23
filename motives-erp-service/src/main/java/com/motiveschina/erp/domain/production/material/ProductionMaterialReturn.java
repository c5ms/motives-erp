package com.motiveschina.erp.domain.production.material;

import com.motiveschina.erp.domain.shared.no.OrderNo;
import com.motiveschina.erp.domain.shared.no.OrderNoJpaConverter;
import com.motiveschina.erp.domain.sys.partner.Customer;
import com.motiveschina.erp.domain.sys.partner.Factory;
import com.motiveschina.erp.framework.core.AbstractDomainRoot;
import jakarta.persistence.*;
import lombok.Getter;
import lombok.Setter;
import lombok.experimental.FieldNameConstants;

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
    @Convert(converter = OrderNoJpaConverter.class)
    @Column(name = "no", unique = true, length = 50)
    private OrderNo no;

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

    public void addItem(ProductionMaterialReturnItem item) {
        this.items.add(item);
        item.setProductionMaterialReturn(this);
        item.tidy();
    }

}
