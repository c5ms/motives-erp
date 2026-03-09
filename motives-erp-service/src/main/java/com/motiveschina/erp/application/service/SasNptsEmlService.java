package com.motiveschina.erp.application.service;

import com.motiveschina.erp.application.converter.SasNptsEmlConverter;
import com.motiveschina.erp.application.model.dto.SasNptsEmlHeadDto;
import com.motiveschina.erp.application.model.dto.SasNptsEmlImportResult;
import com.motiveschina.erp.application.model.query.SasNptsEmlQuery;
import com.motiveschina.erp.application.service.manager.SasManager;
import com.motiveschina.erp.domain.customs.sas.SasInvtHead;
import com.motiveschina.erp.domain.customs.sas.SasNptsEmlConsume;
import com.motiveschina.erp.domain.customs.sas.SasNptsEmlExg;
import com.motiveschina.erp.domain.customs.sas.SasNptsEmlHead;
import com.motiveschina.erp.domain.customs.sas.SasNptsEmlHeadRepository;
import com.motiveschina.erp.domain.customs.sas.SasNptsEmlHeadStatus;
import com.motiveschina.erp.domain.customs.sas.SasNptsEmlImg;
import com.motiveschina.erp.domain.sys.partner.Factory;
import com.motiveschina.erp.domain.sys.partner.FactoryRepository;
import com.motiveschina.erp.framework.core.Specifications;
import com.motiveschina.erp.framework.utils.ExcelUtils;
import lombok.RequiredArgsConstructor;
import org.apache.commons.io.IOUtils;
import org.apache.commons.lang3.StringUtils;
import org.apache.poi.ss.usermodel.Row;
import org.apache.poi.ss.usermodel.Sheet;
import org.apache.poi.ss.usermodel.Workbook;
import org.apache.poi.ss.usermodel.WorkbookFactory;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.io.ByteArrayInputStream;
import java.io.InputStream;
import java.util.ArrayList;
import java.util.List;
import java.util.Map;
import java.util.Optional;

@Service
@RequiredArgsConstructor
public class SasNptsEmlService {

    private final SasNptsEmlHeadRepository sasNptsEmlHeadRepository;
    private final SasNptsEmlConverter sasNptsEmlConverter;
    private final SasManager sasManager;
    private final FactoryRepository factoryRepository;

    @Transactional(readOnly = true)
    public Page<SasNptsEmlHeadDto> query(SasNptsEmlQuery query, Pageable pageable) {
        var spec = Specifications.query(SasNptsEmlHead.class)
            .and(StringUtils.isNotBlank(query.getSeqNo()), (root, q, cb) ->
                cb.like(root.get(SasNptsEmlHead.Fields.seqNo), "%" + query.getSeqNo().trim() + "%"))
            .and(StringUtils.isNotBlank(query.getEmlNo()), (root, q, cb) ->
                cb.like(root.get(SasNptsEmlHead.Fields.emlNo), "%" + query.getEmlNo().trim() + "%"))
            .and(StringUtils.isNotBlank(query.getBizopEtpsNm()), (root, q, cb) ->
                cb.like(root.get(SasNptsEmlHead.Fields.bizopEtpsNm), "%" + query.getBizopEtpsNm().trim() + "%"))
            .getSpec();
        return sasNptsEmlHeadRepository.findAll(spec, pageable).map(sasNptsEmlConverter::toDto);
    }

    @Transactional(readOnly = true)
    public Optional<SasNptsEmlHeadDto> getById(Long id) {
        return sasNptsEmlHeadRepository.findById(id).map(sasNptsEmlConverter::toDetailDto);
    }

    @Transactional(rollbackFor = Exception.class)
    public SasNptsEmlHeadDto createByFactory(Long factoryId) {
        if (factoryId == null) {
            throw new IllegalArgumentException("加工厂必填");
        }
        Factory factory = factoryRepository.findById(factoryId).orElseThrow(() -> new IllegalArgumentException("加工厂不存在"));
        SasNptsEmlHead head = new SasNptsEmlHead();
        head.setFactory(factory);
        head.setStatus(SasNptsEmlHeadStatus.DRAFT);
        head = sasNptsEmlHeadRepository.save(head);
        return sasNptsEmlConverter.toDetailDto(head);
    }

    @Transactional(rollbackFor = Exception.class)
    public void delete(Long id) {
        if (id == null) return;
        // Head 上已配置 cascade + orphanRemoval，删除表头可级联删除料件/成品/单耗
        sasNptsEmlHeadRepository.deleteById(id);
    }

