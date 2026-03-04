package com.motiveschina.erp.framework.utils;


import java.util.ArrayList;
import java.util.List;
@Deprecated
public class CustomerCraftBookRule {

    public static List<ExcelSheetContent> PEERLESS_TAGE_RULE(List<ExcelSheetContent> list) {
        List<ExcelSheetContent>  newList = new ArrayList<>();
        if (list != null && !list.isEmpty()) {
            list.forEach(sheetContent -> {
                //有些sheet页 图片解析无意义,过滤(防止sheetName 可能和常量存在前后空格trim一下)
                String sheetName = sheetContent.getSheetName().trim();
                //尺码表太鸡肋了,先排除掉
                if(!sheetName.equals("F21 ALFANI SLIM COAT 2BTN")) {
                    if (sheetName.equals("TAGE")
                        //  || sheetName.equals("F21 ALFANI SLIM COAT 2BTN")
                        || sheetName.equals("FIRST BUTTON POSITION")
                        || sheetName.equals("SEAMS")
                        || sheetName.equals("DIMENSIONS")) {
                        ExcelSheetContent content = new ExcelSheetContent(sheetContent.getSheetName());//和原文件格式一样,未trim
                        content.setTextRows(sheetContent.getTextRows());
                        newList.add(content);
                    }else {
                        newList.add(sheetContent);
                    }
                }
            });
            return newList;
        }
        return list;
    }


}
