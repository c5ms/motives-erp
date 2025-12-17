package com.motiveschina.erp.domain.purchase;

import com.motiveschina.erp.application.service.support.ServiceUtils;
import com.motiveschina.erp.domain.common.clause.Clause;
import com.motiveschina.erp.domain.common.company.CompanyProfile;
import com.motiveschina.erp.domain.common.material.MaterialCategory;
import com.motiveschina.erp.domain.common.partner.Customer;
import com.motiveschina.erp.domain.common.partner.Supplier;
import com.motiveschina.erp.domain.shared.constants.DomainConstants;
import com.motiveschina.erp.domain.shared.no.No;
import com.motiveschina.erp.domain.shared.no.NoJpaConverter;
import com.motiveschina.erp.domain.shared.no.NoType;
import com.motiveschina.erp.framework.core.AbstractDomainRoot;
import com.motiveschina.erp.framework.core.ErrorCode;
import com.motiveschina.erp.framework.core.SimpleErrorCode;
import com.motiveschina.erp.framework.utils.AssertionUtils;
import jakarta.persistence.*;
import lombok.Getter;
import lombok.Setter;
import lombok.experimental.FieldNameConstants;

import java.math.BigDecimal;
import java.time.LocalDate;
import java.util.ArrayList;
import java.util.List;

@Entity
@Table(name = "material_purchase_order")
@Getter
@Setter
@FieldNameConstants
public class MaterialPurchaseOrder extends AbstractDomainRoot {
    public static final ErrorCode INVALID_STATUS = SimpleErrorCode.of("INVALID_STATUS", "采购单状态无效");

    /**
     * 编号
     */
    @Convert(converter = NoJpaConverter.class)
    @Column(name = "no", unique = true, length = 50)
    private No no;

    /**
     * 供应商
     */
    @ManyToOne(fetch = FetchType.LAZY)
    @JoinColumn(name = "supplier_id", nullable = false)
    private Supplier supplier;

    /**
     * 交期
     */
    @Column(name = "delivery_date", nullable = false)
    private LocalDate deliveryDate;

    /**
     * 款号
     */
    @Column(name = "style_no", nullable = false, length = 50)
    private String styleNo;

    /**
     * 客户
     */
    @ManyToOne(fetch = FetchType.LAZY)
    @JoinColumn(name = "customer_id")
    private Customer customer;

    /**
     * 公司抬头
     */
    @ManyToOne(fetch = FetchType.LAZY)
    @JoinColumn(name = "company_profile_id")
    private CompanyProfile companyProfile;

    /**
     * 税率
     */
    @Column(name = "tax_rate", nullable = false, precision = DomainConstants.DECIMAL_PRECISION, scale = DomainConstants.DECIMAL_SCALE)
    private BigDecimal taxRate = BigDecimal.ZERO;

    /**
     * 自定义合同号
     */
    @Column(name = "custom_contract_no", length = 50)
    private String customContractNo;

    /**
     * 币种
     */
    @Column(name = "currency", nullable = false, length = 50)
    private String currency;

    /**
     * 付款方式
     */
    @Column(name = "payment_method", length = 50)
    private String paymentMethod;

    /**
     * 采购类型
     */
    @Enumerated(EnumType.STRING)
    @Column(name = "purchase_type", nullable = false, length = 20)
    private PurchaseType purchaseType;

    /**
     * 物料类型
     */
    @Enumerated(EnumType.STRING)
    @Column(name = "material_category", nullable = false, length = 20)
    private MaterialCategory materialCategory;

    /**
     * 采购需求数量
     */
    @Column(name = "quantity", precision = DomainConstants.DECIMAL_PRECISION, scale = DomainConstants.DECIMAL_SCALE)
    private BigDecimal quantity = BigDecimal.ZERO;

    /**
     * 采购目的
     */
    @Enumerated(EnumType.STRING)
    @Column(name = "purpose", nullable = false, length = 20)
    private PurchasePurpose purpose;

    /**
     * 备注
     */
    @Column(name = "remark", length = 500)
    private String remark;

    /**
     * 签约地点
     */
    @Column(name = "signing_place", length = 50)
    private String signingPlace;

    /**
     * 合同条款
     */

    @ManyToOne(fetch = FetchType.LAZY)
    @JoinColumn(name = "clause_id")
    private Clause clause;

    /**
     * 合同条款内容
     */
    @Column(name = "clause_content", length = 500)
    private String clauseContent;

    /**
     * 状态
     */
    @Enumerated(EnumType.STRING)
    @Column(name = "status", nullable = false, length = 20)
    private MaterialPurchaseOrderStatus status = MaterialPurchaseOrderStatus.DRAFT;
    /**
     * 合同状态
     */
    @Enumerated(EnumType.STRING)
    @Column(name = "contract_status", nullable = false, length = 20)
    private MaterialPurchaseContractStatus contractStatus = MaterialPurchaseContractStatus.DRAFT;


    /**
     * 合同内容
     */
    @Lob
    @Basic(fetch = FetchType.LAZY)
    @Column(name = "contract_content", columnDefinition = "BLOB")
    private byte[] contractContent;

    /**
     * 采购项
     */
    @OneToMany(mappedBy = "materialPurchaseOrder", cascade = CascadeType.ALL, orphanRemoval = true)
    private List<MaterialPurchaseItem> items = new ArrayList<>();

    /**
     * 采购费用
     */
    @Embedded
    private MaterialPurchaseFee materialPurchaseOrderFee = MaterialPurchaseFee.empty();

    public void submit() {
        AssertionUtils.must(this.status == MaterialPurchaseOrderStatus.DRAFT, INVALID_STATUS);
        this.status = MaterialPurchaseOrderStatus.SUBMITTED;
    }

    public void init(){
        this.no = ServiceUtils.nextNo(NoType.PURCHASE_ORDER);
        this.status = MaterialPurchaseOrderStatus.DRAFT;
        this.contractStatus = MaterialPurchaseContractStatus.DRAFT;
    }

}
