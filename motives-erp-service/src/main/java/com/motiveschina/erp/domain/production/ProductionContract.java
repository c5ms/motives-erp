package com.motiveschina.erp.domain.production;

import com.motiveschina.erp.domain.common.clause.Clause;
import com.motiveschina.erp.domain.common.company.CompanyProfile;
import com.motiveschina.erp.domain.common.file.SysFile;
import com.motiveschina.erp.domain.production.ProductionOrderStatus;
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

/**
 * 加工合同
 * <p>
 * 加工单的合同信息，包含合同文件、条款、签约地点等。
 */
@Entity
@Table(name = "production_contract")
@Getter
@Setter
@FieldNameConstants
public class ProductionContract extends AbstractDomainRoot {
    public static final ErrorCode INVALID_STATUS = SimpleErrorCode.of("INVALID_STATUS", "加工合同状态无效");

    /**
     * 加工单
     */
    @OneToOne(fetch = FetchType.LAZY)
    @JoinColumn(name = "production_order_id", nullable = false, unique = true)
    private ProductionOrder productionOrder;

    /**
     * 合同编号
     */
    @Convert(converter = NoJpaConverter.class)
    @Column(name = "no", unique = true, length = 50)
    private No no;


    /**
     * 合同文件
     * <p>
     * 系统文件，存储加工合同文档。
     */
    @ManyToOne(fetch = FetchType.LAZY)
    @JoinColumn(name = "contract_file_id")
    private SysFile contractFile;

    /**
     * 合同状态
     */
    @Enumerated(EnumType.STRING)
    @Column(name = "status", nullable = false, length = 20)
    private ProductionContractStatus status = ProductionContractStatus.PENDING;

    /**
     * 合同单价
     * <p>
     * 每件成衣的加工单价。
     */
    @Column(name = "unit_price", nullable = false, precision = DomainConstants.DECIMAL_PRECISION, scale = DomainConstants.DECIMAL_SCALE)
    private BigDecimal unitPrice = BigDecimal.ZERO;

    /**
     * 合同总价
     * <p>
     * 根据加工单价和加工数量汇总计算的总价。
     */
    @Column(name = "total_amount", nullable = false, precision = DomainConstants.DECIMAL_PRECISION, scale = DomainConstants.DECIMAL_SCALE)
    private BigDecimal totalAmount = BigDecimal.ZERO;

    /**
     * 我方公司抬头
     */
    @ManyToOne(fetch = FetchType.LAZY)
    @JoinColumn(name = "company_profile_id")
    private CompanyProfile companyProfile;

    /**
     * 合同条款
     */
    @ManyToOne(fetch = FetchType.LAZY)
    @JoinColumn(name = "clause_id")
    private Clause clause;

    /**
     * 合同条款内容
     */
    @Lob
    @Column(name = "clause_content")
    private String clauseContent;

    /**
     * 签约地点
     */
    @Column(name = "signing_place", length = 50)
    private String signingPlace;

    /**
     * 提交加工合同
     * <p>
     * 将草稿状态的加工合同提交，提交后生效。
     */
    public void submit() {
        AssertionUtils.must(this.status == ProductionContractStatus.DRAFT, INVALID_STATUS);
        AssertionUtils.must(this.productionOrder != null && this.productionOrder.getStatus() == ProductionOrderStatus.EFFECTIVE, INVALID_STATUS.message("只有生效的加工单才能提交合同"));
        this.status = ProductionContractStatus.EFFECTIVE;
    }

    /**
     * 撤销加工合同
     * <p>
     * 将已生效的加工合同撤销回草稿状态。
     */
    public void revoke() {
        AssertionUtils.must(this.status == ProductionContractStatus.EFFECTIVE, INVALID_STATUS);
        this.status = ProductionContractStatus.DRAFT;
    }

    /**
     * 判断是否未作合同
     */
    public boolean isPending() {
        return this.status == ProductionContractStatus.PENDING;
    }

    /**
     * 判断合同是否可以生成合同文件
     * <p>
     * 合同需要满足以下条件才能生成文件：
     * 1. 加工单必须有客户和加工厂
     * 2. 合同必须有公司抬头
     * 3. 合同必须有条款内容
     *
     * @return true 表示可以生成合同文件，false 表示不能生成
     */
    public boolean canGenerate() {
        if (this.productionOrder == null) {
            return false;
        }
        if (this.productionOrder.getCustomer() == null || this.productionOrder.getFactory() == null) {
            return false;
        }
        if (this.companyProfile == null) {
            return false;
        }
        if (this.clauseContent == null || this.clauseContent.isBlank()) {
            return false;
        }
        return true;
    }

}