    /**
     * 从 Excel 导入加贸手册：第 1 个 sheet 表头 → Head，第 2 个 sheet 料件 → Img，第 3 个 sheet 成品 → Exg，第 4 个 sheet 单耗 → Consume，保持关联。
     * Excel 第一行为表头，按表头名称匹配列（支持 .xls / .xlsx）。
     */
    @Transactional(rollbackFor = Exception.class)
    public SasNptsEmlImportResult importExcel(InputStream inputStream, Long headId) {
        try {
            byte[] data = IOUtils.toByteArray(inputStream);
            try (Workbook workbook = WorkbookFactory.create(new ByteArrayInputStream(data))) {
                Sheet headSheet = ExcelUtils.getSheetByName(workbook, "表头");
                if (headSheet == null) headSheet = workbook.getSheetAt(0);
                Map<String, String> headKv = ExcelUtils.buildKeyValueFromSheet(headSheet);
                if (headKv.isEmpty()) {
                    return SasNptsEmlImportResult.fail("表头 sheet 无数据");
                }
                SasNptsEmlHead head;
                boolean overwrite;
                // 如果指定了 headId，则强制在当前手册上覆盖导入
                if (headId != null) {
                    head = sasNptsEmlHeadRepository.findById(headId)
                        .orElseThrow(() -> new IllegalArgumentException("加贸手册不存在"));
                    overwrite = true;
                    fillHeadFromKeyValue(head, headKv);
                } else {
                    // 未指定 headId 时，按手册编号判断是新增还是覆盖
                    String emlNo = ExcelUtils.getValueByKey(headKv, "加工贸易手册编号");
                    SasNptsEmlHead existed = sasNptsEmlHeadRepository.findByEmlNo(emlNo);
                    if (existed != null) {
                        head = existed;
                        overwrite = true;
                        fillHeadFromKeyValue(head, headKv);
                    } else {
                        head = mapHeadFromKeyValue(headKv);
                        overwrite = false;
                    }
                }

                Sheet imgSheet = ExcelUtils.getSheetByName(workbook, "料件");
                if (imgSheet == null) imgSheet = workbook.getSheetAt(1);
                int imgHeaderRow = ExcelUtils.findHeaderRow(imgSheet, 0, "序号", "统一编号", "料号", "商品编码");
                Map<String, Integer> imgHeader = ExcelUtils.buildHeaderMap(imgSheet, imgHeaderRow);
                int imgDataStart = imgHeaderRow + 1;
                List<SasNptsEmlImg> imgs = new ArrayList<>();
                for (int i = imgDataStart; i <= imgSheet.getLastRowNum(); i++) {
                    Row row = imgSheet.getRow(i);
                    if (row == null) continue;
                    if (ExcelUtils.isEmptyRow(row, imgHeader)) continue;
                    SasNptsEmlImg img = mapRowToImg(row, imgHeader);
                    img.setSasNptsEmlHead(head);
                    // 初始化默认值
                    img.setTheorRemainImpQty(img.getDclQty());
                    img.setTheorRemainExpConsumeQty(img.getDclQty());
                    imgs.add(img);
                }

                Sheet exgSheet = ExcelUtils.getSheetByName(workbook, "成品");
                if (exgSheet == null) exgSheet = workbook.getSheetAt(2);
                int exgHeaderRow = ExcelUtils.findHeaderRow(exgSheet, 0, "序号", "统一编号", "料号", "商品编码");
                Map<String, Integer> exgHeader = ExcelUtils.buildHeaderMap(exgSheet, exgHeaderRow);
                int exgDataStart = exgHeaderRow + 1;
                List<SasNptsEmlExg> exgs = new ArrayList<>();
                for (int i = exgDataStart; i <= exgSheet.getLastRowNum(); i++) {
                    Row row = exgSheet.getRow(i);
                    if (row == null) continue;
                    if (ExcelUtils.isEmptyRow(row, exgHeader)) continue;
                    SasNptsEmlExg exg = mapRowToExg(row, exgHeader);
                    exg.setSasNptsEmlHead(head);
                    exg.setTheorRemainExpQty(exg.getDclQty());
                    exgs.add(exg);
                }

                Sheet consumeSheet = ExcelUtils.getSheetByName(workbook, "单损耗");
                if (consumeSheet == null) consumeSheet = workbook.getSheetAt(3);
                int consumeHeaderRow = ExcelUtils.findHeaderRow(consumeSheet, 0, "序号", "成品序号", "料件序号", "成品料号");
                Map<String, Integer> consumeHeader = ExcelUtils.buildHeaderMap(consumeSheet, consumeHeaderRow);
                int consumeDataStart = consumeHeaderRow + 1;
                List<SasNptsEmlConsume> consumes = new ArrayList<>();
                for (int i = consumeDataStart; i <= consumeSheet.getLastRowNum(); i++) {
                    Row row = consumeSheet.getRow(i);
                    if (row == null) continue;
                    if (ExcelUtils.isEmptyRow(row, consumeHeader)) continue;
                    SasNptsEmlConsume consume = mapRowToConsume(row, consumeHeader);
                    consume.setSasNptsEmlHead(head);
                    consume.setSeqNo(head.getSeqNo());
                    consume.setMtpckUcnsQty();
                    consumes.add(consume);
                }

                // 更新表体：新增场景直接 set，覆盖场景在原集合上 clear + addAll，避免替换集合实例触发 orphanRemoval 异常
                if (overwrite) {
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
                } else {
                    head.setSasNptsEmlImgs(imgs);
                    head.setSasNptsEmlExgs(exgs);
                    head.setSasNptsEmlConsumes(consumes);
                }
                head = sasNptsEmlHeadRepository.save(head);

                // 若该手册已关联核注清单，则按新手册数据重新累计所有关联核注清单的用量
                List<SasInvtHead> invtHeads = head.getSasInvtHeads();
                if (invtHeads != null && !invtHeads.isEmpty()) {
                    for (SasInvtHead invtHead : invtHeads) {
                        sasManager.applyUsageFromInvt(invtHead, false);
                    }
                    head = sasNptsEmlHeadRepository.save(head);
                }

                return SasNptsEmlImportResult.ok(head.getId(), imgs.size(), exgs.size(), consumes.size());
            }
        } catch (Exception e) {
            return SasNptsEmlImportResult.fail("导入失败: " + (e.getMessage() != null ? e.getMessage() : e.getClass().getSimpleName()));
        }
    }

