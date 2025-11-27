package com.motiveschina.erp.domain.order;

import com.motiveschina.erp.domain.common.partner.Customer;
import com.motiveschina.erp.framework.core.AbstractDomainRoot;
import com.motiveschina.erp.framework.core.ErrorCode;
import com.motiveschina.erp.framework.core.SimpleErrorCode;
import com.motiveschina.erp.framework.core.jpa.StringListConverter;
import jakarta.persistence.*;
import lombok.Getter;
import lombok.Setter;
import lombok.experimental.FieldNameConstants;

import java.time.LocalDate;
import java.util.ArrayList;
import java.util.List;

/**
 * 订单执行计划：用于管理一组大货订单的执行，会为其创建物料清单，预算。
 */
@Table(name = "sales_order_execution")
@Entity
@Getter
@Setter
@FieldNameConstants
public class SalesOrderExecution extends AbstractDomainRoot {

    public static final ErrorCode INVALID_STATUS = SimpleErrorCode.of("INVALID_STATUS", "无效的状态");

    /**
     * 客户信息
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
     * 名称
     */
    @Column(name = "name", length = 50)
    private String name;

    /**
     * 订单状态
     */
    @Enumerated(EnumType.STRING)
    @Column(name = "status", nullable = false, length = 20)
    private SalesOrderExecutionStatus status = SalesOrderExecutionStatus.DRAFT;

    /**
     * 备注
     */
    @Column(name = "remark", nullable = false)
    private String remark;

    /**
     * 尺码组
     */
    @Convert(converter = StringListConverter.class)
    @Column(name = "sizes", columnDefinition = "JSON")
    private List<String> sizes = new ArrayList<>();

    /**
     * 颜色组
     */
    @Convert(converter = StringListConverter.class)
    @Column(name = "colors", columnDefinition = "JSON")
    private List<String> colors = new ArrayList<>();

    /**
     * 物料清单
     */
    @OneToMany(mappedBy = "execution", cascade = CascadeType.ALL)
    @OrderBy("sortNum")
    private List<SalesOrderMaterial> materials= new ArrayList<>();

}
