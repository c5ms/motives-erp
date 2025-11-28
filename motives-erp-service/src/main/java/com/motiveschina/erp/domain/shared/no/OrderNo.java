package com.motiveschina.erp.domain.shared.no;

import cn.hutool.core.lang.Assert;
import cn.hutool.core.util.StrUtil;
import com.fasterxml.jackson.annotation.JsonCreator;
import com.fasterxml.jackson.annotation.JsonValue;
import lombok.Getter;
import org.apache.commons.lang3.StringUtils;

import java.time.LocalDate;
import java.time.format.DateTimeFormatter;

@Getter
public class OrderNo {
    public static final String DATE_FORMAT = "yyMMdd";

    private final OrderType type;
    private final LocalDate date;
    private final long no;

    private OrderNo(OrderType type, LocalDate date, long no) {
        this.type = type;
        this.date = date;
        this.no = no;
    }

    public static OrderNo of(OrderType type, LocalDate date, long no) {
        return new OrderNo(type, date, no);
    }

    @JsonCreator
    public static OrderNo parse(String orderNo) {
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
        return new OrderNo(type, date, seq);
    }


    @JsonValue
    @Override
    public String toString() {
        String orderTypeCode = type.getCode();
        String dateStr = date.format(DateTimeFormatter.ofPattern(DATE_FORMAT));
        String sequenceStr = String.format("%05d", no);
        return String.join("", orderTypeCode, dateStr, sequenceStr);
    }


    private static OrderType getOrderType(String orderNo) {
        OrderType type = null;
        for (OrderType value : OrderType.values()) {
            if (orderNo.startsWith(value.getCode())) {
                type = value;
            }
        }
        return type;
    }
}