    @Transactional(rollbackFor = Exception.class)
    public SasNptsEmlHeadDto submit(Long id, boolean ignoreFactoryMismatch) {
        if (id == null) {
            throw new IllegalArgumentException("ID 不能为空");
        }
        SasNptsEmlHead head = sasNptsEmlHeadRepository.findById(id)
            .orElseThrow(() -> new IllegalArgumentException("加贸手册不存在"));
        if (head.getStatus() == SasNptsEmlHeadStatus.EFFECTIVE) {
            // 已生效直接返回
            return sasNptsEmlConverter.toDetailDto(head);
        }
        if (head.getEmlNo() == null || head.getEmlNo().isBlank()) {
            throw new IllegalStateException("手册编号为空，不能提交");
        }
        head.setStatus(SasNptsEmlHeadStatus.EFFECTIVE);
        head = sasNptsEmlHeadRepository.save(head);
        return sasNptsEmlConverter.toDetailDto(head);
    }

    /** 表头 sheet 整表键值合并为一条 SasNptsEmlHead，兼容海关单一窗口导出字段名 */
    private SasNptsEmlHead mapHeadFromKeyValue(Map<String, String> kv) {
        SasNptsEmlHead h = new SasNptsEmlHead();
        fillHeadFromKeyValue(h, kv);
        return h;
    }

    private void fillHeadFromKeyValue(SasNptsEmlHead h, Map<String, String> kv) {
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

    /** 料件 sheet：序号、统一编号、料号、商品编码、商品名称、规格型号、申报计量单位、法定计量单位、法定第二计量单位、申报单价、币制、申报数量、申报总价、来源标识、原产国(地区)、征免方式、商品属性、修改标志、海关执行标志、备注、主料标志 */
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

    /** 成品 sheet：序号、统一编号、料号、商品编码、商品名称、规格型号、申报计量单位、法定计量单位、法定第二计量单位、申报单价、币制、申报数量、申报总价、原产国(地区)、征免方式、修改标志、单耗质疑标志、商品属性、海关执行标志、磋商标志、备注 */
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

    /** 单损耗 sheet：序号、成品序号、成品料号、成品商品编码、成品商品名称、料件序号、料件料号、料件商品编码、料件商品名称、单耗版本号、净耗、有形损耗率（%）、无形损耗率（%）、单耗申报状态、保税料件比例（%）、修改标志、企业执行标志、备注 */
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
