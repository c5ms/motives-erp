package com.motiveschina.erp.application.service.support;

import com.motiveschina.erp.domain.shipment.singlewindow.SasInvtHead;
import com.motiveschina.erp.domain.shipment.singlewindow.SasInvtHeadListType;
import com.motiveschina.erp.domain.shipment.singlewindow.SasInvtList;
import com.motiveschina.erp.framework.utils.ExcelUtils;
import lombok.extern.slf4j.Slf4j;
import org.apache.poi.ss.usermodel.Row;
import org.apache.poi.ss.usermodel.Sheet;
import org.apache.poi.ss.usermodel.Workbook;
import org.springframework.stereotype.Component;

import java.io.InputStream;
import java.util.ArrayList;
import java.util.List;
import java.util.Map;

/**
 * 核注清单 Excel 解析器。
 * <p>
 * 解析固定格式的核注清单 Excel 文件。
 */
@Slf4j
@Component
public class SasInvtHeadExcelParser {

    private static final int HEAD_ROW_5 = 4;
    private static final int HEAD_ROW_6 = 5;
    private static final int HEAD_ROW_7 = 6;
    private static final int HEAD_ROW_9 = 8;
    private static final int HEAD_ROW_10 = 9;
    private static final int HEAD_ROW_11 = 10;

    private static final int COL_L = 11;
    private static final int COL_AE = 30;
    private static final int COL_AT = 45;
    private static final int COL_BN = 65;

    public SasInvtHead parse(InputStream inputStream) {
        try (Workbook workbook = ExcelUtils.readWorkbook(inputStream)) {
            Sheet sheet = workbook.getSheetAt(0);
            SasInvtHead head = parseHead(sheet);
            List<SasInvtList> list = parseList(sheet);
            head.setSasInvtLists(list);
            for (SasInvtList item : list) {
                item.setSasInvtHead(head);
                item.setSeqNo(head.getSeqNo());
            }
            return head;
        } catch (Exception e) {
            throw new RuntimeException("解析 Excel 失败: " + e.getMessage(), e);
        }
    }

    private SasInvtHead parseHead(Sheet sheet) {
        SasInvtHead head = new SasInvtHead();

        head.setSeqNo(ExcelUtils.getCellValueAsString(sheet, HEAD_ROW_5, COL_L));
        head.setBondInvtNo(ExcelUtils.getCellValueAsString(sheet, HEAD_ROW_5, COL_AE));
        head.setPutrecNo(ExcelUtils.getCellValueAsString(sheet, HEAD_ROW_5, COL_AT));
        head.setBizopEtpsno(ExcelUtils.getCellValueAsString(sheet, HEAD_ROW_5, COL_BN));

        head.setBizopEtpsSccd(ExcelUtils.getCellValueAsString(sheet, HEAD_ROW_6, COL_L));
        head.setBizopEtpsNm(ExcelUtils.getCellValueAsString(sheet, HEAD_ROW_6, COL_AE));
        head.setRcvgdEtpsno(ExcelUtils.getCellValueAsString(sheet, HEAD_ROW_6, COL_AT));
        head.setRvsngdEtpsSccd(ExcelUtils.getCellValueAsString(sheet, HEAD_ROW_6, COL_BN));

        head.setRcvgdEtpsNm(ExcelUtils.getCellValueAsString(sheet, HEAD_ROW_7, COL_L));
        head.setDclEtpsno(ExcelUtils.getCellValueAsString(sheet, HEAD_ROW_7, COL_AE));
        head.setDclEtpsSccd(ExcelUtils.getCellValueAsString(sheet, HEAD_ROW_7, COL_AT));
        head.setDclEtpsNm(ExcelUtils.getCellValueAsString(sheet, HEAD_ROW_7, COL_BN));

        head.setInputTime(ExcelUtils.getCellValueAsString(sheet, HEAD_ROW_9, COL_L));
        head.setInvtDclTime(ExcelUtils.getCellValueAsString(sheet, HEAD_ROW_9, COL_AE));

        String markStr = ExcelUtils.getCellValueAsString(sheet, HEAD_ROW_9, COL_AT);
        head.setMtpckEndprdMark("料件".equals(markStr) ? SasInvtHeadListType.MATERIAL : SasInvtHeadListType.BULK);

        head.setSupvMode(ExcelUtils.getCellValueAsString(sheet, HEAD_ROW_9, COL_BN));

        head.setTrspMode(ExcelUtils.getCellValueAsString(sheet, HEAD_ROW_10, COL_L));
        head.setImpexpPort(ExcelUtils.getCellValueAsString(sheet, HEAD_ROW_10, COL_AE));
        head.setDclPlcCus(ExcelUtils.getCellValueAsString(sheet, HEAD_ROW_10, COL_AT));
        head.setStshipTrsarvNat(ExcelUtils.getCellValueAsString(sheet, HEAD_ROW_10, COL_BN));

        head.setListType(ExcelUtils.getCellValueAsString(sheet, HEAD_ROW_11, COL_L));
        head.setVrfdedMark(ExcelUtils.getCellValueAsString(sheet, HEAD_ROW_11, COL_AE));
        head.setInvtIochkptStu(ExcelUtils.getCellValueAsString(sheet, HEAD_ROW_11, COL_AT));

        return head;
    }

