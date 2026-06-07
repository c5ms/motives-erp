package com.motiveschina.erp.application.model.dto;

import com.motiveschina.erp.application.model.vo.FactoryVo;
import com.motiveschina.erp.domain.shipment.singlewindow.SasNptsEmlHeadStatus;
import io.swagger.v3.oas.annotations.media.Schema;
import lombok.Data;

import java.math.BigDecimal;
import java.time.LocalDate;
import java.time.LocalDateTime;
import java.util.ArrayList;
import java.util.List;

@Data
@Schema(description = "加贸手册表头")
public class SasNptsEmlHeadDto {

    @Schema(description = "ID")
    private Long id;

    @Schema(description = "版本", accessMode = Schema.AccessMode.READ_ONLY)
    private Long version;

    @Schema(description = "创建时间", accessMode = Schema.AccessMode.READ_ONLY)
    private LocalDateTime createAt;

    @Schema(description = "更新时间", accessMode = Schema.AccessMode.READ_ONLY)
    private LocalDateTime updateAt;

    @Schema(description = "加工厂ID")
    private Long factoryId;

    @Schema(description = "加工厂信息", accessMode = Schema.AccessMode.READ_ONLY)
    private FactoryVo factory;

    @Schema(description = "状态")
    private SasNptsEmlHeadStatus status;

    @Schema(description = "预录入统一编号")
    private String seqNo;

    @Schema(description = "手册编号")
    private String emlNo;

    @Schema(description = "手册类型")
    private String emlType;

    @Schema(description = "企业预录入编号")
    private String etpsPreentNo;

    @Schema(description = "申报类型")
    private String dclType;

    @Schema(description = "主管关区")
    private String masterCus;

    @Schema(description = "经营企业社会信用代码")
    private String bizopEtpsSccd;

    @Schema(description = "经营企业编码")
    private String bizopEtpsno;

    @Schema(description = "经营企业名称")
    private String bizopEtpsNm;

    @Schema(description = "收发货企业社会信用代码")
    private String rvsngdEtpsSccd;

    @Schema(description = "收货企业编码")
    private String rcvgdEtpsno;

    @Schema(description = "收发货企业名称")
    private String rcvgdEtpsNm;

    @Schema(description = "收货企业地区")
    private String rcvgdEtpsDt;

    @Schema(description = "申报企业类型")
    private String dclEtpsType;

    @Schema(description = "申报企业社会信用代码")
    private String dclEtpsSccd;

    @Schema(description = "申报企业编码")
    private String dclEtpsno;

    @Schema(description = "申报企业名称")
    private String dclEtpsNm;

    @Schema(description = "申报时间")
    private LocalDate dclTime;

    @Schema(description = "监管方式")
    private String supvMode;

    @Schema(description = "业务批准证编号")
    private String apcretNo;

    @Schema(description = "进口合同号")
    private String impCtrtNo;

    @Schema(description = "出口合同号")
    private String expCtrtNo;

    @Schema(description = "有效期")
    private LocalDate validDate;

    @Schema(description = "征免性质")
    private String reduNatr;

    @Schema(description = "加工种类")
    private String produceType;

    @Schema(description = "进出口岸")
    private String impexpPort;

    @Schema(description = "单耗申报环节")
    private String ucnsDclSeg;

    @Schema(description = "手册用途")
    private String stnderBank;

    @Schema(description = "加工生产能力")
    private BigDecimal productRatio;

    @Schema(description = "进口币制")
    private String impCurr;

    @Schema(description = "出口币制")
    private String expCurr;

    @Schema(description = "申报来源标志")
    private String dclTypeMark;

    @Schema(description = "暂停进出口标记")
    private String pauseImpexpMark;

    @Schema(description = "录入单位名称")
    private String inputEtpsNm;

    @Schema(description = "录入单位统一社会信用代码")
    private String inputEtpsSccd;

    @Schema(description = "录入单位代码")
    private String inputEtpsTypecd;

    @Schema(description = "备注")
    private String rmk;

    @Schema(description = "录入时间")
    private LocalDate inputTime;

    @Schema(description = "联系人")
    private String linkMan;

    @Schema(description = "联系人电话")
    private String linkManTel;

    @Schema(description = "重点标识")
    private String col1;

    @Schema(description = "料件表体", accessMode = Schema.AccessMode.READ_ONLY)
    private List<SasNptsEmlImgDto> sasNptsEmlImgs = new ArrayList<>();

    @Schema(description = "成品表体", accessMode = Schema.AccessMode.READ_ONLY)
    private List<SasNptsEmlExgDto> sasNptsEmlExgs = new ArrayList<>();

    @Schema(description = "单耗表体", accessMode = Schema.AccessMode.READ_ONLY)
    private List<SasNptsEmlConsumeDto> sasNptsEmlConsumes = new ArrayList<>();
}
