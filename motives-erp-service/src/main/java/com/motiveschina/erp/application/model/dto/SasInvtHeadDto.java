package com.motiveschina.erp.application.model.dto;

import com.motiveschina.erp.domain.shipment.singlewindow.SasInvtHeadImpexpType;
import com.motiveschina.erp.domain.shipment.singlewindow.SasInvtHeadListType;
import io.swagger.v3.oas.annotations.media.Schema;
import lombok.Data;

import java.time.LocalDate;
import java.time.LocalDateTime;
import java.util.ArrayList;
import java.util.List;

@Data
@Schema(description = "核注清单表头")
public class SasInvtHeadDto {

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

    @Schema(description = "清单类型")
    private String invtType;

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

    @Schema(description = "关联报关单境内收发货人社会信用代码")
    private String rltEntryBizopEtpsSccd;

    @Schema(description = "关联报关单境内收发货人编号")
    private String rltEntryBizopEtpsno;

    @Schema(description = "关联报关单境内收发货人名称")
    private String rltEntryBizopEtpsNm;

    @Schema(description = "关联报关单生产销售(消费)使用单位社会统一信用代码")
    private String rltEntryRvsngdEtpsSccd;

    @Schema(description = "关联报关单生产销售(消费)使用单位编码")
    private String rltEntryRcvgdEtpsno;

    @Schema(description = "关联报关单生产销售(消费)使用单位名称")
    private String rltEntryRcvgdEtpsNm;

    @Schema(description = "关联报关单申报单位社会统一信用代码")
    private String rltEntryDclEtpsSccd;

    @Schema(description = "关联报关单海关申报单位编码")
    private String rltEntryDclEtpsno;

    @Schema(description = "关联报关单申报单位名称")
    private String rltEntryDclEtpsNm;

    @Schema(description = "进出境关别")
    private String impexpPort;

    @Schema(description = "申报地关区代码/主管海关")
    private String dclPlcCus;

    @Schema(description = "进出口标记代码", accessMode = Schema.AccessMode.READ_ONLY)
    private SasInvtHeadImpexpType impexpMark;

    @Schema(description = "料件成品标记代码", accessMode = Schema.AccessMode.READ_ONLY)
    private SasInvtHeadListType mtpckEndprdMark;

    @Schema(description = "监管方式代码")
    private String supvMode;

    @Schema(description = "运输方式代码")
    private String trspMode;

    @Schema(description = "是否报关标志")
    private String dclcusFlag;

    @Schema(description = "报关类型代码")
    private String dclcusType;

    @Schema(description = "核扣标记代码")
    private String vrfdedMark;

    @Schema(description = "清单进出卡口状态代码")
    private String invtIochkptStu;

    @Schema(description = "预核扣时间")
    private LocalDate prevdTime;

    @Schema(description = "正式核扣时间")
    private LocalDate formalVrfdedTime;

    @Schema(description = "申请表编号")
    private String applyNo;

    @Schema(description = "流转类型")
    private String listType;

    @Schema(description = "录入企业编号")
    private String inputCode;

    @Schema(description = "录入企业社会信用代码")
    private String inputCreditCode;

    @Schema(description = "录入单位名称")
    private String inputName;

    @Schema(description = "申报人IC卡号")
    private String icCardNo;

    @Schema(description = "录入日期")
    private String inputTime;

    @Schema(description = "清单状态")
    private String listStat;

    @Schema(description = "对应报关单申报单位社会统一信用代码")
    private String corrEntryDclEtpsSccd;

    @Schema(description = "对应报关单申报单位代码")
    private String corrEntryDclEtpsNo;

    @Schema(description = "对应报关单申报单位名称")
    private String corrEntryDclEtpsNm;

    @Schema(description = "报关单类型")
    private String decType;

    @Schema(description = "变更次数")
    private Long chgTmsCnt;

    @Schema(description = "起运/运抵国(地区)")
    private String stshipTrsarvNat;

    @Schema(description = "报关状态")
    private String entryStu;

    @Schema(description = "核放单生成标志代码")
    private String passportUsedType;

    @Schema(description = "申报类型")
    private String dclType;

    @Schema(description = "报关单同步修改标志")
    private String needEntryModified;

    @Schema(description = "计征金额")
    private String levyBlAmt;

    @Schema(description = "备注")
    private String rmk;

    @Schema(description = "是否生成报关单")
    private String genDecFlag;

    @Schema(description = "清单用途")
    private String param1;

    @Schema(description = "核注清单表体列表", accessMode = Schema.AccessMode.READ_ONLY)
    private List<SasInvtListDto> listItems = new ArrayList<>();
}

