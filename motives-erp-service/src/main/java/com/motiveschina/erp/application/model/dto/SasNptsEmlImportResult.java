package com.motiveschina.erp.application.model.dto;

import io.swagger.v3.oas.annotations.media.Schema;
import lombok.AllArgsConstructor;
import lombok.Data;
import lombok.NoArgsConstructor;

import java.io.Serializable;

/**
 * 加贸手册 Excel 导入结果
 */
@Data
@NoArgsConstructor
@AllArgsConstructor
@Schema(description = "加贸手册Excel导入结果")
public class SasNptsEmlImportResult implements Serializable {

    @Schema(description = "是否成功")
    private boolean success;

    @Schema(description = "结果消息")
    private String message;

    @Schema(description = "表头主键ID")
    private Long headId;

    @Schema(description = "料件导入条数")
    private int imgCount;

    @Schema(description = "成品导入条数")
    private int exgCount;

    @Schema(description = "单耗导入条数")
    private int consumeCount;

    public static SasNptsEmlImportResult ok(Long headId, int imgCount, int exgCount, int consumeCount) {
        SasNptsEmlImportResult r = new SasNptsEmlImportResult();
        r.setSuccess(true);
        r.setMessage("导入成功");
        r.setHeadId(headId);
        r.setImgCount(imgCount);
        r.setExgCount(exgCount);
        r.setConsumeCount(consumeCount);
        return r;
    }

    public static SasNptsEmlImportResult fail(String message) {
        SasNptsEmlImportResult r = new SasNptsEmlImportResult();
        r.setSuccess(false);
        r.setMessage(message);
        return r;
    }
}
