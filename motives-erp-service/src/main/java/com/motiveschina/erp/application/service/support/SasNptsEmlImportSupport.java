package com.motiveschina.erp.application.service.support;

import com.motiveschina.erp.application.common.SystemConstants;
import com.motiveschina.erp.application.infra.FileManager;
import com.motiveschina.erp.domain.shipment.singlewindow.SasInvtHeadFileHistory;
import com.motiveschina.erp.domain.shipment.singlewindow.SasNptsEmlConsume;
import com.motiveschina.erp.domain.shipment.singlewindow.SasNptsEmlExg;
import com.motiveschina.erp.domain.shipment.singlewindow.SasNptsEmlHead;
import com.motiveschina.erp.domain.shipment.singlewindow.SasNptsEmlImg;
import com.motiveschina.erp.domain.sys.file.SysFile;
import com.motiveschina.erp.framework.core.BusinessException;
import com.motiveschina.erp.framework.utils.ExcelUtils;
import lombok.RequiredArgsConstructor;
import org.apache.poi.ss.usermodel.Row;
import org.apache.poi.ss.usermodel.Sheet;
import org.apache.poi.ss.usermodel.Workbook;
import org.springframework.stereotype.Component;

import java.io.IOException;
import java.time.LocalDateTime;
import java.time.format.DateTimeFormatter;
import java.util.ArrayList;
import java.util.List;
import java.util.Map;

/**
 * 加贸手册Excel导入支持类。
 *
 * 职责：Excel数据解析和转换，不包含业务校验逻辑。
 *
 * 特点：
 * - 纯技术逻辑：Sheet查找、Row解析、Entity填充
 * - 无业务校验：不判断唯一性、不触发Manager
 * - 只被SasNptsEmlService调用
 */
@Component
@RequiredArgsConstructor
public class SasNptsEmlImportSupport {

    private static final String SHEET_NAME_HEAD = "表头";
    private static final String SHEET_NAME_IMG = "料件";
    private static final String SHEET_NAME_EXG = "成品";
    private static final String SHEET_NAME_CONSUME = "单损耗";

    private static final int SHEET_INDEX_HEAD = 0;
    private static final int SHEET_INDEX_IMG = 1;
    private static final int SHEET_INDEX_EXG = 2;
    private static final int SHEET_INDEX_CONSUME = 3;

    private final FileManager fileManager;

    /**
     * 解析表头sheet，返回KV映射。
     */
    public Map<String, String> parseHeadSheet(Workbook workbook) {
        Sheet headSheet = ExcelUtils.getSheetByName(workbook, SHEET_NAME_HEAD);
        if (headSheet == null) headSheet = workbook.getSheetAt(SHEET_INDEX_HEAD);
        Map<String, String> headKv = ExcelUtils.buildKeyValueFromSheet(headSheet);
        if (headKv.isEmpty()) {
            throw BusinessException.of("表头sheet无数据");
        }
        return headKv;
    }

