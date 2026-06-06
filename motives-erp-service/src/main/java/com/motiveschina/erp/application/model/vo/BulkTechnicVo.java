package com.motiveschina.erp.application.model.vo;

import com.motiveschina.erp.domain.bulk.technic.BulkTechnicStatus;
import com.motiveschina.erp.domain.core.no.OrderNo;
import io.swagger.v3.oas.annotations.media.Schema;
import lombok.Data;

@Data
@Schema(description = "大货工艺书简单信息")
public class BulkTechnicVo {

    @Schema(description = "ID")
    private Long id;

    @Schema(description = "编号")
    private OrderNo no;

    @Schema(description = "款式 ID")
    private Long styleId;

    @Schema(description = "大货款号")
    private String bulkStyleNo;

    @Schema(description = "款名")
    private String styleName;

    @Schema(description = "备注")
    private String remark;

    @Schema(description = "状态")
    private BulkTechnicStatus status;

    @Schema(description = "描述")
    private String description;

    @Schema(description = "文件 ID 列表")
    private java.util.List<Long> files;

}
