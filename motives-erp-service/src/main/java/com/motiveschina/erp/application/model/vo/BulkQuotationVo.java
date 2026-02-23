package com.motiveschina.erp.application.model.vo;

import com.motiveschina.erp.domain.shared.no.OrderNo;
import io.swagger.v3.oas.annotations.media.Schema;
import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Data;
import lombok.NoArgsConstructor;

import java.math.BigDecimal;

@Data
@Builder
@NoArgsConstructor
@AllArgsConstructor
<<<<<<<< HEAD:motives-erp-service/src/main/java/com/motiveschina/erp/application/model/vo/BulkQuotationVo.java
@Schema(description = "大货报价单展示信息")
public class BulkQuotationVo {
========
@Schema(description = "报价项简单信息")
public class BulkQuotationItemVo {
>>>>>>>> origin/master:motives-erp-service/src/main/java/com/motiveschina/erp/application/model/vo/BulkQuotationItemVo.java

    @Schema(description = "ID")
    private Long id;

    @Schema(description = "报价编号")
    private OrderNo no;
<<<<<<<< HEAD:motives-erp-service/src/main/java/com/motiveschina/erp/application/model/vo/BulkQuotationVo.java

    @Schema(description = "款号")
    private String styleNo;

    @Schema(description = "品名")
    private String productName;
========
>>>>>>>> origin/master:motives-erp-service/src/main/java/com/motiveschina/erp/application/model/vo/BulkQuotationItemVo.java

    @Schema(description = "颜色")
    private String color;

    @Schema(description = "数量")
    private Integer qty;

    @Schema(description = "单件成本")
    private BigDecimal unitCost;

    @Schema(description = "单件报价")
    private BigDecimal unitPrice;

    @Schema(description = "GP")
    private BigDecimal gp;

    @Schema(description = "币种")
    private String currency;
}
