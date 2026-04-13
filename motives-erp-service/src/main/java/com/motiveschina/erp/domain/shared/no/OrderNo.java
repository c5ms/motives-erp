package com.motiveschina.erp.domain.shared.no;

import cn.hutool.core.lang.Assert;
import com.fasterxml.jackson.annotation.JsonCreator;
import com.fasterxml.jackson.annotation.JsonValue;
import lombok.Getter;
import org.apache.commons.lang3.StringUtils;

import java.io.Serializable;
import java.time.LocalDate;
import java.time.format.DateTimeFormatter;

// 单据号。格式：业务类型码 + 日期(yyMMdd) + 5位流水号，可选后缀 -子序号。示例：SO25011600001、CGHT25011600001-2
@Getter
public class OrderNo implements Serializable {
    // 日期部分格式
    public static final String DATE_FORMAT = "yyMMdd";

    private final LocalDate date;
    private final String type; // 业务类型码，如 SO、CGHT
    private final long no; // 当日流水号
    private final long sub; // 子序号，0 表示无

    private OrderNo(String type, LocalDate date, long no, long sub) {
        Assert.isTrue(sub >= 0, "Sub sequence number must be non-negative");
        this.type = type;
        this.date = date;
        this.no = no;
        this.sub = sub;
    }

    // 创建单据号，无子序号
    public static OrderNo of(String typeCode, LocalDate date, long no) {
        return new OrderNo(typeCode, date, no, 0);
    }

    // 从字符串解析，支持带 -子序号 的格式
    @JsonCreator
    public static OrderNo parse(String str) {
        Assert.notBlank(str, "Invalid order no, the str is blank : " + str);
        var dashIndex = str.indexOf("-");
        var mainStr = dashIndex > 0 ? str.substring(0, dashIndex) : str;
        var subStr = dashIndex > 0 ? str.substring(dashIndex + 1) : "";
        // 主号结构：类型码 + 6位日期 + 5位流水号
        var dateLen = DATE_FORMAT.length();
        var seqLen = 5;
        Assert.isTrue(mainStr.length() >= dateLen + seqLen, "Invalid order no, the length of main is not enough : " + str);
        var typeCode = mainStr.substring(0, mainStr.length() - dateLen - seqLen);
        var date = LocalDate.parse(mainStr.substring(typeCode.length(), typeCode.length() + dateLen), DateTimeFormatter.ofPattern(DATE_FORMAT));
        var seq = Long.parseLong(mainStr.substring(mainStr.length() - seqLen));
        var subNo = StringUtils.isNotBlank(subStr) ? Long.parseLong(subStr) : 0;
        Assert.isTrue(subNo >= 0, "Invalid order no, sub sequence number must be non-negative : " + str);
        return new OrderNo(typeCode, date, seq, subNo);
    }

    // 生成带子序号的单据号，如 SO25011600001-2
    public OrderNo withSub(long sub) {
        return new OrderNo(type, date, no, sub);
    }

    // 输出完整单据号字符串
    @JsonValue
    @Override
    public String toString() {
        var dateStr = date.format(DateTimeFormatter.ofPattern(DATE_FORMAT));
        var sequenceStr = String.format("%05d", no);
        var main = type + dateStr + sequenceStr;
        return sub == 0 ? main : main + "-" + sub;
    }
}