    /**
     * 填充Head字段（从Excel KV映射）。
     */
    public void fillHeadFromKeyValue(SasNptsEmlHead h, Map<String, String> kv) {
        h.setSeqNo(ExcelUtils.getValueByKey(kv, "预录入统一编号"));
        h.setEmlNo(ExcelUtils.getValueByKey(kv, "加工贸易手册编号"));
        h.setEmlType(ExcelUtils.getValueByKey(kv, "手册类型"));
        h.setEtpsPreentNo(ExcelUtils.getValueByKey(kv, "企业内部编号"));
        h.setDclType(ExcelUtils.getValueByKey(kv, "申报类型"));
        h.setMasterCus(ExcelUtils.getValueByKey(kv, "主管海关"));
        h.setBizopEtpsSccd(ExcelUtils.getValueByKey(kv, "经营单位社会信用代码"));
        h.setBizopEtpsno(ExcelUtils.getValueByKey(kv, "经营单位编码"));
        h.setBizopEtpsNm(ExcelUtils.getValueByKey(kv, "经营单位名称"));
        h.setRvsngdEtpsSccd(ExcelUtils.getValueByKey(kv, "加工单位社会信用代码"));
        h.setRcvgdEtpsno(ExcelUtils.getValueByKey(kv, "加工单位编码"));
        h.setRcvgdEtpsNm(ExcelUtils.getValueByKey(kv, "加工单位名称"));
        h.setRcvgdEtpsDt(ExcelUtils.getValueByKey(kv, "加工企业地区代码"));
        h.setDclEtpsType(ExcelUtils.getValueByKey(kv, "申报企业类型"));
        h.setDclEtpsSccd(ExcelUtils.getValueByKey(kv, "申报单位社会信用代码"));
        h.setDclEtpsno(ExcelUtils.getValueByKey(kv, "申报单位编码"));
        h.setDclEtpsNm(ExcelUtils.getValueByKey(kv, "申报单位名称"));
        String dclTimeStr = ExcelUtils.getValueByKey(kv, "申报日期");
        h.setDclTime(ExcelUtils.parseLocalDate(dclTimeStr));
        h.setSupvMode(ExcelUtils.getValueByKey(kv, "监管方式"));
        h.setApcretNo(ExcelUtils.getValueByKey(kv, "业务批准证编号"));
        h.setImpCtrtNo(ExcelUtils.getValueByKey(kv, "进口合同号"));
        h.setExpCtrtNo(ExcelUtils.getValueByKey(kv, "出口合同号"));
        String validStr = ExcelUtils.getValueByKey(kv, "有效期");
        h.setValidDate(ExcelUtils.parseLocalDate(validStr));
        h.setReduNatr(ExcelUtils.getValueByKey(kv, "征免性质"));
        h.setProduceType(ExcelUtils.getValueByKey(kv, "加工种类"));
        h.setImpexpPort(ExcelUtils.getValueByKey(kv, "进出口岸"));
        h.setUcns_dcl_seg(ExcelUtils.getValueByKey(kv, "单耗申报环节代码"));
        h.setStnderBank(ExcelUtils.getValueByKey(kv, "台账银行代码"));
        String ratioStr = ExcelUtils.getValueByKey(kv, "加工生产能力");
        h.setProductRatio(ExcelUtils.parseBigDecimal(ratioStr));
        h.setImpCurr(ExcelUtils.getValueByKey(kv, "进口币制"));
        h.setExpCurr(ExcelUtils.getValueByKey(kv, "出口币制"));
        h.setPauseImpexpMark(ExcelUtils.getValueByKey(kv, "暂停进出口标记"));
        h.setInputEtpsNm(ExcelUtils.getValueByKey(kv, "录入单位名称"));
        h.setInputEtpsTypecd(ExcelUtils.getValueByKey(kv, "录入单位编码"));
        h.setInputEtpsSccd(ExcelUtils.getValueByKey(kv, "录入单位社会信用代码"));
        h.setRmk(ExcelUtils.getValueByKey(kv, "备注"));
        String inputTimeStr = ExcelUtils.getValueByKey(kv, "录入日期");
        h.setInputTime(ExcelUtils.parseLocalDate(inputTimeStr));
        h.setLinkMan(ExcelUtils.getValueByKey(kv, "企业联系人"));
        h.setLinkManTel(ExcelUtils.getValueByKey(kv, "联系人手机号"));
        h.setCol1(ExcelUtils.getValueByKey(kv, "重点标识"));
    }

    /**
     * 解析料件sheet。
     */
    public List<SasNptsEmlImg> parseImgSheet(Workbook workbook, SasNptsEmlHead head) {
        Sheet sheet = findSheet(workbook, SHEET_NAME_IMG, SHEET_INDEX_IMG);
        int headerRow = ExcelUtils.findHeaderRow(sheet, 0, "序号", "统一编号", "料号", "商品编码");
        Map<String, Integer> headerMap = ExcelUtils.buildHeaderMap(sheet, headerRow);
        List<SasNptsEmlImg> imgs = new ArrayList<>();
        for (int i = headerRow + 1; i <= sheet.getLastRowNum(); i++) {
            Row row = sheet.getRow(i);
            if (row == null || ExcelUtils.isEmptyRow(row, headerMap)) continue;
            SasNptsEmlImg img = mapRowToImg(row, headerMap);
            img.setSasNptsEmlHead(head);
            img.setTheorRemainImpQty(img.getDclQty());
            img.setTheorRemainExpConsumeQty(img.getDclQty());
            imgs.add(img);
        }
        return imgs;
    }

