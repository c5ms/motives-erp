package com.motiveschina.erp.domain.production;

import com.motiveschina.erp.domain.common.clause.Clause;
import com.motiveschina.erp.domain.common.file.SysFile;
import com.motiveschina.erp.framework.core.AbstractDomainRoot;
import jakarta.persistence.*;
import lombok.Getter;
import lombok.Setter;
import lombok.experimental.FieldNameConstants;

/**
 * 加工合同
 * <p>
 * 加工单的合同信息，包含合同文件、条款、签约地点等。
 */
@Entity
@Table(name = "production_order_contract")
@Getter
@Setter
@FieldNameConstants
public class ProductionOrderContract extends AbstractDomainRoot {

    /**
     * 加工单
     */
    @OneToOne(fetch = FetchType.LAZY)
    @JoinColumn(name = "production_order_id", nullable = false, unique = true)
    private ProductionOrder productionOrder;

    /**
     * 合同文件
     * <p>
     * 系统文件，存储加工合同文档。
     */
    @ManyToOne(fetch = FetchType.LAZY)
    @JoinColumn(name = "contract_file_id")
    private SysFile contractFile;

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
     * 签约地点
     */
    @Column(name = "signing_place", length = 50)
    private String signingPlace;

    /**
     * 合同状态
     */
    @Enumerated(EnumType.STRING)
    @Column(name = "status", nullable = false, length = 20)
    private ProductionOrderContractStatus status = ProductionOrderContractStatus.DRAFT;

}
