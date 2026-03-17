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
    @Column(name = "seq_no")
    private Integer seqNo;

    /** 商品序号 */
    @Column(name = "goods_no")
    private Integer goodsNo;

    /** 许可证类别代码 */
    @Column(name = "lic_type_code", length = 50)
    private String licTypeCode;

    /** 许可证编号 */
    @Column(name = "licence_no", length = 100)
    private String licenceNo;

    /** 许可证核销明细序号 */
    @Column(name = "lic_wrtof_detail_no", length = 100)
    private String licWrtofDetailNo;

    /** 许可证核销数量 */
    @Column(name = "lic_wrtof_qty", length = 50)
    private String licWrtofQty;

    /** 许可证核销数量单位 */
    @Column(name = "lic_wrtof_qty_unit", length = 20)
    private String licWrtofQtyUnit;
}
