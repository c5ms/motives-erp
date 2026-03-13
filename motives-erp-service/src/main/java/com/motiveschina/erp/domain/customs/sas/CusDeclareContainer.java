package com.motiveschina.erp.domain.customs.sas;

import com.motiveschina.erp.framework.core.AbstractDomainRoot;
import jakarta.persistence.Column;
import jakarta.persistence.Entity;
import jakarta.persistence.JoinColumn;
import jakarta.persistence.ManyToOne;
import jakarta.persistence.Table;
import lombok.Getter;
import lombok.Setter;
import lombok.experimental.FieldNameConstants;

import java.math.BigDecimal;

/**
 * 报关单集装箱
 */
@Entity
@Table(name = "cus_declare_container")
@Getter
@Setter
@FieldNameConstants
public class CusDeclareContainer extends AbstractDomainRoot {

    @ManyToOne
    @JoinColumn(name = "head_uuid")
    private CusDeclareHead cusDeclareHead;

    /** 序号 */
    @Column(name = "SEQ_NO")
    private Integer seqNo;

    /** 集装箱号 */
    @Column(name = "CONTAINER_ID", length = 32)
    private String containerId;

    /** 集装箱规格 */
    @Column(name = "CONTAINER_MD", length = 32)
    private String containerMd;

    /** 商品项号 */
    @Column(name = "GOODS_NO", length = 255)
    private String goodsNo;

    /** 拼箱标识 */
    @Column(name = "LCL_FLAG", length = 32)
    private String lclFlag;

    /** 箱货重量 */
    @Column(name = "GOODS_CONTA_WT", precision = 19, scale = 5)
    private BigDecimal goodsContaWt;

    /** 自重 */
    @Column(name = "CONTAINER_WT", precision = 19, scale = 5)
    private BigDecimal containerWt;
}
