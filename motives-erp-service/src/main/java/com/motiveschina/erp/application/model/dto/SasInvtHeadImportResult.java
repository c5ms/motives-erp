package com.motiveschina.erp.application.model.dto;

import io.swagger.v3.oas.annotations.media.Schema;
import lombok.AllArgsConstructor;
import lombok.Data;
import lombok.NoArgsConstructor;

import java.io.Serializable;

/**
 * 核注清单导入结果（支持 Excel / PDF）
 */
@Data
@NoArgsConstructor
@AllArgsConstructor
@Schema(description = "核注清单导入结果")
public class SasInvtHeadImportResult implements Serializable {

    @Schema(description = "是否成功")
    private boolean success;

    @Schema(description = "结果消息")
    private String message;

    @Schema(description = "表头主键ID")
    private Long headId;

    @Schema(description = "明细导入条数")
    private int itemCount;

    public static SasInvtHeadImportResult ok(Long headId, int itemCount) {
        SasInvtHeadImportResult r = new SasInvtHeadImportResult();
        r.setSuccess(true);
        r.setMessage("导入成功");
        r.setHeadId(headId);
        r.setItemCount(itemCount);
        return r;
    }

    public static SasInvtHeadImportResult fail(String message) {
        SasInvtHeadImportResult r = new SasInvtHeadImportResult();
        r.setSuccess(false);
        r.setMessage(message);
        return r;
    }
}

