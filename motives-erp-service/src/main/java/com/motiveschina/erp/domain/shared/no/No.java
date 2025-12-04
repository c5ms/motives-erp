package com.motiveschina.erp.domain.shared.no;

import cn.hutool.core.lang.Assert;
import com.fasterxml.jackson.annotation.JsonCreator;
import com.fasterxml.jackson.annotation.JsonValue;
import lombok.Getter;

import java.time.LocalDate;
import java.time.format.DateTimeFormatter;

/**
 * 表示订单编号的值对象，可以在vo中直接使用。
 */
@Getter
public class No {
    public static final String DATE_FORMAT = "yyMMdd";

    private final NoType type;
    private final LocalDate date;
    private final long no;

    private No(NoType type, LocalDate date, long no) {
        this.type = type;
        this.date = date;
        this.no = no;
    }

    public static No of(NoType type, LocalDate date, long no) {
        return new No(type, date, no);
    }

    @JsonCreator
    public static No parse(String orderNo) {
        if (orderNo.contains("-")) {
            orderNo = orderNo.replaceFirst("-", "");
        }
        Assert.notBlank(orderNo, "Invalid order no, blank");
        var type = getOrderType(orderNo);
        if (null == type) {
            throw new IllegalArgumentException("Invalid order no, no such type");
        }
        var codeLength = type.getCode().length();
        if (orderNo.length() != codeLength + DATE_FORMAT.length() + 5) {
            throw new IllegalArgumentException("Invalid order no, length");
        }
        var date = LocalDate.parse(orderNo.substring(codeLength, codeLength + DATE_FORMAT.length()), DateTimeFormatter.ofPattern(DATE_FORMAT));
        var seq = Integer.parseInt(orderNo.substring(codeLength + DATE_FORMAT.length()));
        return new No(type, date, seq);
    }


    @JsonValue
    @Override
    public String toString() {
        String orderTypeCode = type.getCode();
        String dateStr = date.format(DateTimeFormatter.ofPattern(DATE_FORMAT));
        String sequenceStr = String.format("%05d", no);
        return String.join("", orderTypeCode, dateStr, sequenceStr);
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
}