    /**
     * 解析成品sheet。
     */
    public List<SasNptsEmlExg> parseExgSheet(Workbook workbook, SasNptsEmlHead head) {
        Sheet sheet = findSheet(workbook, SHEET_NAME_EXG, SHEET_INDEX_EXG);
        int headerRow = ExcelUtils.findHeaderRow(sheet, 0, "序号", "统一编号", "料号", "商品编码");
        Map<String, Integer> headerMap = ExcelUtils.buildHeaderMap(sheet, headerRow);
        List<SasNptsEmlExg> exgs = new ArrayList<>();
        for (int i = headerRow + 1; i <= sheet.getLastRowNum(); i++) {
            Row row = sheet.getRow(i);
            if (row == null || ExcelUtils.isEmptyRow(row, headerMap)) continue;
            SasNptsEmlExg exg = mapRowToExg(row, headerMap);
            exg.setSasNptsEmlHead(head);
            exg.setTheorRemainExpQty(exg.getDclQty());
            exgs.add(exg);
        }
        return exgs;
    }

    /**
     * 解析单损耗sheet。
     */
    public List<SasNptsEmlConsume> parseConsumeSheet(Workbook workbook, SasNptsEmlHead head) {
        Sheet sheet = findSheet(workbook, SHEET_NAME_CONSUME, SHEET_INDEX_CONSUME);
        int headerRow = ExcelUtils.findHeaderRow(sheet, 0, "序号", "成品序号", "料件序号", "成品料号");
        Map<String, Integer> headerMap = ExcelUtils.buildHeaderMap(sheet, headerRow);
        List<SasNptsEmlConsume> consumes = new ArrayList<>();
        for (int i = headerRow + 1; i <= sheet.getLastRowNum(); i++) {
            Row row = sheet.getRow(i);
            if (row == null || ExcelUtils.isEmptyRow(row, headerMap)) continue;
            SasNptsEmlConsume consume = mapRowToConsume(row, headerMap);
            consume.setSasNptsEmlHead(head);
            consume.setSeqNo(head.getSeqNo());
            consume.setMtpckUcnsQty();
            consumes.add(consume);
        }
        return consumes;
    }

    /**
     * 设置或清空子表数据。
     */
    public void setOrClearChildren(SasNptsEmlHead head,
                                    List<SasNptsEmlImg> imgs,
                                    List<SasNptsEmlExg> exgs,
                                    List<SasNptsEmlConsume> consumes) {
        if (head.getSasNptsEmlImgs() != null) {
            head.getSasNptsEmlImgs().clear();
            head.getSasNptsEmlImgs().addAll(imgs);
        } else {
            head.setSasNptsEmlImgs(imgs);
        }
        if (head.getSasNptsEmlExgs() != null) {
            head.getSasNptsEmlExgs().clear();
            head.getSasNptsEmlExgs().addAll(exgs);
        } else {
            head.setSasNptsEmlExgs(exgs);
        }
        if (head.getSasNptsEmlConsumes() != null) {
            head.getSasNptsEmlConsumes().clear();
            head.getSasNptsEmlConsumes().addAll(consumes);
        } else {
            head.setSasNptsEmlConsumes(consumes);
        }
    }

