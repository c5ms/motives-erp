package com.motiveschina.erp.domain.order;

import com.motiveschina.erp.framework.core.AbstractDomainRoot;
import jakarta.persistence.Entity;
import jakarta.persistence.Table;
import lombok.Getter;
import lombok.Setter;
import lombok.experimental.FieldNameConstants;

@Getter
@Setter
@Entity
@Table(name = "sales_quotation")
@FieldNameConstants
public class SalesQuotation extends AbstractDomainRoot {
    //todo 销售报价 大货订单模型定义好后,在考虑复用，衣厨感觉挺好
}
