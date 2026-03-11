package com.motiveschina.erp.application.service.support;

import com.motiveschina.erp.domain.customs.sas.SasInvtHead;
import com.motiveschina.erp.domain.customs.sas.SasInvtHeadListType;
import com.motiveschina.erp.domain.customs.sas.SasInvtList;
import com.motiveschina.erp.framework.utils.ExcelUtils;
import lombok.extern.slf4j.Slf4j;
import org.apache.poi.ss.usermodel.Cell;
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

        // Row 5 (Index 4)
        head.setSeqNo(ExcelUtils.getCellValueAsString(sheet, 4, 11)); // L5: 预录入统一编号
        head.setBondInvtNo(ExcelUtils.getCellValueAsString(sheet, 4, 30)); // AE5: 清单编号
        head.setPutrecNo(ExcelUtils.getCellValueAsString(sheet, 4, 45)); // AT5: 手(账)册编号
        head.setBizopEtpsno(ExcelUtils.getCellValueAsString(sheet, 4, 65)); // BN5: 经营企业编码

        // Row 6 (Index 5)
        head.setBizopEtpsSccd(ExcelUtils.getCellValueAsString(sheet, 5, 11)); // L6: 经营企业社会信用代码
        head.setBizopEtpsNm(ExcelUtils.getCellValueAsString(sheet, 5, 30)); // AE6: 经营企业名称

        // "加工单位编码" -> rcvgdEtpsno (收货企业编号)
        head.setRcvgdEtpsno(ExcelUtils.getCellValueAsString(sheet, 5, 45)); // AT6: 加工企业编码
        // "加工单位社会信用代码" -> rvsngdEtpsSccd (收发货企业社会信用代码)
        head.setRvsngdEtpsSccd(ExcelUtils.getCellValueAsString(sheet, 5, 65)); // BN6: 加工企业社会信用代码

        // Row 7 (Index 6)
        head.setRcvgdEtpsNm(ExcelUtils.getCellValueAsString(sheet, 6, 11)); // L7: 加工企业名称
        head.setDclEtpsno(ExcelUtils.getCellValueAsString(sheet, 6, 30)); // AE7: 申报单位代码
        head.setDclEtpsSccd(ExcelUtils.getCellValueAsString(sheet, 6, 45)); // AT7: 申报单位社会信用代码
        head.setDclEtpsNm(ExcelUtils.getCellValueAsString(sheet, 6, 65)); // BN7: 申报单位名称

        // Row 9 (Index 8)
        head.setInputTime(ExcelUtils.getCellValueAsString(sheet, 8, 11)); // L9: 录入日期
        head.setInvtDclTime(ExcelUtils.getCellValueAsString(sheet, 8, 30)); // AE9: 清单申报日期

        // AT9: 料件、成品标志 (料件/成品) -> mtpckEndprdMark
        String markStr = ExcelUtils.getCellValueAsString(sheet, 8, 45);
        if ("料件".equals(markStr)) {
            head.setMtpckEndprdMark(SasInvtHeadListType.MATERIAL);
        } else if ("成品".equals(markStr)) {
            head.setMtpckEndprdMark(SasInvtHeadListType.BULK);
        }

        head.setSupvMode(ExcelUtils.getCellValueAsString(sheet, 8, 65)); // BN9: 监管方式

        // Row 10 (Index 9)
        head.setTrspMode(ExcelUtils.getCellValueAsString(sheet, 9, 11)); // L10: 运输方式
        head.setImpexpPort(ExcelUtils.getCellValueAsString(sheet, 9, 30)); // AE10: 进境关别
        head.setDclPlcCus(ExcelUtils.getCellValueAsString(sheet, 9, 45)); // AT10: 主管海关
        head.setStshipTrsarvNat(ExcelUtils.getCellValueAsString(sheet, 9, 65)); // BN10: 启运国(地区)

        // Row 11 (Index 10)
        head.setListType(ExcelUtils.getCellValueAsString(sheet, 10, 11)); // L11: 清单类型
        head.setVrfdedMark(ExcelUtils.getCellValueAsString(sheet, 10, 30)); // AE11: 核扣标志
        head.setInvtIochkptStu(ExcelUtils.getCellValueAsString(sheet, 10, 45)); // AT11: 清单进出卡口状态

        return head;
    }

    private List<SasInvtList> parseList(Sheet sheet) {

        Cell flagCell = ExcelUtils.findCell(sheet, "表体");
        if (null != flagCell) {
            List<List<String>> listRows = ExcelUtils.toRows(sheet, "B19", "CC" + (flagCell.getRowIndex()));
            var header = ExcelUtils.buildHeaderMap(sheet, 18);

        }

        List<SasInvtList> list = new ArrayList<>();
        // Data starts at Row 19 (Index 18 is header, 19 is data)
        int headerRowIndex = 18;
        Map<String, Integer> headerMap = ExcelUtils.buildHeaderMap(sheet, headerRowIndex);

        int rowIndex = 19;
        while (rowIndex <= sheet.getLastRowNum()) {
            Row row = sheet.getRow(rowIndex);
            if (row == null) break;

            // Check if end of list (e.g., empty Seq No)
            Integer seqNo = ExcelUtils.intVal(row, headerMap, 1, "序号");
            if (seqNo == null) {
                // Check if we hit the "报关单草稿" or end of table marker
                // If seqNo is null, it means either empty row or non-numeric value (like "报关单草稿")
                break;
            }

            SasInvtList item = new SasInvtList();

            // Map columns using dynamic headers with fallbacks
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
