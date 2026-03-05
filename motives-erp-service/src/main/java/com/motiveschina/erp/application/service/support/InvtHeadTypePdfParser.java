package com.motiveschina.erp.application.service.support;

import com.motiveschina.erp.domain.customs.sas.InvtHeadType;
import com.motiveschina.erp.domain.customs.sas.InvtListType;
import org.apache.pdfbox.pdmodel.PDDocument;
import org.apache.pdfbox.text.PDFTextStripper;
import org.springframework.stereotype.Component;
import technology.tabula.ObjectExtractor;
import technology.tabula.Page;
import technology.tabula.RectangularTextContainer;
import technology.tabula.Table;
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
 */
@Component
public class InvtHeadTypePdfParser {

    /**
     * 商品明细表格列名（与 PDF 表格严格对应，按列序排列，参考 BondedInventoryPdfParser）。
     * 单元格内换行在取值时归一为单行（\n 与多空格替换为单空格）。
     */
    /** 与 PDF 表格列顺序一致：申报总价与币制为两列，避免错位导致法定数量/单位/征免方式串列 */
    private static final List<String> GOODS_TABLE_COLUMNS = List.of(
            "商品序号", "报关单商品序号", "备案序号", "商品料号", "商品编码",
            "商品名称", "规格型号", "原产国(地区)", "最终目的国(地区)", "申报单位",
            "申报数量", "申报单价", "申报总价", "币制", "法定数量", "法定单位",
            "法定第二数量", "法定第二单位", "征免方式", "单耗版本号", "来源标识"
    );

    /** 商品明细列名 → InvtListType 字段 key；表头为合列「申报总价币制」时用 dclTotalAmtAndCurr 拆填 */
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

