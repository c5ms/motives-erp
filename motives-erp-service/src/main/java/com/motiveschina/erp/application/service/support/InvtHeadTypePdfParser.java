package com.motiveschina.erp.application.service.support;

import com.motiveschina.erp.domain.customs.sas.InvtHeadType;
import com.motiveschina.erp.domain.customs.sas.InvtListType;
import org.apache.pdfbox.Loader;
import org.apache.pdfbox.io.RandomAccessRead;
import org.apache.pdfbox.io.RandomAccessReadBuffer;
import org.apache.pdfbox.pdmodel.PDDocument;
import org.apache.pdfbox.text.PDFTextStripper;
import org.springframework.stereotype.Component;

import java.io.IOException;
import java.io.InputStream;
import java.math.BigDecimal;
import java.nio.charset.StandardCharsets;
import java.util.ArrayList;
import java.util.List;
import java.util.regex.Matcher;
import java.util.regex.Pattern;

/**
 * 核注清单 PDF 解析器。
 * <p>
 * 解析思路：
 * 1. 使用 PDFBox 将整份 PDF 提取为文本，按行切分；
 * 2. 通过包含关键字的行解析表头（预录入统一编号、清单编号、经营/申报/录入单位、申报/录入时间等）；
 * 3. 从“商品明细”/列头之后开始按行解析表体，依据 HS 编码和数字列推断商品编码、名称、数量、单价、总价、币制、原产国等；
 * 4. 长规格型号等跨行文本追加到当前明细的规格字段。
 * <p>
 * 目前仅根据 A0127 示例 PDF 的结构做了最小假设，其他版式可能需要后续补充。
 */
@Component
public class InvtHeadTypePdfParser {

    private static final Pattern SEQ_NO_PATTERN = Pattern.compile("预录入统一编号\\s*([0-9A-Z]+)");
    private static final Pattern BOND_INVT_NO_PATTERN = Pattern.compile("清单编号\\s*([0-9A-Z]+)");
    private static final Pattern BIZOP_LINE_PATTERN = Pattern.compile("经营.?单位[代码]*\\s*(\\S+)\\s+.*?社会信用代码\\s*(\\S+)\\s+.*?名称\\s*(\\S+)");
    private static final Pattern DCL_LINE_PATTERN = Pattern.compile("申报.?单位[代码]*\\s*(\\S+)\\s+.*?社会信用代码\\s*(\\S+)\\s+.*?名称\\s*(\\S+)");
    private static final Pattern INPUT_LINE_PATTERN = Pattern.compile("录入单位[代码]*\\s*(\\S+)\\s+.*?社会信用代码\\s*(\\S+)\\s+.*?名称\\s*(\\S+)");
    private static final Pattern DATE_LINE_PATTERN = Pattern.compile("(申报日期|申报时间|清单申报时间)[:：]?\\s*(\\d{8}|\\d{4}-\\d{2}-\\d{2})");
    private static final Pattern INPUT_DATE_PATTERN = Pattern.compile("录入日期[:：]?\\s*(\\d{8}|\\d{4}-\\d{2}-\\d{2})");

    public InvtHeadType parse(InputStream inputStream) {
        try {
            // PDFBox 3.x 不再提供 PDDocument.load(InputStream)，需要先封装为 RandomAccessRead 再用 Loader.loadPDF
            byte[] bytes = inputStream.readAllBytes();
            RandomAccessRead rar = new RandomAccessReadBuffer(bytes);
            try (PDDocument document = Loader.loadPDF(rar)) {
                PDFTextStripper stripper = new PDFTextStripper();
                String text = stripper.getText(document);
                String[] lines = text.split("\\r?\\n");
                List<String> normalized = new ArrayList<>(lines.length);
                for (String line : lines) {
                    if (line == null) continue;
                    String trimmed = line.trim();
                    if (!trimmed.isEmpty()) {
                        normalized.add(trimmed);
                    }
                }
                InvtHeadType head = parseHead(normalized);
                List<InvtListType> items = parseItems(normalized);
                head.setInvtListTypes(items);
                for (InvtListType item : items) {
                    item.setInvtHeadType(head);
                    // 表体与表头统一的预录入编号，便于对账
                    item.setSeqNo(head.getSeqNo());
                }
                return head;
            }
        } catch (IOException e) {
            throw new IllegalStateException("读取 PDF 失败: " + e.getMessage(), e);
        }
    }

