package com.motiveschina.erp.domain.shared.no;

import cn.hutool.core.lang.Assert;
import com.fasterxml.jackson.annotation.JsonCreator;
import com.fasterxml.jackson.annotation.JsonValue;
import lombok.Getter;
import org.apache.commons.lang3.StringUtils;

import java.time.LocalDate;
import java.time.format.DateTimeFormatter;

@Getter
public class No {
    public static final String DATE_FORMAT = "yyMMdd";

    private final NoType type;
    private final LocalDate date;
    private final long no;
    private final long sub;

    private No(NoType type, LocalDate date, long no, long sub) {
        Assert.isTrue(sub >= 0, "Sub sequence number must be non-negative");
        this.type = type;
        this.date = date;
        this.no = no;
        this.sub = sub;
    }

    public static No of(NoType type, LocalDate date, long no) {
        return new No(type, date, no, 0);
    }

    @JsonCreator
    public static No parse(String str) {
        Assert.notBlank(str, "Invalid order no, the str is blank : " + str);
        var dashIndex = str.indexOf("-");
        var mainStr = dashIndex > 0 ? str.substring(0, dashIndex) : str;
        var subStr = dashIndex > 0 ? str.substring(dashIndex + 1) : "";
        var type = getOrderType(mainStr);
        if (null == type) {
            throw new IllegalArgumentException("Invalid order no, no such type : " + str);
        }
        var codeLength = type.getCode().length();
        if (mainStr.length() != codeLength + DATE_FORMAT.length() + 5) {
            throw new IllegalArgumentException("Invalid order no, the length of main is not enough : " + str);
        }
        var date = LocalDate.parse(mainStr.substring(codeLength, codeLength + DATE_FORMAT.length()), DateTimeFormatter.ofPattern(DATE_FORMAT));
        var seq = Long.parseLong(mainStr.substring(codeLength + DATE_FORMAT.length()));
        var subNo = StringUtils.isNotBlank(subStr) ? Long.parseLong(subStr) : 0;
        if (subNo < 0) {
            throw new IllegalArgumentException("Invalid order no, sub sequence number must be non-negative : " + str);
        }
        return new No(type, date, seq, subNo);
    }

    private static NoType getOrderType(String orderNo) {
        NoType type = null;
        for (NoType value : NoType.values()) {
            if (orderNo.startsWith(value.getCode())) {
                type = value;
            }
        }
        return type;
    }

    public No withSub(long sub) {
        return new No(type, date, no, sub);
    }

    @JsonValue
    @Override
    public String toString() {
        String orderTypeCode = type.getCode();
        String dateStr = date.format(DateTimeFormatter.ofPattern(DATE_FORMAT));
        String sequenceStr = String.format("%05d", no);
        var main = orderTypeCode + dateStr + sequenceStr;
        return sub == 0 ? main : main + "-" + sub;
    }
}
