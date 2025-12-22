package com.motiveschina.erp.domain.plan.material;

import com.motiveschina.erp.domain.common.material.Material;
import com.motiveschina.erp.domain.common.partner.Customer;
import com.motiveschina.erp.domain.plan.materialv2.MaterialQuantity;
import com.motiveschina.erp.domain.shared.spi.MaterialPlanTracking;
import com.motiveschina.erp.framework.core.ErrorCode;
import com.motiveschina.erp.framework.core.SimpleErrorCode;
import com.motiveschina.erp.framework.utils.AssertionUtils;
import jakarta.persistence.*;
import lombok.AccessLevel;
import lombok.Getter;
import lombok.Setter;
import lombok.experimental.FieldNameConstants;
import org.apache.commons.collections4.CollectionUtils;

import java.math.BigDecimal;
import java.util.ArrayList;
import java.util.List;
import java.util.Optional;
import java.util.stream.Collectors;

/**
 * 物料计划
 * <p>
 * 描述了一个订单中某个物料的整体需求情况，明确需的：
 *
 * <li>原因（如大货生产、备料、销售卖料等）</li>
 * <li>物料</li>
 * <li>规格</li>
 * <li>所属订单</li>
 *
 * <p>
 * 包含多个 {@link MaterialRequirement} 表达了这个物料需求的详细信息，每个需求对应订单中的一个订单项
 * </P>
 */
@Entity
@Table(name = "material_plan")
@Getter
@Setter(AccessLevel.PROTECTED)
@FieldNameConstants
public class MaterialPlan implements MaterialPlanTracking {

    public static final ErrorCode NO_SUCH_MATERIAL_PLAN = SimpleErrorCode.of("NO_SUCH_MATERIAL_PLAN", "物料计划不存在");
    public static final ErrorCode ALREADY_COMPLETED = SimpleErrorCode.of("ALREADY_COMPLETED", "物料需求计划已完成，不允许继续执行");


    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;

    // ============================= 物料信息 ==============================

    /**
     * 需求类型
     */
    @Enumerated(EnumType.STRING)
    @Column(name = "type", length = 50)
    private MaterialPlanType type = MaterialPlanType.OTHERS;

    /**
     * 物料
     */
    @ManyToOne(fetch = FetchType.LAZY)
    @JoinColumn(name = "material_id")
    private Material material;

    /**
     * 需求规格
     */
    @Embedded
    private MaterialSpecification specification;

    /**
     * 需求数量
     */
    @Embedded
    private MaterialQuantity quantity = MaterialQuantity.empty();

    /**
     * 状态
     */
    @Enumerated(EnumType.STRING)
    @Column(name = "status", length = 50)
    private MaterialPlanStatus status = MaterialPlanStatus.PENDING;


    // ============================= 销售订单信息 ==============================

    /**
     * 销售订单ID
     */
    @Column(name = "sales_order_id", nullable = false)
    private Long salesOrderId;

    /**
     * 用料（BOM物料）
     */
    @Column(name = "sales_order_material_id", nullable = false)
    private Long salesOrderMaterialId;

    /**
     * 客户
     */
    @ManyToOne(fetch = FetchType.LAZY)
    @JoinColumn(name = "customer_id")
    private Customer customer;

    /**
     * 款号
     */
    @Column(name = "style_no")
    private String styleNo;

    @OneToMany(mappedBy = "plan", cascade = CascadeType.ALL, orphanRemoval = true)
    private List<MaterialRequirement> requirements = new ArrayList<>();

    public static MaterialPlan of(Material material, MaterialSpecification specification) {
        var plan = new MaterialPlan();
        plan.material = material;
        plan.specification = specification;
        plan.status = MaterialPlanStatus.PENDING;
        return plan;
    }

    /**
     * 设置销售订单相关属性，设置后，这个采购任务会被标记为"为销售订单而采购"
     *
     * @param salesOrderId         销售订单ID
     * @param salesOrderMaterialId 用料清单ID
     * @param customer             客户
     * @param styleNo              款号
     * @return this
     */
    public MaterialPlan forSalesOrder(Long salesOrderId, Long salesOrderMaterialId, Customer customer, String styleNo) {
        this.salesOrderId = salesOrderId;
        this.salesOrderMaterialId = salesOrderMaterialId;
        this.customer = customer;
        this.styleNo = styleNo;
        this.type = MaterialPlanType.SALES_ORDER;
        return this;
    }