    /**
     * 保存导入文件历史（创建SysFile和FileHistory，但不保存）。
     *
     * 注意：Repository.save由Service层调用，保持事务控制。
     */
    public void saveEmlImportFile(SasNptsEmlHead head, byte[] data, String originalFileName) {
        if (head == null || head.getId() == null || data == null || data.length == 0) return;
        try {
            var category = SystemConstants.FILE_CATEGORY_CUSTOMS_EML;
            var bizId = head.getId();
            String timestamp = LocalDateTime.now().format(DateTimeFormatter.ofPattern("yyyyMMddHHmmss"));
            String fileName = timestamp + "_" + originalFileName;

            SasInvtHeadFileHistory history = new SasInvtHeadFileHistory();
            SysFile sysFile = fileManager.store(category, bizId, fileName, data);
            history.setSysFile(sysFile);
            history.setSasNptsEmlHead(head);
            head.getFileHistorys().add(history);
        } catch (IOException e) {
            throw BusinessException.of("保存导入文件失败", e.getMessage());
        }
    }

    private Sheet findSheet(Workbook workbook, String name, int fallbackIndex) {
        Sheet sheet = ExcelUtils.getSheetByName(workbook, name);
        return sheet != null ? sheet : workbook.getSheetAt(fallbackIndex);
    }

    private SasNptsEmlImg mapRowToImg(Row row, Map<String, Integer> headerMap) {
        SasNptsEmlImg e = new SasNptsEmlImg();
        e.setSeqNo(ExcelUtils.str(row, headerMap, 1, "统一编号"));
        e.setGdsSeqNo(ExcelUtils.intVal(row, headerMap, 0, "序号"));
        e.setGdsMtno(ExcelUtils.str(row, headerMap, 2, "料号"));
        e.setGdeCd(ExcelUtils.str(row, headerMap, 3, "商品编码"));
        e.setGdsNm(ExcelUtils.str(row, headerMap, 4, "商品名称"));
        e.setEndprdGdsSpcfModelDesc(ExcelUtils.str(row, headerMap, 5, "规格型号"));
        e.setDclUnit(ExcelUtils.str(row, headerMap, 6, "申报计量单位"));
        e.setLawfUnit(ExcelUtils.str(row, headerMap, 7, "法定计量单位"));
        e.setSecdLawfUnit(ExcelUtils.str(row, headerMap, 8, "法定第二计量单位"));
        e.setDclUprcAmt(ExcelUtils.dec(row, headerMap, 9, "申报单价"));
        e.setDclCurr(ExcelUtils.str(row, headerMap, 10, "币制"));
        e.setDclQty(ExcelUtils.dec(row, headerMap, 11, "申报数量"));
        e.setDclTotalAmt(ExcelUtils.dec(row, headerMap, 12, "申报总价"));
        e.setSourceMark(ExcelUtils.str(row, headerMap, 13, "来源标识"));
        e.setNatcd(ExcelUtils.str(row, headerMap, 14, "原产国(地区)"));
        e.setLvyrlfMode(ExcelUtils.str(row, headerMap, 15, "征免方式"));
        e.setGdsAtrcd(ExcelUtils.str(row, headerMap, 16, "商品属性"));
        e.setModfMark(ExcelUtils.str(row, headerMap, 17, "修改标志"));
        e.setRmk(ExcelUtils.str(row, headerMap, 19, "备注"));
        e.setAdjmtrMark(ExcelUtils.str(row, headerMap, 20, "主料标志"));
        e.setImpQty(ExcelUtils.dec(row, headerMap, -1, "已进口料件数量", "已进口数量"));
        e.setTheorRemainImpQty(ExcelUtils.dec(row, headerMap, -1, "理论剩余进口料件数量", "理论剩余进口数量"));
        e.setExpConsumeQty(ExcelUtils.dec(row, headerMap, -1, "已出口成品消耗料件数量", "已消耗数量"));
        e.setTheorRemainExpConsumeQty(ExcelUtils.dec(row, headerMap, -1, "理论剩余出口成品可消耗料件数量", "理论剩余可消耗数量"));
        return e;
    }