    private List<SasInvtList> parseList(Sheet sheet) {
        List<SasInvtList> list = new ArrayList<>();
        int headerRowIndex = 18;
        Map<String, Integer> headerMap = ExcelUtils.buildHeaderMap(sheet, headerRowIndex);

        int rowIndex = 19;
        while (rowIndex <= sheet.getLastRowNum()) {
            Row row = sheet.getRow(rowIndex);
            if (row == null) return list;

            Integer seqNo = ExcelUtils.intVal(row, headerMap, 1, "序号");
            if (seqNo == null) return list;

            SasInvtList item = new SasInvtList();
            item.setGdsSeqNo(seqNo);
            item.setEntryGdsSeqNo(ExcelUtils.intVal(row, headerMap, 4, "报关单商品序号"));
            item.setPutrecSeqNo(ExcelUtils.intVal(row, headerMap, 9, "备案序号"));
            item.setGdsMtno(ExcelUtils.str(row, headerMap, 12, "商品料号"));
            item.setGdeCd(ExcelUtils.str(row, headerMap, 15, "商品编码"));
            item.setGdsNm(ExcelUtils.str(row, headerMap, 18, "商品名称"));
            item.setGdsSpcfModelDesc(ExcelUtils.str(row, headerMap, 21, "规格型号"));
            item.setNat(ExcelUtils.str(row, headerMap, 24, "原产国（地区）"));
            item.setDestinationNat(ExcelUtils.str(row, headerMap, 29, "最终目的国(地区)"));
            item.setDclCurr(ExcelUtils.str(row, headerMap, 33, "币制"));
            item.setDclUprcAmt(ExcelUtils.dec(row, headerMap, 36, "申报单价"));
            item.setDclQty(ExcelUtils.dec(row, headerMap, 39, "申报数量"));
            item.setDclUnit(ExcelUtils.str(row, headerMap, 43, "申报计量单位"));
            item.setDclTotalAmt(ExcelUtils.dec(row, headerMap, 47, "申报总价"));
            item.setLawfQty(ExcelUtils.dec(row, headerMap, 51, "法定数量"));
            item.setLawfUnit(ExcelUtils.str(row, headerMap, 55, "法定计量单位"));
            item.setSecdLawfQty(ExcelUtils.dec(row, headerMap, 59, "法定第二数量"));
            item.setSecdLawfUnit(ExcelUtils.str(row, headerMap, 63, "法定第二计量单位"));
            item.setGrossWt(ExcelUtils.dec(row, headerMap, 66, "毛重"));
            item.setNetWt(ExcelUtils.dec(row, headerMap, 68, "净重"));
            item.setLvrylfMode(ExcelUtils.str(row, headerMap, 70, "征免方式"));

            list.add(item);
            rowIndex++;
        }
        return list;
    }
}