    public void updateRequirements(List<MaterialRequirement> newRequirements) {
        var protectedRequirements = this.requirements.stream()
            .filter(MaterialRequirement::hasAcquiredAny)
            .collect(Collectors.toMap(MaterialRequirement::key, req -> req));

        var newRequirementsMap = newRequirements.stream()
            .collect(Collectors.toMap(MaterialRequirement::key, req -> req));

        var mergedRequirements = new ArrayList<MaterialRequirement>();

        for (var entry : protectedRequirements.entrySet()) {
            var key = entry.getKey();
            var existingReq = entry.getValue();
            var newReq = newRequirementsMap.get(key);

            if (newReq != null) {
                existingReq.updateFrom(newReq);
            } else {
                existingReq.cancel();
            }
            mergedRequirements.add(existingReq);
        }

        for (var entry : newRequirementsMap.entrySet()) {
            if (!protectedRequirements.containsKey(entry.getKey())) {
                mergedRequirements.add(entry.getValue());
            }
        }

        this.requirements.clear();
        this.requirements.addAll(mergedRequirements);
        this.requirements.forEach(r -> r.setPlan(this));
        this.requirements.forEach(r -> r.setSalesOrderMaterialId(this.salesOrderMaterialId));
        this.tidy();
    }

    public void addFulfillment(Long requirementId, MaterialFulfillment fulfillment) {
        AssertionUtils.mustNot(this.hasAcquiredAll(), ALREADY_COMPLETED);
        var requirement = this.findRequirement(requirementId).orElseThrow(MaterialRequirement.NO_SUCH_MATERIAL_REQUIREMENT::toException);
        requirement.addFulfill(fulfillment);
        this.tidy();
    }



    public void removeFulfillment(Long requirementId,Long purchaseOrderId, Long purchaseItemId, Long purchaseDetailId) {
        AssertionUtils.mustNot(this.hasAcquiredAll(), ALREADY_COMPLETED);
        var requirement = this.findRequirement(requirementId).orElseThrow(MaterialRequirement.NO_SUCH_MATERIAL_REQUIREMENT::toException);
        requirement.removeFulfill(purchaseOrderId, purchaseItemId, purchaseDetailId);
    }

    private void tidy() {
        var activeRequirements = this.requirements.stream()
            .filter(MaterialRequirement::isActive)
            .toList();

        if (CollectionUtils.isEmpty(activeRequirements)) {
            this.quantity = MaterialQuantity.empty();
            this.status = MaterialPlanStatus.COMPLETED;
        }

        var demandQty = activeRequirements.stream().map(MaterialRequirement::getQuantity).map(MaterialQuantity::getDemandQty).reduce(BigDecimal.ZERO, BigDecimal::add);
        var acquiredQty = this.requirements.stream().map(MaterialRequirement::getQuantity).map(MaterialQuantity::getAcquiredQty).reduce(BigDecimal.ZERO, BigDecimal::add);
        var pendingQty = activeRequirements.stream().map(MaterialRequirement::getQuantity).map(MaterialQuantity::getPendingQty).reduce(BigDecimal.ZERO, BigDecimal::add);
        this.quantity = MaterialQuantity.of(demandQty, acquiredQty, pendingQty);

        if (this.hasAcquiredAll()) {
            this.status = MaterialPlanStatus.COMPLETED;
        } else {
            this.status = MaterialPlanStatus.PENDING;
        }
    }

    @Override
    public BigDecimal getDemandQty() {
        return this.quantity.getDemandQty();
    }

    @Override
    public BigDecimal getAcquiredQty() {
        return this.quantity.getAcquiredQty();
    }

    @Override
    public boolean isPendingAny() {
        return this.requirements.stream()
            .filter(MaterialRequirement::isActive)
            .anyMatch(MaterialRequirement::isPendingAny);
    }

    @Override
    public boolean isPendingAll() {
        return !this.quantity.hasAcquiredAny();
    }

    @Override
    public boolean hasAcquiredAll() {
        var activeRequirements = this.requirements.stream()
            .filter(MaterialRequirement::isActive)
            .toList();
        return activeRequirements.stream().allMatch(MaterialRequirement::hasAcquiredAll);
    }

    @Override
    public boolean hasAcquiredAny() {
        return this.quantity.hasAcquiredAny();
    }

    public boolean isEmpty() {
        return CollectionUtils.isEmpty(this.requirements) || null == this.getMaterial();
    }

    private Optional<MaterialRequirement> findRequirement(Long requirementId) {
        return this.requirements.stream().filter(req -> req.getId().equals(requirementId)).findFirst();
    }

}

