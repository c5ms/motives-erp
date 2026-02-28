package com.motiveschina.erp.application.model.command;

import io.swagger.v3.oas.annotations.media.Schema;
import lombok.Data;

@Data
@Schema(description = "保存报关受理文档（箱单/发票/合同/报关单）")
public class CusExpDecSaveDocumentCommand {

    @Schema(description = "HTML 文档内容", requiredMode = Schema.RequiredMode.REQUIRED)
    private String content;
}
