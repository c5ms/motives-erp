package com.motiveschina.erp.application.service.support;

import com.motiveschina.erp.domain.customs.sas.InvtHeadImpexpType;
import com.motiveschina.erp.domain.customs.sas.InvtHeadType;
import com.motiveschina.erp.domain.customs.sas.InvtListType;
import org.apache.pdfbox.pdmodel.PDDocument;
import org.apache.pdfbox.text.PDFTextStripper;
import org.springframework.stereotype.Component;
import technology.tabula.ObjectExtractor;
import technology.tabula.Page;
import technology.tabula.Rectangle;
import technology.tabula.RectangularTextContainer;
import technology.tabula.Table;
import technology.tabula.TextElement;
import technology.tabula.extractors.BasicExtractionAlgorithm;
import technology.tabula.extractors.SpreadsheetExtractionAlgorithm;

import java.io.ByteArrayInputStream;
import java.io.IOException;
import java.io.InputStream;
import java.math.BigDecimal;
import java.nio.charset.StandardCharsets;
import java.util.*;
import java.util.regex.Matcher;
import java.util.regex.Pattern;

/**
 * 核注清单 PDF 解析器。
 * <p>
 * 使用 PDFBox 2.x + Tabula（Spreadsheet 模式），与解析 Excel 一致：表头仅用于列对应不入库，表体按列灌入 InvtListType。
 * 优先使用第 2 个表为商品明细表（第 1 个多为表头信息表），报关单草稿表不解析。
 * <p>
 * 表头解析：核注清单 PDF 中表头多为「标签 值」交错文本流，且常断行（如「对应报关申报单位社会信」+「用代码」），
 * 表头统一由 PDFTextStripper 文本 + parseHead(lines) 解析，不使用 Tabula 解析表头。
 */
@Component
public class InvtHeadTypePdfParser {

    /**
     * 核注清单 PDF 表头标签顺序（与 PDF 表头出现顺序一致，供 parseHead 参考或遍历匹配）。
     * 出口为「出境关别」「运抵国(地区)」，进口为「进境关别」「启运国(地区)」，此处用通用名称。
     */
    private static final List<String> HEAD_TABLE_LABELS = List.of(
        "预录入统一编号", "清单编号", "清单类型", "手(账)册编号",
        "经营单位编码", "经营单位社会信用代码", "经营单位名称", "企业内部编号",
        "加工单位编码", "加工单位社会信用代码", "加工单位名称", "核扣标志",
        "申报单位编码", "申报单位社会信用代码", "申报单位名称", "申报日期",
        "录入单位编码", "录入单位社会信用代码", "录入单位名称", "录入日期",
        "进境关别", "出境关别", "主管海关", "启运国(地区)", "运抵国(地区)", "清单进出卡口状态",
        "料件、成品标志", "监管方式", "运输方式", "申报表编号",
        "报关标志", "报关类型", "报关单类型", "流转类型",
        "操作员卡号", "关联清单编号", "对应报关单编号", "关联手(账)册备案号",
        "对应报关申报单位代码", "对应报关申报单位社会信用代码", "对应报关申报单位名称",
        "清单用途", "备注"
    );

    /** 与 PDF 表格列顺序一致：申报总价与币制为两列，避免错位导致法定数量/单位/征免方式串列 */
    private static final List<String> GOODS_TABLE_COLUMNS = List.of(
            "商品序号", "报关单商品序号", "备案序号", "商品料号", "商品编码",
            "商品名称", "规格型号", "原产国(地区)", "最终目的国(地区)", "申报单位",
            "申报数量", "申报单价", "申报总价", "币制", "法定数量", "法定单位",
            "法定第二数量", "法定第二单位", "征免方式", "单耗版本号", "来源标识"
    );

    /** 商品明细列名 → InvtListType */
    private static final Map<String, String> GOODS_COLUMN_TO_FIELD;
    static {
        Map<String, String> m = new LinkedHashMap<>();
        m.put("商品序号", "gdsSeqNo");
        m.put("报关单商品序号", "entryGdsSeqNo");
        m.put("备案序号", "putrecSeqNo");
        m.put("商品料号", "gdsMtno");
        m.put("商品编码", "gdeCd");
        m.put("商品名称", "gdsNm");
        m.put("规格型号", "gdsSpcfModelDesc");
        m.put("原产国(地区)", "nat");
        m.put("最终目的国(地区)", "destinationNat");
        m.put("申报单位", "dclUnit");
        m.put("申报数量", "dclQty");
        m.put("申报单价", "dclUprcAmt");
        m.put("申报总价", "dclTotalAmt");
        m.put("币制", "dclCurr");
        m.put("法定数量", "lawfQty");
        m.put("法定单位", "lawfUnit");
        m.put("法定第二数量", "secdLawfQty");
        m.put("法定第二单位", "secdLawfUnit");
        m.put("征免方式", "lvrylfMode");
        m.put("单耗版本号", "ucnsVerno");
        m.put("来源标识", "param1");
        GOODS_COLUMN_TO_FIELD = Collections.unmodifiableMap(m);
    }

    // ---------- 表头解析：正则与标签 ----------
    private static final Pattern SEQ_NO_PATTERN = Pattern.compile("预录入统一编号\\s*([0-9A-Z]+)");
    private static final Pattern BOND_INVT_NO_PATTERN = Pattern.compile("清单编号\\s*([0-9A-Z]+)");
    private static final Pattern DATE_LINE_PATTERN = Pattern.compile("(申报日期|申报时间|清单申报时间)[:：]?\\s*(\\d{8}|\\d{4}[-/]\\d{2}[-/]\\d{2})");
    private static final Pattern INPUT_DATE_PATTERN = Pattern.compile("录入日期[:：]?\\s*(\\d{8}|\\d{4}[-/]\\d{2}[-/]\\d{2})");
    private static final List<String> LABEL_SUFFIX_FOR_CORR_ENTRY_SCCD = List.of("对应报关申报单位社会信用代码", "社会信用代码", "用代码");

