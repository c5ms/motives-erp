package com.motiveschina.erp.application.model.dto;

import io.swagger.v3.oas.annotations.media.Schema;
import lombok.Data;

import java.time.LocalDate;
import java.time.LocalDateTime;
import java.util.ArrayList;
import java.util.List;

@Data
@Schema(description = "核注清单表头")
public class InvtHeadTypeDto {

    @Schema(description = "ID")
    private Long id;

    @Schema(description = "版本", accessMode = Schema.AccessMode.READ_ONLY)
    private Long version;

    @Schema(description = "创建时间", accessMode = Schema.AccessMode.READ_ONLY)
    private LocalDateTime createAt;

    @Schema(description = "更新时间", accessMode = Schema.AccessMode.READ_ONLY)
    private LocalDateTime updateAt;

    @Schema(description = "清单编号")
    private String bondInvtNo;

    @Schema(description = "清单预录入统一编号")
    private String seqNo;

    @Schema(description = "备案编号")
    private String putrecNo;

    @Schema(description = "企业内部清单编号")
    private String etpsInnerInvtNo;

    @Schema(description = "经营企业社会信用代码")
    private String bizopEtpsSccd;

    @Schema(description = "经营企业编号")
    private String bizopEtpsno;

    @Schema(description = "经营企业名称")
    private String bizopEtpsNm;

    @Schema(description = "收货企业编号")
    private String rcvgdEtpsno;

    @Schema(description = "收发货企业社会信用代码")
    private String rvsngdEtpsSccd;

    @Schema(description = "收货企业名称")
    private String rcvgdEtpsNm;

    @Schema(description = "申报企业社会信用代码")
    private String dclEtpsSccd;

    @Schema(description = "申报企业编号")
    private String dclEtpsno;

    @Schema(description = "申报企业名称")
    private String dclEtpsNm;

    @Schema(description = "清单申报时间")
    private String invtDclTime;

    @Schema(description = "报关单申报日期")
    private LocalDate entryDclTime;

    @Schema(description = "对应报关单编号")
    private String entryNo;

    @Schema(description = "关联清单编号")
    private String rltInvtNo;

    @Schema(description = "关联手（账册）备案编号")
    private String rltPutrecNo;

    @Schema(description = "关联报关单编号")
    private String rltEntryNo;

    @Schema(description = "进出境关别")
    private String impexpPort;

    @Schema(description = "申报地关区代码")
    private String dclPlcCus;

    @Schema(description = "进出口标记代码")
    private String impexpMark;

    @Schema(description = "监管方式代码")
    private String supvMode;

    @Schema(description = "运输方式代码")
    private String trspMode;

    @Schema(description = "清单状态")
    private String listStat;

    @Schema(description = "录入单位名称")
    private String inputName;

    @Schema(description = "录入日期")
    private String inputTime;

    @Schema(description = "备注")
    private String rmk;

    @Schema(description = "清单用途")
    private String param1;

    @Schema(description = "核注清单表体列表", accessMode = Schema.AccessMode.READ_ONLY)
    private List<InvtListTypeDto> listItems = new ArrayList<>();
}

