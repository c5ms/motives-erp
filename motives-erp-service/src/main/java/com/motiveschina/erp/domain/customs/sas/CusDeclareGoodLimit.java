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

/**
 * 报关单商品许可证
 */
@Entity
@Table(name = "cus_declare_good_limit")
@Getter
@Setter
@FieldNameConstants
public class CusDeclareGoodLimit extends AbstractDomainRoot {

    @ManyToOne
    @JoinColumn(name = "head_uuid")
    private CusDeclareHead cusDeclareHead;

    /** 序号 */
    @Column(name = "SEQ_NO")
    private Integer seqNo;

    /** 商品序号 */
    @Column(name = "GOODS_NO")
    private Integer goodsNo;

    /** 许可证类别代码 */
    @Column(name = "LIC_TYPE_CODE", length = 50)
    private String licTypeCode;

    /** 许可证编号 */
    @Column(name = "LICENCE_NO", length = 100)
    private String licenceNo;

    /** 许可证核销明细序号 */
    @Column(name = "LIC_WRTOF_DETAIL_NO", length = 100)
    private String licWrtofDetailNo;

    /** 许可证核销数量 */
    @Column(name = "LIC_WRTOF_QTY", length = 50)
    private String licWrtofQty;

    /** 许可证核销数量单位 */
    @Column(name = "LIC_WRTOF_QTY_UNIT", length = 20)
    private String licWrtofQtyUnit;
}