    private InvtHeadType parseHead(List<String> lines) {
        InvtHeadType head = new InvtHeadType();
        for (String line : lines) {
            String plain = toPlain(line);

            Matcher seqMatcher = SEQ_NO_PATTERN.matcher(plain);
            if (seqMatcher.find()) {
                head.setSeqNo(seqMatcher.group(1));
            }
            Matcher invtMatcher = BOND_INVT_NO_PATTERN.matcher(plain);
            if (invtMatcher.find()) {
                head.setBondInvtNo(invtMatcher.group(1));
            }

            if (plain.contains("经营单位编码")) {
                String code = findValueAfterLabel(plain, "经营单位编码");
                if (code != null) head.setBizopEtpsno(code);
                String credit = findValueAfterLabel(plain, "经营单位社会信用代码");
                if (credit != null) head.setBizopEtpsSccd(credit);
                String name = findValueAfterLabel(plain, "经营单位名称");
                if (name != null) head.setBizopEtpsNm(name);
                // 企业内部编号
                String inner = findValueAfterLabel(plain, "企业内部编号");
                if (inner != null) head.setEtpsInnerInvtNo(inner);
            }

            if (plain.contains("加工单位编码")) {
                String code = findValueAfterLabel(plain, "加工单位编码");
                if (code != null) head.setRcvgdEtpsno(code);
                String credit = findValueAfterLabel(plain, "加工单位社会信用代码");
                if (credit != null) head.setRvsngdEtpsSccd(credit);
                String name = findValueAfterLabel(plain, "加工单位名称");
                if (name != null) head.setRcvgdEtpsNm(name);
            }

            if (plain.contains("申报单位编码")) {
                String code = findValueAfterLabel(plain, "申报单位编码");
                if (code != null) head.setDclEtpsno(code);
                String credit = findValueAfterLabel(plain, "申报单位社会信用代码");
                if (credit != null) head.setDclEtpsSccd(credit);
                String name = findValueAfterLabel(plain, "申报单位名称");
                if (name != null) head.setDclEtpsNm(name);
            }

            if (plain.contains("录入单位编码")) {
                String code = findValueAfterLabel(plain, "录入单位编码");
                if (code != null) head.setInputCode(code);
                String credit = findValueAfterLabel(plain, "录入单位社会信用代码");
                if (credit != null) head.setInputCreditCode(credit);
                String name = findValueAfterLabel(plain, "录入单位名称");
                if (name != null) head.setInputName(name);
            }

            if (plain.contains("核扣标志")) {
                String v = findValueAfterLabel(plain, "核扣标志");
                if (v != null) head.setVrfdedMark(v);
            }

            if (plain.contains("进境关别")) {
                String v = findValueAfterLabel(plain, "进境关别");
                if (v != null) head.setImpexpPort(v);
                String cus = findValueAfterLabel(plain, "主管海关");
                if (cus != null) head.setDclPlcCus(cus);
                String status = findValueAfterLabel(plain, "清单进出卡口状态");
                if (status != null) head.setInvtIochkptStu(status);
            }

            if (plain.contains("启运国(地区)")) {
                String v = findValueAfterLabel(plain, "启运国(地区)");
                if (v != null) head.setStshipTrsarvNat(v);
            }

            if (plain.contains("料件、成品标志")) {
                String v = findValueAfterLabel(plain, "料件、成品标志");
                if (v != null) head.setMtpckEndprdMark(v);
            }

            if (plain.contains("监管方式")) {
                String v = findValueAfterLabel(plain, "监管方式");
                if (v != null) head.setSupvMode(v);
            }

            if (plain.contains("运输方式")) {
                String v = findValueAfterLabel(plain, "运输方式");
                if (v != null) head.setTrspMode(v);
            }

            if (plain.contains("报关标志")) {
                String v = findValueAfterLabel(plain, "报关标志");
                if (v != null) head.setDclcusFlag(v);
            }

            if (plain.contains("报关类型")) {
                String v = findValueAfterLabel(plain, "报关类型");
                if (v != null) head.setDclcusType(v);
            }

            if (plain.contains("报关单类型")) {
                String v = findValueAfterLabel(plain, "报关单类型");
                if (v != null) head.setDecType(v);
            }

            if (plain.contains("流转类型")) {
                String v = findValueAfterLabel(plain, "流转类型");
                if (v != null) head.setListType(v);
            }

            if (plain.contains("操作员卡号")) {
                String v = findValueAfterLabel(plain, "操作员卡号");
                if (v != null) head.setIcCardNo(v);
            }

            Matcher dclDateMatcher = DATE_LINE_PATTERN.matcher(plain);
            if (dclDateMatcher.find()) {
                head.setInvtDclTime(dclDateMatcher.group(2));
            }

            Matcher inputDateMatcher = INPUT_DATE_PATTERN.matcher(plain);
            if (inputDateMatcher.find()) {
                head.setInputTime(inputDateMatcher.group(1));
            }
        }

        // 额外按整段文本解析部分字段（清单类型、手(账)册编号等）
        String seqNo = head.getSeqNo();
        String bondInvtNo = head.getBondInvtNo();
        for (String line : lines) {
            String plain = toPlain(line);
            if (seqNo == null && plain.contains("预录入统一编号")) {
                String v = findValueAfterLabel(plain, "预录入统一编号");
                if (v != null) {
                    head.setSeqNo(v);
                    seqNo = v;
                }
            }
            if (bondInvtNo == null && plain.contains("清单编号")) {
                String v = findValueAfterLabel(plain, "清单编号");
                if (v != null) {
                    head.setBondInvtNo(v);
                    bondInvtNo = v;
                }
            }
            if (plain.contains("清单类型")) {
                String v = findValueAfterLabel(plain, "清单类型");
                if (v != null) head.setInvtType(v);
            }
            if (plain.contains("手(账)册编号")) {
                String v = findValueAfterLabel(plain, "手(账)册编号");
                if (v != null) {
                    head.setPutrecNo(v);
                    head.setRltPutrecNo(v);
                }
            }
            if (plain.contains("关联清单编号")) {
                String v = findValueAfterLabel(plain, "关联清单编号");
                if (v != null) head.setRltInvtNo(v);
            }
            if (plain.contains("对应报关单编号")) {
                String v = findValueAfterLabel(plain, "对应报关单编号");
                if (v != null) head.setEntryNo(v);
            }
            if (plain.contains("对应报关申报单位名称")) {
                String v = findValueAfterLabel(plain, "对应报关申报单位名称");
                if (v != null) head.setCorrEntryDclEtpsNm(v);
            }
            if (plain.contains("对应报关申报单位社会信用代码")) {
                String v = findValueAfterLabel(plain, "对应报关申报单位社会信用代码");
                if (v != null) head.setCorrEntryDclEtpsSccd(v);
            }
            if (plain.contains("对应报关申报单位代码")) {
                String v = findValueAfterLabel(plain, "对应报关申报单位代码");
                if (v != null) head.setCorrEntryDclEtpsNo(v);
            }
            if (plain.contains("备注")) {
                String v = findValueAfterLabel(plain, "备注");
                if (v != null) head.setRmk(v);
            }
            if (plain.contains("清单用途")) {
                String v = findValueAfterLabel(plain, "清单用途");
                if (v != null) head.setParam1(v);
            }
        }

        if (head.getBondInvtNo() == null || head.getSeqNo() == null) {
            throw new IllegalStateException("PDF 中未能解析出清单编号或预录入统一编号");
        }
        return head;
    }

