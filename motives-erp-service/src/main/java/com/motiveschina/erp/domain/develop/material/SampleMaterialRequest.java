package com.motiveschina.erp.domain.develop.material;

import com.motiveschina.erp.domain.core.constants.DomainConstants;
import com.motiveschina.erp.domain.core.model.MaterialCategory;
import com.motiveschina.erp.domain.core.no.OrderNo;
import com.motiveschina.erp.domain.core.no.OrderNoJpaConverter;
import com.motiveschina.erp.domain.sys.material.Material;
import com.motiveschina.erp.domain.sys.partner.Supplier;
import com.motiveschina.erp.framework.core.AbstractDomainRoot;
import jakarta.persistence.*;
import lombok.Getter;
import lombok.Setter;
import lombok.experimental.FieldNameConstants;

import java.math.BigDecimal;
import java.math.RoundingMode;
import java.time.LocalDate;

/**
 * 样料申请单
 * <p>
 * 用于成衣打样所需物料的申请采购，支持调样和放样两种类型
 * </p>
 *
 * <h3>状态流转</h3>
 * <ul>
 *   <li>DRAFT → PENDING → PURCHASED → RECEIVED → COMPLETED</li>
 *   <li>任意状态可取消</li>
 * </ul>
 *
 * <h3>与BOM联动</h3>
 * <ul>
 *   <li>创建时关联SampleBom</li>
 *   <li>完成后自动更新BOM齐备状态</li>
 * </ul>
 */
@Entity
@Table(name = "sample_material_request")
@Getter
@Setter
@FieldNameConstants
public class SampleMaterialRequest extends AbstractDomainRoot {

    @Convert(converter = OrderNoJpaConverter.class)
    @Column(name = "no", unique = true, length = 50)
    private OrderNo no;

    @Column(name = "sample_order_id")
    private Long sampleOrderId;

    @Column(name = "sample_bom_id")
    private Long sampleBomId;

    @Enumerated(EnumType.STRING)
    @Column(name = "request_type", length = 20)
    private SampleMaterialRequestType requestType;

    @ManyToOne(fetch = FetchType.LAZY)
    @JoinColumn(name = "material_id")
    private Material material;

    @Column(name = "material_name", length = 200)
    private String materialName;

    @Column(name = "material_code", length = 100)
    private String materialCode;

    @Enumerated(EnumType.STRING)
    @Column(name = "category", length = 20)
    private MaterialCategory category;

    @Column(name = "unit", length = 20)
    private String unit;

    @Column(name = "purchase_consumption", precision = DomainConstants.DECIMAL_PRECISION, scale = DomainConstants.DECIMAL_SCALE)
    private BigDecimal purchaseConsumption;

    @Column(name = "demand_qty", precision = DomainConstants.DECIMAL_PRECISION, scale = DomainConstants.DECIMAL_SCALE)
    private BigDecimal demandQty;

    @Column(name = "purchase_qty", precision = DomainConstants.DECIMAL_PRECISION, scale = DomainConstants.DECIMAL_SCALE)
    private BigDecimal purchaseQty;

    @Column(name = "received_qty", precision = DomainConstants.DECIMAL_PRECISION, scale = DomainConstants.DECIMAL_SCALE)
    private BigDecimal receivedQty;

    @ManyToOne(fetch = FetchType.LAZY)
    @JoinColumn(name = "supplier_id")
    private Supplier supplier;

    @Column(name = "unit_price", precision = DomainConstants.DECIMAL_PRECISION, scale = DomainConstants.DECIMAL_SCALE)
    private BigDecimal unitPrice;

    @Column(name = "currency", length = 10)
    private String currency;

    @Column(name = "purchase_amount", precision = DomainConstants.DECIMAL_PRECISION, scale = DomainConstants.DECIMAL_SCALE)
    private BigDecimal purchaseAmount;

    @Column(name = "expected_date")
    private LocalDate expectedDate;

    @Column(name = "purchase_date")
    private LocalDate purchaseDate;

    @Column(name = "received_date")
    private LocalDate receivedDate;

    @Enumerated(EnumType.STRING)
    @Column(name = "purchase_status", length = 20)
    private SampleMaterialPurchaseStatus purchaseStatus = SampleMaterialPurchaseStatus.PENDING_PURCHASE;

    @Enumerated(EnumType.STRING)
    @Column(name = "receive_status", length = 20)
    private SampleMaterialReceiveStatus receiveStatus = SampleMaterialReceiveStatus.PENDING_RECEIVE;

    @Column(name = "remark", length = 500)
    private String remark;

    /**
     * 计算采购金额
     */
    public void calculatePurchaseAmount() {
        if (unitPrice != null && purchaseQty != null) {
            this.purchaseAmount = unitPrice.multiply(purchaseQty)
                .setScale(DomainConstants.DECIMAL_SCALE, RoundingMode.HALF_UP);
        }
    }

    /**
     * 获取物料显示名称
     */
    public String getMaterialDisplayName() {
        if (material != null) {
            return material.getInvoiceName();
        }
        return materialName;
    }

    /**
     * 获取物料显示编码
     */
    public String getMaterialDisplayCode() {
        if (material != null) {
            return material.getCode();
        }
        return materialCode;
    }

    /**
     * 标记已采购
     * 规则：只有待采购状态可标记已采购
     */
    public void markPurchased() {
        if (this.purchaseStatus != SampleMaterialPurchaseStatus.PENDING_PURCHASE) {
            throw new IllegalStateException("只有待采购状态可标记已采购");
        }
        this.purchaseStatus = SampleMaterialPurchaseStatus.PURCHASED;
        this.purchaseDate = LocalDate.now();
    }

    /**
     * 标记已收货
     * 规则：只有待收货状态可标记已收货
     */
    public void markReceived(BigDecimal receivedQty) {
        if (this.receiveStatus != SampleMaterialReceiveStatus.PENDING_RECEIVE) {
            throw new IllegalStateException("只有待收货状态可标记已收货");
        }
        this.receiveStatus = SampleMaterialReceiveStatus.RECEIVED;
        this.receivedQty = receivedQty;
        this.receivedDate = LocalDate.now();
    }

    /**
     * 标记已完成
     * 规则：只有已收货状态可标记已完成
     */
    public void markCompleted() {
        if (this.receiveStatus != SampleMaterialReceiveStatus.RECEIVED) {
            throw new IllegalStateException("只有已收货状态可标记已完成");
        }
        this.receiveStatus = SampleMaterialReceiveStatus.COMPLETED;
    }

    /**
     * 取消采购
     * 规则：只有待采购状态可取消
     */
    public void cancelPurchase() {
        if (this.purchaseStatus != SampleMaterialPurchaseStatus.PENDING_PURCHASE) {
            throw new IllegalStateException("只有待采购状态可取消");
        }
        this.purchaseStatus = SampleMaterialPurchaseStatus.CANCELLED;
    }

    /**
     * 是否已完成
     * 规则：收货状态为已完成时表示整个流程结束
     */
    public boolean isCompleted() {
        return this.receiveStatus == SampleMaterialReceiveStatus.COMPLETED;
    }
}