    public InvtHeadType parse(InputStream inputStream) {
        try {
            byte[] bytes = inputStream.readAllBytes();
            try (PDDocument document = PDDocument.load(new ByteArrayInputStream(bytes))) {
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
                List<InvtListType> items = parseItemsWithTabula(document, normalized);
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

    /**
     * 使用 Tabula 抽取商品明细表，统一走「先收集所有页行，再按完整行/续行合并」的逻辑。
     * 多页可解决跨页规格型号，单页也能利用续行补全数量/金额等字段。
     */
    private List<InvtListType> parseItemsWithTabula(PDDocument document, List<String> fallbackLines) {
        try {
            int totalPages = document.getNumberOfPages();
            ObjectExtractor oe = new ObjectExtractor(document);
            SpreadsheetExtractionAlgorithm spreadAlgo = new SpreadsheetExtractionAlgorithm();
            BasicExtractionAlgorithm basicAlgo = new BasicExtractionAlgorithm();

            Map<Integer, String> columnToField = null;
            Map<Integer, Integer> columnSpan = new LinkedHashMap<>();
            List<List<String>> allRows = new ArrayList<>();
            List<String> orphanContinuations = new ArrayList<>();

            for (int pageNum = 1; pageNum <= totalPages; pageNum++) {
                Page page = oe.extract(pageNum);
                List<Table> tables = spreadAlgo.extract(page);
                if (tables.isEmpty()) {
                    tables = basicAlgo.extract(page);
                }
                if (tables.isEmpty()) continue;

                if (pageNum == 1) {
                    Table goodsTable = null;
                    if (tables.size() >= 2 && !isCustomsDraftTable(tables.get(1))) {
                        goodsTable = tables.get(1);
                    } else if (tables.size() == 1 && !isCustomsDraftTable(tables.get(0))) {
                        goodsTable = tables.get(0);
                    }
                    if (goodsTable == null) {
                        for (Table t : tables) {
                            if (t.getRowCount() < 2 || isCustomsDraftTable(t)) continue;
                            Object[] headerResult = findHeaderRowAndBuildMapping(t);
                            if ((Integer) headerResult[0] >= 0 && headerResult[1] != null) {
                                goodsTable = t;
                                break;
                            }
                        }
                    }
                    if (goodsTable == null) return parseItems(fallbackLines);
                    TableColumnMapping colMapping = buildMappingFromGoodsTable(goodsTable);
                    columnToField = colMapping.columnToField;
                    columnSpan = colMapping.columnSpan;
                    if (columnToField == null || columnToField.isEmpty()) continue;
                    collectRowsFromTable(page, goodsTable, true, allRows);
                } else {
                    if (columnToField == null || columnToField.isEmpty()) continue;
                    boolean collected = false;
                    for (Table t : tables) {
                        if (t.getRowCount() < 1 || isCustomsDraftTable(t)) continue;
                        collectRowsFromTable(page, t, false, allRows);
                        collected = true;
                        break;
                    }
                    // 有些 PDF 第二页只剩「报关单草稿」表格，商品明细的跨页续行文本会漂在页首而不属于任何表格：
                    // 这种情况下用 PDFTextStripper 抓取该页顶部孤儿文本并追加到上一条明细的规格型号。
                    if (!collected) {
                        String orphan = extractOrphanContinuationFromPageTop(document, pageNum);
                        if (orphan != null && !orphan.isEmpty()) orphanContinuations.add(orphan);
                    }
                }
            }
            List<InvtListType> items = processCollectedRowsToItems(allRows, columnToField, columnSpan);
            if (!items.isEmpty() && !orphanContinuations.isEmpty()) {
                InvtListType last = items.get(items.size() - 1);
                String extra = normalizeCellToSingleLine(String.join(" ", orphanContinuations));
                if (!extra.isEmpty()) {
                    String existing = last.getGdsSpcfModelDesc();
                    String combined = (existing == null || existing.isEmpty()) ? extra : existing + " " + extra;
                    last.setGdsSpcfModelDesc(normalizeCellToSingleLine(combined));
                }
            }
            return items.isEmpty() ? parseItems(fallbackLines) : items;
        } catch (Exception e) {
            return parseItems(fallbackLines);
        }
    }

    /**
     * 从表格中收集数据行（已归一化单元格），从首行数据行起至遇报关单草稿止；后续页无表头时从第 0 行起。
     * 若提供 page，则整行各列均从 Page 的 TextElements 按单元格区域取文本，避免 Tabula 拆格/截断导致的所有字段问题（如 1290.25→290.25）；否则仍从 Table 的 cell.getText() 取。
     */
    private void collectRowsFromTable(Page page, Table table, boolean hasHeader, List<List<String>> outRows) {
        int start = hasHeader ? Math.max(findFirstDataRow(table), 0) : 0;
        for (int i = start; i < table.getRowCount(); i++) {
            List<String> cellTexts = page != null
                    ? getRowCellTextsFromPage(page, table, i)
                    : getRowCellTextsNormalized(table, i);
            if (cellTexts.isEmpty()) continue;
            if (!hasHeader && isGoodsTableHeaderRow(cellTexts)) continue;
            if (isRowFromCustomsDraftContent(cellTexts)) break;
            outRows.add(cellTexts);
        }
    }

    /**
     * 将收集到的所有行按「完整数据行 / 续行」合并为商品列表：
     * 完整行新建条目，续行既追加到规格型号，也可补全数量/金额等字段。
     */
    private List<InvtListType> processCollectedRowsToItems(List<List<String>> allRows, Map<Integer, String> columnToField, Map<Integer, Integer> columnSpan) {
        int expectedColCount = 0;
        if (columnToField != null) {
            for (Map.Entry<Integer, String> e : columnToField.entrySet()) {
                Integer col = e.getKey();
                if (col == null) continue;
                int span = columnSpan != null && columnSpan.containsKey(col) ? columnSpan.get(col) : 1;
                expectedColCount = Math.max(expectedColCount, col + Math.max(span, 1));
            }
        }
        List<InvtListType> items = new ArrayList<>();
        InvtListType currentItem = null;
        for (List<String> cellTexts : allRows) {
            List<String> row = expectedColCount > 0 ? ensureColumnCount(cellTexts, expectedColCount) : cellTexts;
            if (isRowFromCustomsDraftContent(row)) break;
            if (isCompleteDataRowFromCells(row)) {
                if (currentItem != null && isMeaningfulDataRow(row)) {
                    items.add(currentItem);
                }
                InvtListType item = itemFromCellTextsByMapping(row, columnToField, columnSpan);
                if (item != null && isMeaningfulDataRow(row)) {
                    currentItem = item;
                } else {
                    currentItem = null;
                }
            } else {
                if (currentItem != null) {
                    mergeRowIntoItemByMapping(currentItem, row, columnToField, columnSpan);
                    appendCellTextsToSpec(currentItem, row);
                }
            }
        }
        if (currentItem != null) {
            items.add(currentItem);
        }
        return items;
    }

    /** 将行补齐到指定列数（尾部补空串），用于跨页时列数不一致的列对齐。 */
    private static List<String> ensureColumnCount(List<String> row, int expectedColCount) {
        if (row == null) return Collections.nCopies(expectedColCount, "");
        if (row.size() >= expectedColCount) return row;
        List<String> padded = new ArrayList<>(row);
        while (padded.size() < expectedColCount) padded.add("");
        return padded;
    }

    /** 后续页可能重复出现表头行，识别并跳过，避免被当成上一条的续行追加到规格型号。 */
    private boolean isGoodsTableHeaderRow(List<String> cellTexts) {
        if (cellTexts == null || cellTexts.isEmpty()) return false;
        String joined = normalizeCellToSingleLine(String.join("", cellTexts));
        if (joined.isEmpty()) return false;
        return joined.contains("商品序号") || joined.contains("规格型号") || joined.contains("申报单价") || joined.contains("申报总价");
    }

    /**
     * 解析某一页顶部「不属于任何表格」的孤儿续行文本（通常是上一页最后一条规格型号的跨页剩余部分）。\n
     * 取该页从顶部开始到出现「报关单草稿/商品明细」为止的文本行，过滤页码与抬头信息后拼接返回。
     */
    private String extractOrphanContinuationFromPageTop(PDDocument document, int pageNum) {
        try {
            PDFTextStripper stripper = new PDFTextStripper();
            stripper.setStartPage(pageNum);
            stripper.setEndPage(pageNum);
            String text = stripper.getText(document);
            String[] lines = text.split("\\r?\\n");
            StringBuilder sb = new StringBuilder();
            for (String line : lines) {
                if (line == null) continue;
                String plain = toPlain(line).trim();
                if (plain.isEmpty()) continue;
                if (plain.contains("报关单草稿") || plain.contains("商品明细") || plain.startsWith("汇总：")) break;
                if (plain.startsWith("--")) continue;
                if (plain.matches("^第\\d+页.*")) continue;
                if (plain.contains("预录入统一编号") || plain.contains("共") && plain.contains("页")) continue;
                boolean containsHeadLabel = false;
                for (String key : HEAD_TABLE_LABELS) {
                    if (plain.contains(key)) {
                        containsHeadLabel = true;
                        break;
                    }
                }
                if (containsHeadLabel) continue;
                if (!sb.isEmpty()) sb.append(' ');
                sb.append(plain);
                if (sb.length() > 300) break;
            }
            return normalizeCellToSingleLine(sb.toString());
        } catch (Exception e) {
            return null;
        }
    }

    /** 将当前行按列映射灌入已有条目：若续行中包含数量/金额/国家等字段，则覆盖或补全到 currentItem。 */
    private void mergeRowIntoItemByMapping(InvtListType currentItem, List<String> cellTexts, Map<Integer, String> columnToField, Map<Integer, Integer> columnSpan) {
        if (currentItem == null || cellTexts == null || columnToField == null || columnToField.isEmpty()) return;
        for (Map.Entry<Integer, String> e : columnToField.entrySet()) {
            int col = e.getKey();
            String value = getCellValueWithSpan(cellTexts, col, columnSpan);
            if (value == null || value.trim().isEmpty()) continue;
            value = value.trim();
            setItemField(currentItem, e.getValue(), value);
        }
    }

    /** 基于单元格文本判断是否为「完整」数据行：首列为数字且至少 3 列为数字。 */
    private boolean isCompleteDataRowFromCells(List<String> cellTexts) {
        if (cellTexts == null || cellTexts.isEmpty()) return false;
        String c0 = cellTexts.get(0);
        if (c0 == null || c0.trim().isEmpty() || !c0.trim().matches("[0-9０-９]+")) {
            return false;
        }
        int numericCount = 0;
        for (String v : cellTexts) {
            if (v != null && !v.trim().isEmpty() && isNumber(v)) {
                numericCount++;
            }
        }
        return numericCount >= 3;
    }

    /** 将一行的各列文本追加到当前条目的规格型号（跨页续行）。 */
    private void appendCellTextsToSpec(InvtListType item, List<String> cellTexts) {
        if (item == null || cellTexts == null) return;
        StringBuilder sb = new StringBuilder();
        for (String v : cellTexts) {
            if (v != null && !v.isEmpty()) {
                if (!sb.isEmpty()) sb.append(' ');
                sb.append(v.trim());
            }
        }
        if (sb.isEmpty()) return;
        String appended = normalizeCellToSingleLine(sb.toString());
        if (appended.isEmpty()) return;
        String existing = item.getGdsSpcfModelDesc();
        String combined = (existing == null || existing.isEmpty()) ? appended : existing + " " + appended;
        item.setGdsSpcfModelDesc(normalizeCellToSingleLine(combined));
    }

    /** 从商品明细表（第 1 页）表头建立列→字段映射及列跨度，供本页及后续页复用；映射过少时返回固定列映射（无跨度）。 */
    private TableColumnMapping buildMappingFromGoodsTable(Table table) {
        int firstDataRow = findFirstDataRow(table);
        if (firstDataRow < 1) return new TableColumnMapping(Collections.emptyMap(), Collections.emptyMap());
        TableColumnMapping result = buildColumnMappingFromHeaderRows(table, firstDataRow);
        if (result.columnToField.isEmpty() || result.columnToField.size() < MIN_HEADER_MAPPING_COLUMNS) {
            return new TableColumnMapping(buildFixedColumnMapping(table.getColCount()), Collections.emptyMap());
        }
        return result;
    }

    /** 按已有列映射解析表格数据行（支持多页续表：无表头或表头重复时复用映射）。 */
    private List<InvtListType> parseGoodsTableWithMapping(Table table, Map<Integer, String> columnToField, Map<Integer, Integer> columnSpan) {
        List<InvtListType> items = new ArrayList<>();
        int firstDataRow = findFirstDataRow(table);
        if (firstDataRow < 0 || columnToField == null || columnToField.isEmpty()) return items;
        Map<Integer, Integer> span = columnSpan != null ? columnSpan : Collections.emptyMap();
        for (int i = firstDataRow; i < table.getRowCount(); i++) {
            List<String> cellTexts = getRowCellTextsNormalized(table, i);
            if (cellTexts.isEmpty()) continue;
            if (isRowFromCustomsDraftContent(cellTexts)) break;
            InvtListType item = itemFromCellTextsByMapping(cellTexts, columnToField, span);
            if (item != null && isMeaningfulDataRow(cellTexts)) {
                items.add(item);
            }
        }
        return items;
    }

    /**
     * 解析商品明细表：先找到首行数据行（首列为数字），用其前的所有行作为表头建立列→字段映射；
     * 再从首行数据行起每行一条表体按映射灌入；遇报关单草稿即停。
     */
    private List<InvtListType> parseGoodsTableByFixedColumns(Table goodsTable) {
        List<InvtListType> items = new ArrayList<>();
        int rowCount = goodsTable.getRowCount();
        int colCount = goodsTable.getColCount();
        if (rowCount < 2 || colCount == 0) return items;

        int firstDataRow = findFirstDataRow(goodsTable);
        if (firstDataRow < 1) return items;

        TableColumnMapping colMapping = buildColumnMappingFromHeaderRows(goodsTable, firstDataRow);
        Map<Integer, String> columnToField = colMapping.columnToField.isEmpty() ? buildFixedColumnMapping(colCount) : colMapping.columnToField;
        Map<Integer, Integer> columnSpan = colMapping.columnSpan;

        for (int i = firstDataRow; i < rowCount; i++) {
            List<String> cellTexts = getRowCellTextsNormalized(goodsTable, i);
            if (cellTexts.isEmpty()) continue;
            if (isRowFromCustomsDraftContent(cellTexts)) break;
            InvtListType item = itemFromCellTextsByMapping(cellTexts, columnToField, columnSpan);
            if (item != null && isMeaningfulDataRow(cellTexts)) {
                items.add(item);
            }
        }
        return items;
    }

    /**
     * 用「首行数据行」之前的行做表头，建立列下标 → 字段 key 的映射及列跨度；
     * 尝试 1～4 行合并为表头，取匹配列数最多的结果。
     * 支持将相邻列表头合并后再匹配（PDF 表头常被 Tabula 拆成多列单字，如 商|品|序|号）。
     */
    private TableColumnMapping buildColumnMappingFromHeaderRows(Table table, int firstDataRow) {
        int maxHeaderRows = Math.min(4, firstDataRow);
        if (maxHeaderRows <= 0) return new TableColumnMapping(Collections.emptyMap(), Collections.emptyMap());

        Map<Integer, String> bestMapping = null;
        Map<Integer, Integer> bestSpan = null;
        int bestScore = 0;

        for (int headerRows = 1; headerRows <= maxHeaderRows; headerRows++) {
            Map<Integer, String> mapping = new LinkedHashMap<>();
            Map<Integer, Integer> columnSpan = new LinkedHashMap<>();
            int cols = table.getColCount();
            int c = 0;
            while (c < cols) {
                int span = tryMatchByMergingNextColumns(table, headerRows, c, mapping, columnSpan);
                if (span > 0) {
                    c += span;
                    continue;
                }
                String columnHeader = getColumnHeaderMerged(table, headerRows, c);
                if (!columnHeader.isEmpty()) {
                    for (Map.Entry<String, String> e : GOODS_COLUMN_TO_FIELD.entrySet()) {
                        String columnName = e.getKey();
                        String fieldKey = e.getValue();
                        if (mapping.containsValue(fieldKey)) continue;
                        String nk = normalizeHeader(columnName);
                        if (columnHeader.contains(nk) || nk.contains(columnHeader)) {
                            mapping.put(c, fieldKey);
                            break;
                        }
                    }
                }
                c++;
            }
            if (mapping.size() > bestScore) {
                bestScore = mapping.size();
                bestMapping = mapping;
                bestSpan = columnSpan;
            }
        }
        return bestMapping == null
                ? new TableColumnMapping(Collections.emptyMap(), Collections.emptyMap())
                : new TableColumnMapping(bestMapping, bestSpan);
    }

    /** 取表头指定行数内、单列合并后的归一化字符串。 */
    private String getColumnHeaderMerged(Table table, int headerRows, int col) {
        StringBuilder combined = new StringBuilder();
        for (int hr = 0; hr < headerRows; hr++) {
            String part = getCellTextRaw(table, hr, col);
            if (part != null) combined.append(part.trim());
        }
        return normalizeHeader(combined.toString());
    }

    /** 若当前列表头过短，尝试与后续列合并再匹配；返回匹配到的列跨度（0 表示未匹配），跨度>1 时写入 columnSpanOut。 */
    private int tryMatchByMergingNextColumns(Table table, int headerRows, int startCol, Map<Integer, String> mapping, Map<Integer, Integer> columnSpanOut) {
        final int maxSpan = 10;
        int cols = table.getColCount();
        StringBuilder merged = new StringBuilder();
        for (int w = 0; w < maxSpan && startCol + w < cols; w++) {
            merged.setLength(0);
            for (int c = startCol; c <= startCol + w; c++) {
                merged.append(getColumnHeaderMerged(table, headerRows, c));
            }
            String normalized = normalizeHeader(merged.toString());
            if (normalized.isEmpty()) continue;
            for (Map.Entry<String, String> e : GOODS_COLUMN_TO_FIELD.entrySet()) {
                String columnName = e.getKey();
                String fieldKey = e.getValue();
                if (mapping.containsValue(fieldKey)) continue;
                String nk = normalizeHeader(columnName);
                if (normalized.contains(nk) || nk.contains(normalized)) {
                    mapping.put(startCol, fieldKey);
                    int span = w + 1;
                    if (span > 1 && columnSpanOut != null) columnSpanOut.put(startCol, span);
                    return span;
                }
            }
        }
        return 0;
    }

    /** 表头匹配得到的列数少于此值时视为失败，改用固定列顺序（避免 PDF 表头被拆成多列导致只匹配到 1 个）。 */
    private static final int MIN_HEADER_MAPPING_COLUMNS = 5;

    // ---------- 表体解析：列映射与跨度 ----------
    /** 列下标→字段 key；列跨度：表头合并多列时取数合并多格。 */
    private static class TableColumnMapping {
        final Map<Integer, String> columnToField;
        final Map<Integer, Integer> columnSpan;

        TableColumnMapping(Map<Integer, String> columnToField, Map<Integer, Integer> columnSpan) {
            this.columnToField = columnToField;
            this.columnSpan = columnSpan != null ? columnSpan : Collections.emptyMap();
        }
    }

    /** 按列映射（及可选列跨度）取一行中某列的单元格文本，若该列有跨度则合并多列。 */
    private String getCellValueWithSpan(List<String> cellTexts, int col, Map<Integer, Integer> columnSpan) {
        if (cellTexts == null || col >= cellTexts.size()) return null;
        int span = columnSpan != null && columnSpan.containsKey(col) ? columnSpan.get(col) : 1;
        if (span <= 1) return cellTexts.get(col);
        StringBuilder sb = new StringBuilder();
        for (int i = col; i < col + span && i < cellTexts.size(); i++) {
            String v = cellTexts.get(i);
            if (v != null && !v.trim().isEmpty()) {
                if (!sb.isEmpty()) sb.append(' ');
                sb.append(v.trim());
            }
        }
        return !sb.isEmpty() ? sb.toString() : (cellTexts.get(col) != null ? cellTexts.get(col) : null);
    }

    /** 表头匹配失败时回退：按 GOODS_TABLE_COLUMNS 顺序映射前 N 列（N=min(colCount, columns.size())） */
    private Map<Integer, String> buildFixedColumnMapping(int colCount) {
        Map<Integer, String> m = new LinkedHashMap<>();
        int n = Math.min(colCount, GOODS_TABLE_COLUMNS.size());
        for (int j = 0; j < n; j++) {
            String fieldKey = GOODS_COLUMN_TO_FIELD.get(GOODS_TABLE_COLUMNS.get(j));
            if (fieldKey != null) m.put(j, fieldKey);
        }
        return m;
    }

    /**
     * 取一行各列单元格完整文本（按表实际列数），换行与多空格统一归一为单空格。
     */
    private List<String> getRowCellTextsNormalized(Table table, int row) {
        List<String> out = new ArrayList<>();
        int cols = table.getColCount();
        for (int c = 0; c < cols; c++) {
            String value = getCellTextRaw(table, row, c);
            value = normalizeCellToSingleLine(value);
            out.add(value == null ? "" : value);
        }
        return out;
    }

    private String getCellTextRaw(Table table, int row, int col) {
        if (row >= table.getRowCount() || col >= table.getColCount()) return null;
        RectangularTextContainer<?> cell = table.getCell(row, col);
        return cell == null ? null : cell.getText();
    }

    /**
     * 按列下标→字段映射灌入 InvtListType；支持列跨度合并多格。所有字段统一从 cellTexts 取值（来源为 Page 按格取文或 Table cell），不做按字段的兜底拼接。
     */
    private InvtListType itemFromCellTextsByMapping(List<String> cellTexts, Map<Integer, String> columnToField, Map<Integer, Integer> columnSpan) {
        if (cellTexts == null || columnToField == null || columnToField.isEmpty()) return null;
        InvtListType item = new InvtListType();
        for (Map.Entry<Integer, String> e : columnToField.entrySet()) {
            int col = e.getKey();
            String fieldKey = e.getValue();
            String value = getCellValueWithSpan(cellTexts, col, columnSpan);
            if (value == null || value.trim().isEmpty()) continue;
            value = value.trim();
            setItemField(item, fieldKey, value);
        }
        return item;
    }

    /**
     * 从 Page 的原始 TextElements 中按指定单元格区域读取完整文本，避免 Tabula 表格提取时的拆格/截断。
     * 用该格在页面上的矩形（略向左右扩展以减少边界字符被划到邻格）取 page.getText(area)，按阅读顺序拼接后归一化返回。
     */
    private String getCellTextFromPage(Page page, Table table, int row, int col) {
        if (page == null || table == null || row < 0 || row >= table.getRowCount() || col < 0 || col >= table.getColCount()) {
            return "";
        }
        RectangularTextContainer<?> cell = table.getCell(row, col);
        if (cell == null) return "";
        float top = cell.getTop();
        float left = Math.max(0, cell.getLeft() - 5f);
        float width = (float) (cell.getRight() - cell.getLeft() + 7f); // 左扩 5 + 右扩 2
        float height = (float) cell.getHeight();
        Rectangle area = new Rectangle(top, left, width, height);
        List<?> raw = page.getText(area);
        if (raw == null || raw.isEmpty()) return "";
        List<TextElement> elements = new ArrayList<>();
        for (Object o : raw) {
            if (o instanceof TextElement) elements.add((TextElement) o);
        }
        if (elements.isEmpty()) return "";
        elements.sort(Comparator.comparing(TextElement::getTop).thenComparing(TextElement::getLeft));
        StringBuilder sb = new StringBuilder();
        for (TextElement te : elements) {
            if (te.getText() != null) sb.append(te.getText());
        }
        return normalizeCellToSingleLine(sb.toString());
    }

    /**
     * 整行各列均从 Page 按单元格区域取文本，与 getRowCellTextsNormalized 结构一致，用于规避 Tabula 对所有列的拆格/截断问题。
     */
    private List<String> getRowCellTextsFromPage(Page page, Table table, int row) {
        List<String> out = new ArrayList<>();
        int cols = table.getColCount();
        for (int c = 0; c < cols; c++) {
            String value = getCellTextFromPage(page, table, row, c);
            out.add(value != null ? value : "");
        }
        return out;
    }

    /** 仅当首列为数字时视为有效数据行，避免表头或空行入库 */
    private boolean isMeaningfulDataRow(List<String> cellTexts) {
        if (cellTexts == null || cellTexts.isEmpty()) return false;
        String c0 = cellTexts.get(0);
        return c0 != null && !c0.trim().isEmpty() && c0.trim().matches("[0-9０-９]+");
    }

    /**
     * 判断该行是否属于报关单草稿表内容（避免混入商品明细的规格型号）。
     * Tabula 可能把商品明细与报关单草稿抽成同一张表，遇此类行应停止解析。
     */
    private boolean isRowFromCustomsDraftContent(List<String> cellTexts) {
        if (cellTexts == null || cellTexts.isEmpty()) return false;
        StringBuilder combined = new StringBuilder();
        for (String v : cellTexts) {
            if (v != null) combined.append(v);
        }
        String rowText = combined.toString();
        if (rowText.contains("报关单草稿") || rowText.contains("报关单统一编号")) {
            return true;
        }
        String c0 = cellTexts.get(0);
        if (c0 != null && !c0.trim().isEmpty()) {
            String t = c0.trim();
            return t.startsWith("I20") && t.length() >= 10;
        }
        return false;
    }

    /** 取某一行的各列单元格文本（已归一换行为单行）。 */
    private List<String> getRowCellTexts(Table table, int row) {
        List<String> out = new ArrayList<>();
        int cols = table.getColCount();
        for (int c = 0; c < cols; c++) {
            String t = cellText(table, row, c);
            out.add(t == null ? "" : t);
        }
        return out;
    }

    /**
     * 判断是否为报关单草稿表格：若是则不再解析其内容，只解析商品明细表。
     */
    private boolean isCustomsDraftTable(Table table) {
        int rowsToCheck = Math.min(6, table.getRowCount());
        for (int r = 0; r < rowsToCheck; r++) {
            for (int c = 0; c < table.getColCount(); c++) {
                String text = cellText(table, r, c);
                if (text != null) {
                    String n = normalizeCellToSingleLine(text);
                    if (n.contains("报关单草稿") || n.contains("报关单统一编号")) {
                        return true;
                    }
                }
            }
        }
        return false;
    }

    /**
     * 识别商品明细表头行并建立「列下标 → InvtListType 字段」映射（与解析 Excel 一致：表头仅用于列对应，不入库）。
     * 支持单行表头或两行合并表头。返回 [ 首条表体数据行索引, columnToFieldMap ]，若无映射则 map 为 null。
     */
    private Object[] findHeaderRowAndBuildMapping(Table table) {
        int firstDataRow = findFirstDataRow(table);
        if (firstDataRow < 0) return new Object[] { -1, null };
        int maxHeaderRows = Math.min(4, firstDataRow);
        if (maxHeaderRows <= 0) return new Object[] { firstDataRow, null };

        Map<Integer, String> bestMapping = null;
        int bestScore = 0;

        for (int headerRows = 1; headerRows <= maxHeaderRows; headerRows++) {
            Map<Integer, String> mapping = new LinkedHashMap<>();
            for (int col = 0; col < table.getColCount(); col++) {
                StringBuilder combined = new StringBuilder();
                for (int hr = 0; hr < headerRows; hr++) {
                    String part = cellText(table, hr, col);
                    if (part != null) combined.append(part.trim());
                }
                String normalized = normalizeHeader(combined.toString());
                if (normalized.isEmpty()) continue;
                for (Map.Entry<String, String> e : GOODS_COLUMN_TO_FIELD.entrySet()) {
                    String columnName = e.getKey();
                    String fieldKey = e.getValue();
                    if (mapping.containsValue(fieldKey)) continue;
                    String normKeyword = normalizeHeader(columnName);
                    if (normalized.contains(normKeyword) || normKeyword.contains(normalized)) {
                        mapping.put(col, fieldKey);
                        break;
                    }
                }
            }
            int score = mapping.size();
            if (score > bestScore && score >= 3) {
                bestScore = score;
                bestMapping = mapping;
            }
        }

        return new Object[] {firstDataRow, bestMapping };
    }

    private static String normalizeHeader(String s) {
        if (s == null) return "";
        return s.replaceAll("\\s+", "").trim();
    }

    /** 表体中首列为数字的首行索引（表头之后的第一条数据行）。 */
    private int findFirstDataRow(Table table) {
        for (int r = 0; r < table.getRowCount(); r++) {
            String first = cellText(table, r, 0);
            if (first != null && !first.isEmpty() && first.trim().matches("[0-9０-９]+")) {
                return r;
            }
        }
        return -1;
    }

    /**
     * 判断是否为「完整」数据行：首列为数字且该行至少 3 列为数字（序号+备案序号+申报数量/单价/总价等），
     * 避免单元格换行导致同一逻辑行被 Tabula 拆成多行而重复解析。
     */
    private boolean isCompleteDataRow(Table table, int row) {
        String c0 = cellText(table, row, 0);
        if (c0 == null || c0.isEmpty() || !c0.trim().matches("[0-9０-９]+")) {
            return false;
        }
        int numericCount = 0;
        for (int col = 0; col < table.getColCount(); col++) {
            String v = cellText(table, row, col);
            if (v != null && !v.trim().isEmpty() && isNumber(v)) {
                numericCount++;
            }
        }
        return numericCount >= 3;
    }

    private String cellText(Table table, int row, int col) {
        if (row >= table.getRowCount() || col >= table.getColCount()) return null;
        RectangularTextContainer<?> cell = table.getCell(row, col);
        String raw = cell == null ? null : cell.getText();
        return normalizeCellToSingleLine(raw);
    }

    /** 单元格自动换行归一为一行：换行符直接去掉不替为空格，再将连续空白合并为单个空格并 trim，去除多余空格。 */
    private static String normalizeCellToSingleLine(String s) {
        if (s == null) return null;
        return s.replace("\r\n", "").replace("\n", "").replace("\r", "")
                .replaceAll("\\s+", " ").trim();
    }

    /** 根据 PDF 表头→字段映射，将单元格字符串写入实体对应字段。写入前统一换行归一、多空格合并为单空格。 */
    private void setItemField(InvtListType item, String fieldKey, String value) {
        if (value == null) return;
        value = normalizeCellToSingleLine(value);
        if (value.isEmpty()) return;
        switch (fieldKey) {
            case "gdsSeqNo":
                item.setGdsSeqNo(parseIntSafe(normalizeNumber(value)));
                break;
            case "putrecSeqNo":
                item.setPutrecSeqNo(parseIntSafe(normalizeNumber(value)));
                break;
            case "entryGdsSeqNo":
                item.setEntryGdsSeqNo(parseIntSafe(normalizeNumber(value)));
                break;
            case "gdsMtno":
                item.setGdsMtno(trim(value));
                break;
            case "gdeCd":
                item.setGdeCd(trim(value));
                break;
            case "gdsNm":
                item.setGdsNm(trim(value));
                break;
            case "gdsSpcfModelDesc":
                item.setGdsSpcfModelDesc(trim(value));
                break;
            case "nat":
                item.setNat(trim(value));
                break;
            case "destinationNat":
                item.setDestinationNat(trim(value));
                break;
            case "dclUnit":
                item.setDclUnit(trim(value));
                break;
            case "dclQty":
                item.setDclQty(parseDecimal(value));
                break;
            case "dclUprcAmt":
                item.setDclUprcAmt(parseDecimal(value));
                break;
            case "dclTotalAmt":
                if (value.matches("^\\.\\d+$") && item.getDclTotalAmt() != null) {
                    value = item.getDclTotalAmt() + value;
                }
                item.setDclTotalAmt(parseDecimal(value));
                break;
            case "dclTotalAmtAndCurr":
                parseTotalAmtAndCurr(value, item);
                break;
            case "dclCurr":
                if (value.matches("^\\.\\d+$")) {
                    if (item.getDclTotalAmt() != null) {
                        item.setDclTotalAmt(parseDecimal(item.getDclTotalAmt() + value));
                    }
                    return;
                }
                item.setDclCurr(trim(value));
                break;
            case "lawfQty":
                item.setLawfQty(parseDecimal(value));
                break;
            case "lawfUnit":
                item.setLawfUnit(trim(value));
                break;
            case "secdLawfQty":
                item.setSecdLawfQty(parseDecimal(value));
                break;
            case "secdLawfUnit":
                item.setSecdLawfUnit(trim(value));
                break;
            case "lvrylfMode":
                item.setLvrylfMode(trim(value));
                break;
            case "ucnsVerno":
                item.setUcnsVerno(trim(value));
                break;
            case "param1":
                item.setParam1(trim(value));
                break;
            default:
                break;
        }
    }

    /** 解析「申报总价币制」合列，如 "1290.25 美元" → dclTotalAmt + dclCurr */
    private void parseTotalAmtAndCurr(String value, InvtListType item) {
        if (value == null || value.trim().isEmpty()) return;
        value = value.trim();
        String[] parts = value.split("\\s+");
        if (parts.length >= 2) {
            item.setDclTotalAmt(parseDecimal(parts[0]));
            item.setDclCurr(trim(parts[parts.length - 1]));
        } else {
            Matcher m = Pattern.compile("^([\\d.０-９]+)\\s*(.*)$").matcher(value);
            if (m.matches()) {
                item.setDclTotalAmt(parseDecimal(normalizeNumber(m.group(1))));
                if (m.group(2) != null && !m.group(2).trim().isEmpty()) {
                    item.setDclCurr(trim(m.group(2)));
                }
            } else {
                item.setDclTotalAmt(parseDecimal(value));
            }
        }
    }

    /** 无表头映射时按 GOODS_TABLE_COLUMNS 列顺序 + GOODS_COLUMN_TO_FIELD 进行字段填充。 */
    private void fillItemByPosition(InvtListType item, Table table, int row) {
        int cols = table.getColCount();
        int n = Math.min(cols, GOODS_TABLE_COLUMNS.size());
        for (int j = 0; j < n; j++) {
            String value = cellText(table, row, j);
            if (value == null || value.trim().isEmpty()) continue;
            String columnName = GOODS_TABLE_COLUMNS.get(j);
            String fieldKey = GOODS_COLUMN_TO_FIELD.get(columnName);
            if (fieldKey != null) {
                setItemField(item, fieldKey, value.trim());
            }
        }
    }

    private static String trim(String s) {
        return s == null ? null : s.trim();
    }

    private InvtHeadType parseHead(List<String> lines) {
        InvtHeadType head = new InvtHeadType();
        for (String line : lines) {
            String plain = toPlain(line);

            Matcher seqMatcher = SEQ_NO_PATTERN.matcher(plain);
            if (seqMatcher.find()) head.setSeqNo(seqMatcher.group(1));
            Matcher invtMatcher = BOND_INVT_NO_PATTERN.matcher(plain);
            if (invtMatcher.find()) head.setBondInvtNo(invtMatcher.group(1));

            if (plain.contains("经营单位")) {
                String code = findValueAfterLabel(plain, "经营单位编码");
                if (code != null) head.setBizopEtpsno(code);
                String credit = findValueAfterLabel(plain, "经营单位社会信用代码");
                if (credit != null) head.setBizopEtpsSccd(credit);
                String name = findValueAfterLabel(plain, "经营单位名称");
                if (name != null) head.setBizopEtpsNm(name);
                String inner = findValueAfterLabel(plain, "企业内部编号");
                if (inner != null) head.setEtpsInnerInvtNo(inner);
            }
            if (plain.contains("加工单位")) {
                String code = findValueAfterLabel(plain, "加工单位编码");
                if (code != null) head.setRcvgdEtpsno(code);
                String credit = findValueAfterLabel(plain, "加工单位社会信用代码");
                if (credit != null) head.setRvsngdEtpsSccd(credit);
                String name = findValueAfterLabel(plain, "加工单位名称");
                if (name != null) head.setRcvgdEtpsNm(name);
            }
            if (plain.contains("申报单位")) {
                String code = findValueAfterLabelExcludingPrefix(plain, "申报单位编码", "对应报关");
                if (code != null) head.setDclEtpsno(code);
                String credit = findValueAfterLabelExcludingPrefix(plain, "申报单位社会信用代码", "对应报关");
                if (credit != null) head.setDclEtpsSccd(credit);
                String name = findValueAfterLabelExcludingPrefix(plain, "申报单位名称", "对应报关");
                if (name != null) head.setDclEtpsNm(name);
            }
            if (plain.contains("录入单位")) {
                String code = findValueAfterLabel(plain, "录入单位编码");
                if (code != null) head.setInputCode(code);
                String credit = findValueAfterLabel(plain, "录入单位社会信用代码");
                if (credit != null) head.setInputCreditCode(credit);
                String name = findValueAfterLabel(plain, "录入单位名称");
                if (name != null) head.setInputName(name);
            }

            String vrf = findValueAfterLabel(plain, "核扣标志");
            if (vrf != null) head.setVrfdedMark(vrf);

            String port = findValueAfterLabel(plain, "进境关别");
            if (port == null) port = findValueAfterLabel(plain, "出境关别");
            if (port != null) head.setImpexpPort(port);
            String cus = findValueAfterLabel(plain, "主管海关");
            if (cus != null) head.setDclPlcCus(cus);
            String status = findValueAfterLabel(plain, "清单进出卡口状态");
            if (status != null) head.setInvtIochkptStu(status);

            String stship = findValueAfterLabel(plain, "启运国(地区)");
            if (stship != null) head.setStshipTrsarvNat(stship);

            stship = findValueAfterLabel(plain, "运抵国(地区)");
            if (stship != null) head.setStshipTrsarvNat(stship);

            String mtpck = findValueAfterLabel(plain, "料件、成品标志");
            if (mtpck == null) mtpck = findValueAfterLabel(plain, "料件成品标志");
            if (mtpck != null) head.setMtpckEndprdMark(mtpck);

            String supv = findValueAfterLabel(plain, "监管方式");
            if (supv != null) head.setSupvMode(supv);
            String trsp = findValueAfterLabel(plain, "运输方式");
            if (trsp != null) head.setTrspMode(trsp);
            String dclFlag = findValueAfterLabel(plain, "报关标志");
            if (dclFlag != null) head.setDclcusFlag(dclFlag);
            String dclType = findValueAfterLabel(plain, "报关类型");
            if (dclType != null) head.setDclcusType(dclType);
            String decType = findValueAfterLabel(plain, "报关单类型");
            if (decType != null) head.setDecType(decType);
            String listType = findValueAfterLabel(plain, "流转类型");
            if (listType != null) head.setListType(listType);
            String icCard = findValueAfterLabel(plain, "操作员卡号");
            if (icCard != null) head.setIcCardNo(icCard);

            Matcher dclDateMatcher = DATE_LINE_PATTERN.matcher(plain);
            if (dclDateMatcher.find()) head.setInvtDclTime(normalizeDate(dclDateMatcher.group(2)));
            Matcher inputDateMatcher = INPUT_DATE_PATTERN.matcher(plain);
            if (inputDateMatcher.find()) head.setInputTime(normalizeDate(inputDateMatcher.group(1)));
        }
        head.setImpexpMark(head.getDecType().contains("出口")? InvtHeadImpexpType.EXPORT :InvtHeadImpexpType.IMPORT);

        for (int i = 0; i < lines.size(); i++) {
            String plain = toPlain(lines.get(i));
            if (head.getSeqNo() == null && plain.contains("预录入统一编号")) {
                String v = findValueAfterLabel(plain, "预录入统一编号");
                if (v != null) head.setSeqNo(v);
            }
            if (head.getBondInvtNo() == null && plain.contains("清单编号")) {
                String v = findValueAfterLabelExcludingPrefix(plain, "清单编号", "关联");
                if (v != null) head.setBondInvtNo(v);
            }
            if (plain.contains("清单类型")) {
                String v = findValueAfterLabel(plain, "清单类型");
                if (v != null) head.setInvtType(v);
            }

            String putrecNo = findValueAfterLabel(plain, "手(账)册编号");
            if (putrecNo != null) head.setPutrecNo(putrecNo);

            String rltInvt = findValueAfterLabel(plain, "关联清单编号");
            if (rltInvt != null) head.setRltInvtNo(rltInvt);
            String entryNo = findValueAfterLabel(plain, "对应报关单编号");
            if (entryNo != null) head.setEntryNo(entryNo);

            String rltPutrecNo = findValueAfterLabel(plain, "关联手(账)册备案号");
            if (rltPutrecNo != null) head.setRltPutrecNo(rltPutrecNo);

            String corrName = findValueAfterLabel(plain, "对应报关申报单位名称");
            if (corrName != null) head.setCorrEntryDclEtpsNm(corrName);
            String corrSccd = findValueAfterLabel(plain, "对应报关申报单位社会信用代码");
            if (corrSccd == null && (plain.contains("对应报关申报单位") || plain.contains("社会信"))) {
                corrSccd = findValueAfterLabelFromMergedLines(lines, i);
            }
            if (corrSccd != null) head.setCorrEntryDclEtpsSccd(corrSccd);
            String corrCode = findValueAfterLabel(plain, "对应报关申报单位代码");
            if (corrCode != null) head.setCorrEntryDclEtpsNo(corrCode);
            String rmk = findValueAfterLabel(plain, "备注");
            if (rmk != null) head.setRmk(rmk);
            String param1 = findValueAfterLabel(plain, "清单用途");
            if (param1 != null) head.setParam1(param1);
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
        StringBuilder pendingDataRow = new StringBuilder();
        for (String rawLine : lines) {
            String line = toPlain(rawLine);
            if (!inItems) {
                if (line.contains("商品明细") || line.contains("汇总：") || line.contains("申报总价=") || line.contains("申报数量=")) {
                    inItems = true;
                }
                continue;
            }

            if (line.contains("报关单草稿") || line.startsWith("报关单统一编号") || line.startsWith("第1页 共")) {
                break;
            }
            if (line.contains("汇总：")) continue;
            if (line.contains("商品料号") || (line.contains("商品编码") && line.contains("规格型号"))) continue;

            String trimmed = line.trim();
            if (trimmed.isEmpty()) continue;

            String[] tokens = trimmed.split("\\s+");
            if (tokens.length == 0) continue;

            boolean firstIsDigit = tokens[0] != null && !tokens[0].isEmpty() && tokens[0].matches("[0-9０-９]+");

            if (firstIsDigit) {
                if (tokens.length >= 8) {
                    current = parseItemMainLine(tokens);
                    if (current != null) {
                        if (!pendingSpec.isEmpty()) {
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
                    pendingDataRow.setLength(0);
                } else {
                    if (!pendingDataRow.isEmpty()) pendingDataRow.append(' ');
                    pendingDataRow.append(trimmed);
                }
            } else {
                if (!pendingDataRow.isEmpty()) {
                    // 非数字行可能是同一数据行的续行（如“美元 397 米 千克 全免”）
                    pendingDataRow.append(' ');
                    pendingDataRow.append(trimmed);
                    String combined = pendingDataRow.toString();
                    String[] combinedTokens = combined.split("\\s+");
                    if (combinedTokens.length >= 8 && combinedTokens[0].matches("[0-9０-９]+")) {
                        current = parseItemMainLine(combinedTokens);
                        if (current != null) {
                            if (!pendingSpec.isEmpty()) {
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
                    }
                    pendingDataRow.setLength(0);
                } else if (current == null) {
                    if (!pendingSpec.isEmpty()) pendingSpec.append(' ');
                    pendingSpec.append(trimmed);
                } else {
                    String original = current.getGdsSpcfModelDesc();
                    current.setGdsSpcfModelDesc(original == null ? trimmed : (original + " " + trimmed));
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
        // 至少需要：序号 备案序号 [2] 品名 原产国 目的国 单位 数量 单价 总价 币制…，至少 8 个有效字段
        if (tokens.length < 8) {
            return null;
        }
        InvtListType item = new InvtListType();
        // 商品序号、备案序号
        item.setGdsSeqNo(parseIntSafe(tokens[0]));
        item.setPutrecSeqNo(parseIntSafe(tokens[1]));

        // 针对 A0127 的列顺序：1 1 6 6 涤粘染色布 印度 中国 米 397 3.25 1290.25 美元 397 米 千克 全免
        int idx = 2;
        // 这里 tokens[2]、tokens[3] 多为辅助数字，直接跳过
        if (isNumber(tokens[idx])) idx++;
        if (isNumber(tokens[idx])) idx++;

        // 商品名称
        item.setGdsNm(tokens[idx]);
        idx++;

        // 原产国、最终目的国
        item.setNat(tokens[idx]);
        idx++;
        item.setDestinationNat(tokens[idx]);
        idx++;

        // 申报计量单位
        item.setDclUnit(tokens[idx]);
        idx++;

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
        if (s == null) return false;
        String n = normalizeNumber(s);
        return n.matches("[-+]?[0-9]+(\\.[0-9]+)?");
    }

    /** 全角数字转半角，便于解析 */
    private static String normalizeNumber(String s) {
        if (s == null) return "";
        StringBuilder sb = new StringBuilder(s.length());
        for (int i = 0; i < s.length(); i++) {
            char c = s.charAt(i);
            if (c >= '０' && c <= '９') {
                sb.append((char) (c - '０' + '0'));
            } else {
                sb.append(c);
            }
        }
        return sb.toString();
    }

    private BigDecimal parseDecimal(String s) {
        try {
            return new BigDecimal(normalizeNumber(s));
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
        if (parts.length == 0) return null;
        String firstPart = parts[0];
        // 如果提取到的第一个片段是表头中的其他标签，说明当前标签后无值（可能是换行或格式问题），返回 null
        for (String key : HEAD_TABLE_LABELS) {
            if (firstPart.contains(key)) {
                return null;
            }
        }
        return firstPart;
    }

    /**
     * 与 findValueAfterLabel 相同，但排除「标签前紧接 excludePrefix」的匹配，用于避免短标签匹配到长标签中的子串。
     * 当前需排除的配对：申报单位xxx（排除「对应报关」→ 对应报关申报单位xxx）；清单编号（排除「关联」→ 关联清单编号）。
     */
    private String findValueAfterLabelExcludingPrefix(String line, String label, String excludePrefix) {
        if (excludePrefix == null || excludePrefix.isEmpty()) return findValueAfterLabel(line, label);
        int from = 0;
        while (true) {
            int idx = line.indexOf(label, from);
            if (idx < 0) return null;
            boolean isPartOfLonger = idx >= excludePrefix.length() && line.startsWith(excludePrefix, idx - excludePrefix.length());
            if (!isPartOfLonger) {
                String sub = line.substring(idx + label.length()).trim();
                if (!sub.isEmpty()) {
                    String[] parts = sub.split("\\s+");
                    if (parts.length > 0) {
                        String firstPart = parts[0];
                        boolean isOtherLabel = false;
                        for (String key : HEAD_TABLE_LABELS) {
                            if (firstPart.contains(key)) {
                                isOtherLabel = true;
                                break;
                            }
                        }
                        if (!isOtherLabel) return firstPart;
                    }
                }
            }
            from = idx + 1;
        }
    }

    /** 依次用多个标签尝试匹配，返回第一个非空值（用于断行或简写标签）。 */
    private String findValueAfterLabel(String line) {
        for (String label : InvtHeadTypePdfParser.LABEL_SUFFIX_FOR_CORR_ENTRY_SCCD) {
            String v = findValueAfterLabel(line, label);
            if (v != null && !v.isEmpty()) return v;
        }
        return null;
    }

    /** 在合并行（当前行+下一行）上按标签取值，用于标签在 PDF 中换行断开的情形。 */
    private String findValueAfterLabelFromMergedLines(List<String> lines, int rowIndex) {
        String line = rowIndex < lines.size() ? toPlain(lines.get(rowIndex)) : "";
        String next = rowIndex + 1 < lines.size() ? toPlain(lines.get(rowIndex + 1)) : "";
        String merged = (line + " " + next).trim();
        return findValueAfterLabel(merged);
    }

    /** 日期统一为 yyyyMMdd 字符串，便于入库与展示一致。 */
    private String normalizeDate(String raw) {
        if (raw == null || raw.trim().isEmpty()) return null;
        raw = raw.trim().replace("-", "").replace("/", "");
        if (raw.length() == 8 && raw.matches("\\d{8}")) return raw;
        if (raw.matches("\\d{4}[-/]\\d{2}[-/]\\d{2}")) {
            return raw.replaceAll("[-/]", "");
        }
        return raw;
    }

    private Integer parseIntSafe(String s) {
        try {
            return Integer.parseInt(normalizeNumber(s));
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

