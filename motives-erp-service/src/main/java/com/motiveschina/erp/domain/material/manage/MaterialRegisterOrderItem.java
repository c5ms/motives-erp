package com.motiveschina.erp.domain.material.manage;

import com.motiveschina.erp.domain.shared.constants.DomainConstants;
import com.motiveschina.erp.framework.core.AbstractDomainRoot;
import jakarta.persistence.*;
import lombok.Getter;
import lombok.Setter;
import lombok.experimental.FieldNameConstants;
import org.apache.commons.lang3.StringUtils;
import org.apache.commons.lang3.Strings;

import java.math.BigDecimal;

@Entity
@Table(name = "material_register_order_item")
@Getter
@Setter
@FieldNameConstants
public class MaterialRegisterOrderItem extends AbstractDomainRoot {

    @ManyToOne(fetch = FetchType.LAZY)
    @JoinColumn(name = "order_id")
    private MaterialRegisterOrder order;

    @Column(name = "specification", length = 100)
    private String specification;

    @Column(name = "color", length = 100)
    private String color;

    @Column(name = "color_en", length = 100)
    private String colorEn;

    @Column(name = "price", precision = DomainConstants.DECIMAL_PRECISION, scale = DomainConstants.DECIMAL_SCALE)
    private BigDecimal price;

    @Column(name = "special_price")
    private Boolean specialPrice = false;

    @Column(name = "exclusive_price")
    private Boolean exclusivePrice = false;

    @Column(name = "internal_article", length = 100)
    private String internalArticle;

    @Column(name = "material_id")
    private Long materialId;

    /** 规格、颜色、单价均填写时视为生效 */
    public boolean isEffective() {
        return StringUtils.isNotBlank(specification)
            &&  StringUtils.isNotBlank(color)
            && price != null;
    }

}
