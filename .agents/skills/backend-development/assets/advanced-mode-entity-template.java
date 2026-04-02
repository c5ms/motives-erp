// 高级模式：实体类模板（主从聚合）
// 参考：MaterialPurchaseContract.java
package com.motiveschina.erp.domain.material.contract;

import com.motiveschina.erp.framework.DomainRoot;
import jakarta.persistence.*;
import lombok.Getter;
import lombok.Setter;

import java.math.BigDecimal;
import java.util.ArrayList;
import java.util.List;

@Entity
@Table(name = "material_purchase_contract")
@Getter
@Setter
public class MaterialPurchaseContract extends AbstractDomainRoot {
    
    @Column(length = 64, unique = true)
    private String no;
    
    @Enumerated(EnumType.STRING)
    @Column(length = 32, nullable = false)
    private MaterialPurchaseContractStatus status = MaterialPurchaseContractStatus.DRAFT;
    
    @Column(length = 20)
    private String currency;
    
    @Column(precision = 18, scale = 2)
    private BigDecimal totalAmount;
    
    @ManyToOne(fetch = FetchType.LAZY)
    @JoinColumn(name = "supplier_id")
    private Supplier supplier;
    
    // 子实体
    @OneToMany(mappedBy = "contract", cascade = CascadeType.ALL, orphanRemoval = true)
    private List<MaterialPurchaseContractItem> items = new ArrayList<>();
    
    // ========== 领域方法 ==========
    
    public void tidy() {
        // 整理子项顺序、计算汇总
        recalculate();
    }
    
    public void addItem(MaterialPurchaseContractItem item) {
        if (!this.items.contains(item)) {
            this.items.add(item);
            item.setContract(this);
        }
    }
    
    public void removeItem(Long itemId) {
        this.items.removeIf(item -> item.hasTheSameId(itemId));
    }
    
    public MaterialPurchaseContractItem findItem(Long itemId) {
        return this.items.stream()
            .filter(item -> item.hasTheSameId(itemId))
            .findFirst()
            .orElse(null);
    }
    
    private void recalculate() {
        // 重新计算总金额等
        this.totalAmount = this.items.stream()
            .map(MaterialPurchaseContractItem::getAmount)
            .reduce(BigDecimal.ZERO, BigDecimal::add);
    }
}