    private List<InvtListType> parseItems(List<String> lines) {
        List<InvtListType> items = new ArrayList<>();
        boolean inItems = false;
        InvtListType current = null;
        StringBuilder pendingSpec = new StringBuilder();
        for (String rawLine : lines) {
            String line = toPlain(rawLine);
            if (!inItems) {
                // 进入表体区的判定：出现“商品明细”或“汇总：申报总价...”基本可以认为后续是明细表
                if (line.contains("商品明细") || line.contains("汇总：")) {
                    inItems = true;
                }
                continue;
            }

            if (line.contains("报关单草稿") || line.startsWith("报关单统一编号") || line.startsWith("第1页 共")) {
                // 后续为报关单草稿部分，不再视为清单明细
                break;
            }

            String trimmed = line.trim();
            if (trimmed.isEmpty()) continue;

            String[] tokens = trimmed.split("\\s+");
            if (tokens.length == 0) continue;

            boolean firstIsDigit = Character.isDigit(tokens[0].charAt(0));
            if (firstIsDigit) {
                current = parseItemMainLine(tokens);
                if (current != null) {
                    // 将之前累积的规格/HS 信息挂到当前明细上
                    if (pendingSpec.length() > 0) {
                        String spec = pendingSpec.toString().trim();
                        current.setGdsSpcfModelDesc(spec);
                        if (current.getGdeCd() == null) {
                            Matcher m = Pattern.compile("\\b(\\d{6,10})\\b").matcher(spec);
                            if (m.find()) {
                                current.setGdeCd(m.group(1));
                            }
                        }
                        pendingSpec.setLength(0);
                    }
                    items.add(current);
                }
            } else {
                if (current == null) {
                    // 进入明细前的若干行，通常为商品规格/成分/HS 等描述，先缓存起来
                    if (pendingSpec.length() > 0) pendingSpec.append(' ');
                    pendingSpec.append(trimmed);
                } else {
                    // 已有当前明细，则视为规格型号的续行
                    String extra = trimmed;
                    String original = current.getGdsSpcfModelDesc();
                    current.setGdsSpcfModelDesc(original == null ? extra : (original + " " + extra));
                }
            }
        }
        return items;
    }