    private SasNptsEmlExg mapRowToExg(Row row, Map<String, Integer> headerMap) {
        SasNptsEmlExg e = new SasNptsEmlExg();
        e.setSeqNo(ExcelUtils.str(row, headerMap, 1, "统一编号"));
        e.setGdsSeqNo(ExcelUtils.intVal(row, headerMap, 0, "序号"));
        e.setGdsMtno(ExcelUtils.str(row, headerMap, 2, "料号"));
        e.setGdeCd(ExcelUtils.str(row, headerMap, 3, "商品编码"));
        e.setGdsNm(ExcelUtils.str(row, headerMap, 4, "商品名称"));
        e.setEndprdGdsSpcfModelDesc(ExcelUtils.str(row, headerMap, 5, "规格型号"));
        e.setDclUnit(ExcelUtils.str(row, headerMap, 6, "申报计量单位"));
        e.setLawfUnit(ExcelUtils.str(row, headerMap, 7, "法定计量单位"));
        e.setSecdLawfUnit(ExcelUtils.str(row, headerMap, 8, "法定第二计量单位"));
        e.setDclUprcAmt(ExcelUtils.dec(row, headerMap, 9, "申报单价"));
        e.setDclCurr(ExcelUtils.str(row, headerMap, 10, "币制"));
        e.setDclQty(ExcelUtils.dec(row, headerMap, 11, "申报数量"));
        e.setDclTotalAmt(ExcelUtils.dec(row, headerMap, 12, "申报总价"));
        e.setNat(ExcelUtils.str(row, headerMap, 13, "原产国(地区)"));
        e.setLvyrlfMode(ExcelUtils.str(row, headerMap, 14, "征免方式"));
        e.setModfMark(ExcelUtils.str(row, headerMap, 15, "修改标志"));
        e.setGdsAtr(ExcelUtils.str(row, headerMap, 17, "商品属性"));
        e.setRmk(ExcelUtils.str(row, headerMap, 20, "备注"));
        return e;
    }

    private SasNptsEmlConsume mapRowToConsume(Row row, Map<String, Integer> headerMap) {
        SasNptsEmlConsume e = new SasNptsEmlConsume();
        e.setGseqNo(ExcelUtils.intVal(row, headerMap, 0, "序号"));
        e.setEndprdSeqNo(ExcelUtils.intVal(row, headerMap, 1, "成品序号"));
        e.setEndprdGdsMtno(ExcelUtils.str(row, headerMap, 2, "成品料号"));
        e.setEndprdGdeCd(ExcelUtils.str(row, headerMap, 3, "成品商品编码"));
        e.setEndprdGdsNm(ExcelUtils.str(row, headerMap, 4, "成品商品名称"));
        e.setMtpckSeqNo(ExcelUtils.intVal(row, headerMap, 5, "料件序号"));
        e.setMtpckGdsMtno(ExcelUtils.str(row, headerMap, 6, "料件料号"));
        e.setMtpckGdeCd(ExcelUtils.str(row, headerMap, 7, "料件商品编码"));
        e.setMtpckGdsNm(ExcelUtils.str(row, headerMap, 8, "料件商品名称"));
        e.setUcnsVerno(ExcelUtils.str(row, headerMap, 9, "单耗版本号"));
        e.setNetUseupQty(ExcelUtils.dec(row, headerMap, 10, "净耗"));
        e.setTgblLossRate(ExcelUtils.dec(row, headerMap, 11, "有形损耗率（%）"));
        e.setIntgbLossRate(ExcelUtils.dec(row, headerMap, 12, "无形损耗率（%）"));
        e.setUcnsDclStu(ExcelUtils.str(row, headerMap, 13, "单耗申报状态"));
        e.setBondMtpckPrpr(ExcelUtils.dec(row, headerMap, 14, "保税料件比例（%）"));
        e.setModfMark(ExcelUtils.str(row, headerMap, 15, "修改标志"));
        e.setEtpsExeMark(ExcelUtils.str(row, headerMap, 16, "企业执行标志"));
        e.setRmk(ExcelUtils.str(row, headerMap, 17, "备注"));
        return e;
    }

}