    private static final Pattern SEQ_NO_PATTERN = Pattern.compile("预录入统一编号\\s*([0-9A-Z]+)");
    private static final Pattern BOND_INVT_NO_PATTERN = Pattern.compile("清单编号\\s*([0-9A-Z]+)");
    private static final Pattern DATE_LINE_PATTERN = Pattern.compile("(申报日期|申报时间|清单申报时间)[:：]?\\s*(\\d{8}|\\d{4}-\\d{2}-\\d{2})");
    private static final Pattern INPUT_DATE_PATTERN = Pattern.compile("录入日期[:：]?\\s*(\\d{8}|\\d{4}-\\d{2}-\\d{2})");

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
            List<List<String>> allRows = new ArrayList<>();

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
                    columnToField = buildMappingFromGoodsTable(goodsTable);
                    if (columnToField == null || columnToField.isEmpty()) {
                        columnToField = buildFixedColumnMapping(goodsTable.getColCount());
                    }
                    collectRowsFromTable(goodsTable, allRows);
                } else {
                    if (columnToField == null || columnToField.isEmpty()) continue;
                    for (Table t : tables) {
                        if (t.getRowCount() < 1 || isCustomsDraftTable(t)) continue;
                        collectRowsFromTable(t, allRows);
                        break;
                    }
                }
            }
            List<InvtListType> items = processCollectedRowsToItems(allRows, columnToField);
            return items.isEmpty() ? parseItems(fallbackLines) : items;
        } catch (Exception e) {
            return parseItems(fallbackLines);
        }
    }

    /**
     * 从表格中收集数据行（已归一化单元格），从首行数据行起至遇报关单草稿止；后续页无表头时从第 0 行起。
     */
    private void collectRowsFromTable(Table table, List<List<String>> outRows) {
        int firstDataRow = findFirstDataRow(table);
        int start = firstDataRow >= 0 ? firstDataRow : 0;
        for (int i = start; i < table.getRowCount(); i++) {
            List<String> cellTexts = getRowCellTextsNormalized(table, i);
            if (cellTexts.isEmpty()) continue;
            if (isRowFromCustomsDraftContent(cellTexts)) break;
            outRows.add(cellTexts);
        }
    }

    /**
     * 将收集到的所有行按「完整数据行 / 续行」合并为商品列表：
     * 完整行新建条目，续行既追加到规格型号，也可补全数量/金额等字段。
     */
    private List<InvtListType> processCollectedRowsToItems(List<List<String>> allRows, Map<Integer, String> columnToField) {
        List<InvtListType> items = new ArrayList<>();
        InvtListType currentItem = null;
        for (List<String> cellTexts : allRows) {
            if (isRowFromCustomsDraftContent(cellTexts)) break;
            if (isCompleteDataRowFromCells(cellTexts)) {
                if (currentItem != null && isMeaningfulDataRow(cellTexts)) {
                    items.add(currentItem);
                }
                InvtListType item = itemFromCellTextsByMapping(cellTexts, columnToField);
                if (item != null && isMeaningfulDataRow(cellTexts)) {
                    currentItem = item;
                } else {
                    currentItem = null;
                }
            } else {
                if (currentItem != null) {
                    // 续行：用当前行补全还未映射到的字段（如数量/金额等），并拼接到规格型号中。
                    mergeRowIntoItemByMapping(currentItem, cellTexts, columnToField);
                    appendCellTextsToSpec(currentItem, cellTexts);
                }
            }
        }
        if (currentItem != null) {
            items.add(currentItem);
        }
        return items;
    }

    /**
     * 将当前行按列映射灌入已有条目：若续行中包含数量/金额/国家等字段，则覆盖或补全到 currentItem。
     */
    private void mergeRowIntoItemByMapping(InvtListType currentItem, List<String> cellTexts, Map<Integer, String> columnToField) {
        if (currentItem == null || cellTexts == null || columnToField == null || columnToField.isEmpty()) return;
        for (Map.Entry<Integer, String> e : columnToField.entrySet()) {
            int col = e.getKey();
            String fieldKey = e.getValue();
            if (col >= cellTexts.size()) continue;
            String value = cellTexts.get(col);
            if (value == null || value.trim().isEmpty()) continue;
            setItemField(currentItem, fieldKey, value.trim());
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
                if (sb.length() > 0) sb.append(' ');
                sb.append(v.trim());
            }
        }
        if (sb.length() == 0) return;
        String appended = normalizeCellToSingleLine(sb.toString());
        if (appended.isEmpty()) return;
        String existing = item.getGdsSpcfModelDesc();
        String combined = (existing == null || existing.isEmpty()) ? appended : existing + " " + appended;
        item.setGdsSpcfModelDesc(normalizeCellToSingleLine(combined));
    }

    /** 从商品明细表（第 1 页）表头建立列→字段映射，供本页及后续页复用；映射过少时返回 null 以触发固定列回退。 */
    private Map<Integer, String> buildMappingFromGoodsTable(Table table) {
        int firstDataRow = findFirstDataRow(table);
        if (firstDataRow < 1) return Collections.emptyMap();
        Map<Integer, String> mapping = buildColumnMappingFromHeaderRows(table, firstDataRow);
        if (mapping.isEmpty() || mapping.size() < MIN_HEADER_MAPPING_COLUMNS) {
            return null;
        }
        return mapping;
    }

    /** 按已有列映射解析表格数据行（支持多页续表：无表头或表头重复时复用映射）。 */
    private List<InvtListType> parseGoodsTableWithMapping(Table table, Map<Integer, String> columnToField) {
        List<InvtListType> items = new ArrayList<>();
        int firstDataRow = findFirstDataRow(table);
        if (firstDataRow < 0 || columnToField == null || columnToField.isEmpty()) return items;
        for (int i = firstDataRow; i < table.getRowCount(); i++) {
            List<String> cellTexts = getRowCellTextsNormalized(table, i);
            if (cellTexts.isEmpty()) continue;
            if (isRowFromCustomsDraftContent(cellTexts)) break;
            InvtListType item = itemFromCellTextsByMapping(cellTexts, columnToField);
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

        Map<Integer, String> columnToField = buildColumnMappingFromHeaderRows(goodsTable, firstDataRow);
        if (columnToField.isEmpty()) {
            columnToField = buildFixedColumnMapping(colCount);
        }

        for (int i = firstDataRow; i < rowCount; i++) {
            List<String> cellTexts = getRowCellTextsNormalized(goodsTable, i);
            if (cellTexts.isEmpty()) continue;
            if (isRowFromCustomsDraftContent(cellTexts)) break;
            InvtListType item = itemFromCellTextsByMapping(cellTexts, columnToField);
            if (item != null && isMeaningfulDataRow(cellTexts)) {
                items.add(item);
            }
        }
        return items;
    }

    /**
     * 用「首行数据行」之前的行做表头，建立列下标 → 字段 key 的映射；
     * 尝试 1～4 行合并为表头，取匹配列数最多的结果。
     * 支持将相邻列表头合并后再匹配（PDF 表头常被 Tabula 拆成多列单字，如 商|品|序|号）。
     */
    private Map<Integer, String> buildColumnMappingFromHeaderRows(Table table, int firstDataRow) {
        int maxHeaderRows = Math.min(4, firstDataRow);
        if (maxHeaderRows <= 0) return Collections.emptyMap();

        Map<Integer, String> bestMapping = null;
        int bestScore = 0;

        for (int headerRows = 1; headerRows <= maxHeaderRows; headerRows++) {
            Map<Integer, String> mapping = new LinkedHashMap<>();
            int cols = table.getColCount();
            int c = 0;
            while (c < cols) {
                int span = tryMatchByMergingNextColumns(table, headerRows, c, mapping);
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
            }
        }
        return bestMapping == null ? Collections.emptyMap() : bestMapping;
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

    /** 若当前列表头过短，尝试与后续列合并再匹配；返回匹配到的列跨度（0 表示未匹配）。 */
    private int tryMatchByMergingNextColumns(Table table, int headerRows, int startCol, Map<Integer, String> mapping) {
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
                    return w + 1;
                }
            }
        }
        return 0;
    }

    /** 表头匹配得到的列数少于此值时视为失败，改用固定列顺序（避免 PDF 表头被拆成多列导致只匹配到 1 个）。 */
    private static final int MIN_HEADER_MAPPING_COLUMNS = 5;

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

    /** 按列下标→字段映射灌入 InvtListType，保证字段与内容一一对应。 */
    private InvtListType itemFromCellTextsByMapping(List<String> cellTexts, Map<Integer, String> columnToField) {
        if (cellTexts == null || columnToField == null || columnToField.isEmpty()) return null;
        InvtListType item = new InvtListType();
        for (Map.Entry<Integer, String> e : columnToField.entrySet()) {
            int col = e.getKey();
            String fieldKey = e.getValue();
            if (col >= cellTexts.size()) continue;
            String value = cellTexts.get(col);
            if (value == null || value.trim().isEmpty()) continue;
            setItemField(item, fieldKey, value.trim());
        }
        return item;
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
            if (t.startsWith("I20") && t.length() >= 10) {
                return true;
            }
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
        int dataRowUsed = firstDataRow;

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
                dataRowUsed = firstDataRow;
            }
        }

        return new Object[] { dataRowUsed, bestMapping };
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

    /** 将续行（规格型号/品名换行片段）追加到当前条目的规格型号。 */
    private void appendRowToSpec(InvtListType currentItem, Table table, int row) {
        StringBuilder sb = new StringBuilder();
        for (int col = 0; col < table.getColCount(); col++) {
            String v = cellText(table, row, col);
            if (v != null && !v.isEmpty()) {
                if (sb.length() > 0) sb.append(' ');
                sb.append(v);
            }
        }
        if (sb.length() == 0) return;
        String appended = normalizeCellToSingleLine(sb.toString());
        if (appended == null || appended.isEmpty()) return;
        String existing = currentItem.getGdsSpcfModelDesc();
        String combined = existing == null || existing.isEmpty() ? appended : existing + " " + appended;
        currentItem.setGdsSpcfModelDesc(normalizeCellToSingleLine(combined));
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

    /**
     * 按「列下标 → 字段」映射将一行表格内容灌入 InvtListType；若无映射则按固定列顺序回退。
     */
    private InvtListType rowToInvtListTypeByMapping(Table table, int row, Map<Integer, String> columnToField) {
        String c0 = cellText(table, row, 0);
        if (c0 == null || c0.trim().isEmpty()) return null;
        InvtListType item = new InvtListType();
        if (columnToField != null && !columnToField.isEmpty()) {
            for (Map.Entry<Integer, String> e : columnToField.entrySet()) {
                int col = e.getKey();
                String fieldKey = e.getValue();
                String value = cellText(table, row, col);
                if (value != null && !value.trim().isEmpty()) {
                    setItemField(item, fieldKey, value.trim());
                }
            }
        } else {
            fillItemByPosition(item, table, row);
        }
        return item;
    }

    /** 根据 PDF 表头→字段映射，将单元格字符串写入实体对应字段。写入前统一换行归一、多空格合并为单空格。 */
    private void setItemField(InvtListType item, String fieldKey, String value) {
        if (value == null) return;
        value = normalizeCellToSingleLine(value);
        if (value == null || value.isEmpty()) return;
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
                item.setDclTotalAmt(parseDecimal(value));
                break;
            case "dclTotalAmtAndCurr":
                parseTotalAmtAndCurr(value, item);
                break;
            case "dclCurr":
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
        return parts.length > 0 ? parts[0] : null;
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

