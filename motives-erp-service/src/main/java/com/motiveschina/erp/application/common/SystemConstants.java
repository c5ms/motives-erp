package com.motiveschina.erp.application.common;

import lombok.experimental.UtilityClass;

@UtilityClass
public final class SystemConstants {

    public final static String PRINCIPAL_DING_USER = "DING_USER ";

    public final static String DICTIONARY_CURRENCY = "Currency";
    public final static String DICTIONARY_PAYMENT_METHOD = "PaymentMethod";
    public final static String DICTIONARY_FEE_TYPE = "FeeType";
    public final static String DICTIONARY_INCOTERMS = "Incoterms";
    public final static String DICTIONARY_MATERIAL_UNIT = "MaterialUnit";

    public final static String CACHE_BIZ_DICTIONARY = "CACHE_BIZ_DICTIONARY";

    public final static String CURRENCY_USD = "USD";
    public final static String CURRENCY_CNY = "CNY";

    public static boolean isRmbCurrency(String currency) {
        return CURRENCY_CNY.equals(currency);
    }

    public static boolean isUsdCurrency(String currency) {
        return CURRENCY_USD.equals(currency);
    }

    public final static String FEE_TYPE_CATE_FREIGHT = "运费";
    public final static String FEE_TYPE_CATE_ORIGIN_PORT = "起运港费用";
    public final static String FEE_TYPE_CATE_DEST_PORT = "目的港费用";

}