    /**
     * 解析 A0127 样式的商品明细主行。
     * <p>
     * 示例：
     * 1 1 6 6 涤粘染色布 印度 中国 米 397 3.25 1290.25 美元 397 米 千克 全免
     */
    private InvtListType parseItemMainLine(String[] tokens) {
        if (tokens.length < 10) {
            return null;
        }
        InvtListType item = new InvtListType();
        // 商品序号、备案序号
        item.setGdsSeqNo(parseIntSafe(tokens[0]));
        if (tokens.length > 1) {
            item.setPutrecSeqNo(parseIntSafe(tokens[1]));
        }

        // 针对 A0127 的列顺序：1 1 6 6 涤粘染色布 印度 中国 米 397 3.25 1290.25 美元 397 米 千克 全免
        int idx = 2;
        // 这里 tokens[2]、tokens[3] 多为辅助数字，直接跳过
        if (idx < tokens.length && isNumber(tokens[idx])) idx++;
        if (idx < tokens.length && isNumber(tokens[idx])) idx++;

        // 商品名称
        if (idx < tokens.length) {
            item.setGdsNm(tokens[idx]);
            idx++;
        }

        // 原产国、最终目的国
        if (idx < tokens.length) {
            item.setNat(tokens[idx]);
            idx++;
        }
        if (idx < tokens.length) {
            item.setDestinationNat(tokens[idx]);
            idx++;
        }

        // 申报计量单位
        if (idx < tokens.length) {
            item.setDclUnit(tokens[idx]);
            idx++;
        }

        // 申报数量、单价、总价
        if (idx < tokens.length && isNumber(tokens[idx])) {
            item.setDclQty(parseDecimal(tokens[idx]));
            idx++;
        }
        if (idx < tokens.length && isNumber(tokens[idx])) {
            item.setDclUprcAmt(parseDecimal(tokens[idx]));
            idx++;
        }
        if (idx < tokens.length && isNumber(tokens[idx])) {
            item.setDclTotalAmt(parseDecimal(tokens[idx]));
            idx++;
        }

        // 币制
        if (idx < tokens.length && !isNumber(tokens[idx])) {
            item.setDclCurr(tokens[idx]);
            idx++;
        }

        // 法定数量与单位
        if (idx < tokens.length && isNumber(tokens[idx])) {
            item.setLawfQty(parseDecimal(tokens[idx]));
            idx++;
        }
        if (idx < tokens.length && !isNumber(tokens[idx])) {
            // 法定计量单位
            item.setLawfUnit(tokens[idx]);
            idx++;
        }

        // 可能存在的“第二法定计量单位”，以及征免方式
        String secdUnit = null;
        String lvrylf = null;
        while (idx < tokens.length) {
            String t = tokens[idx];
            if (!isNumber(t)) {
                if (secdUnit == null) {
                    // 第一遇到的额外单位，视为法定第二计量单位
                    secdUnit = t;
                } else {
                    // 最后一个非数字视为征免方式
                    lvrylf = t;
                }
            }
            idx++;
        }
        if (secdUnit != null) {
            item.setSecdLawfUnit(secdUnit);
        }
        if (lvrylf != null) {
            item.setLvrylfMode(lvrylf);
        }

        return item;
    }

    private boolean isNumber(String s) {
        return s != null && s.matches("[-+]?[0-9]+(\\.[0-9]+)?");
    }

    private BigDecimal parseDecimal(String s) {
        try {
            return new BigDecimal(s);
        } catch (Exception e) {
            return null;
        }
    }

    private String findValueAfterLabel(String line, String label) {
        int idx = line.indexOf(label);
        if (idx < 0) return null;
        String sub = line.substring(idx + label.length()).trim();
        if (sub.isEmpty()) return null;
        String[] parts = sub.split("\\s+");
        return parts.length > 0 ? parts[0] : null;
    }

    private Integer parseIntSafe(String s) {
        try {
            return Integer.parseInt(s);
        } catch (Exception e) {
            return null;
        }
    }

    private String toPlain(String s) {
        if (s == null) return "";
        // 部分 PDF 提取后可能出现不可见字符或全角空格，这里做一次简单归一化
        String normalized = s.replace('\u3000', ' ');
        byte[] bytes = normalized.getBytes(StandardCharsets.UTF_8);
        return new String(bytes, StandardCharsets.UTF_8).trim();
    }
}

