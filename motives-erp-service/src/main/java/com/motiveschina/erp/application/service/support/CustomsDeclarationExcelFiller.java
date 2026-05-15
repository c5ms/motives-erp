package com.motiveschina.erp.application.service.support;

import com.motiveschina.erp.domain.core.model.DeliveryGoodType;
import com.motiveschina.erp.domain.core.model.DeliveryTradeMode;
import com.motiveschina.erp.domain.customs.CusDeclareGood;
import com.motiveschina.erp.framework.dict.DictionaryReader;
import lombok.RequiredArgsConstructor;
import org.apache.poi.ss.usermodel.Cell;
import org.apache.poi.ss.usermodel.Row;
import org.apache.poi.ss.usermodel.Sheet;
import org.springframework.stereotype.Component;

import java.math.BigDecimal;
import java.math.RoundingMode;
import java.time.LocalDate;
import java.time.format.DateTimeFormatter;
import java.util.List;

@Component
@RequiredArgsConstructor
public class CustomsDeclarationExcelFiller {

    private final DictionaryReader dictionaryReader;

    public void fillInvoiceSheet(CustomsDeclarationExportContext ctx, Sheet sheet) {
        if (sheet == null) return;

        setCellValue(sheet, 0, 0, ctx.sellerNameEn());
        setCellValue(sheet, 1, 0, ctx.sellerAddressEn());

        setCellValue(sheet, 3, 2, ctx.supplierName());
        setCellValue(sheet, 3, 6, ctx.invoiceDate());
        setCellValue(sheet, 4, 2, ctx.supplierTaxNo());
        setCellValue(sheet, 4, 8, ctx.incoterms());
        setCellValue(sheet, 5, 2, ctx.supplierAddress());
        setCellValue(sheet, 6, 7, ctx.paymentMethod());
        setCellValue(sheet, 7, 2, ctx.invoiceNo());
        setCellValue(sheet, 7, 7, ctx.currency());
        setCellValue(sheet, 8, 6, ctx.buyerNameEn());
        setCellValue(sheet, 10, 2, ctx.shipFrom());
        setCellValue(sheet, 10, 4, ctx.destination());
        setCellValue(sheet, 10, 9, ctx.transportMode());

        int bodyStartRow = 15;
        writeTableRows(sheet, bodyStartRow, 0, ctx.lineRows(), 32, null);

        var totalAmount = sumLine(ctx.lineRows(), 9);
        setCellValue(sheet, 54, 9, formatDecimal(totalAmount, 2));
    }

    public void fillPackingSheet(CustomsDeclarationExportContext ctx, Sheet sheet) {
        if (sheet == null) return;

        setCellValue(sheet, 0, 1, ctx.sellerNameEn());
        setCellValue(sheet, 1, 1, ctx.sellerAddressEn());
        setCellValue(sheet, 3, 2, ctx.supplierName());
        setCellValue(sheet, 4, 8, ctx.incoterms());
        setCellValue(sheet, 5, 2, ctx.supplierAddress());
        setCellValue(sheet, 6, 7, ctx.paymentMethod());
        setCellValue(sheet, 7, 2, ctx.invoiceNo());
        setCellValue(sheet, 7, 7, ctx.currency());
        setCellValue(sheet, 8, 6, ctx.buyerNameEn());

        setCellValue(sheet, 10, 1, "Place of Consignment :" + ctx.shipFrom() + "  Final Desitination: " + ctx.destination() + "  Mode of Shipment:" + ctx.transportMode());

        int bodyStartRow = 14;

        for (int i = 0; i < ctx.packingRows().size(); i++) {
            Row row = getOrCreateRow(sheet, bodyStartRow + i);
            String[] line = ctx.packingRows().get(i);
            String[] invoiceLine = i < ctx.lineRows().size() ? ctx.lineRows().get(i) : null;
            String idx = getIdxFromLine(invoiceLine, 0, i + 1);
            setCellValue(row, 0, idx);
            for (int c = 0; c < line.length && c < 9; c++) {
                setCellValue(row, 1 + c, line[c]);
            }
        }

        setCellValue(sheet, 46, 6, ctx.packingTotalNetWeight());
        setCellValue(sheet, 46, 7, ctx.packingTotalGrossWeight());
        setCellValue(sheet, 46, 8, ctx.packingTotalVolume());
        setCellValue(sheet, 46, 9, ctx.packingTotalCartonQty());

        setCellValue(sheet, 48, 2, ctx.supplierName());
        setCellValue(sheet, 49, 2, ctx.supplierAddress());
        setCellValue(sheet, 50, 2, ctx.packingTotalNetWeight());
        setCellValue(sheet, 51, 2, ctx.packingTotalGrossWeight());
        setCellValue(sheet, 53, 2, ctx.packingTotalVolume());
        setCellValue(sheet, 52, 2, ctx.packingTotalCartonQty());
    }

    public void fillContractSheet(CustomsDeclarationExportContext ctx, Sheet sheet) {
        if (sheet == null) return;

        setCellValue(sheet, 2, 2, ctx.invoiceNo());
        setCellValue(sheet, 2, 5, ctx.invoiceDate());
        setCellValue(sheet, 3, 2, ctx.sellerNameEn());
        setCellValue(sheet, 4, 2, ctx.buyerNameEn());
        setCellValue(sheet, 9, 4, ctx.incoterms());

        int bodyStartRow = 11;

        for (int i = 0; i < ctx.lineRows().size(); i++) {
            Row row = getOrCreateRow(sheet, bodyStartRow + i);
            String[] line = ctx.lineRows().get(i);
            String idx = getIdxFromLine(line, 0, i + 1);
            setCellValue(row, 0, idx);
            setCellValue(row, 1, getLineValueOrEmpty(line, 1));
            setCellValue(row, 2, getLineValue(line, 6));
            setCellValue(row, 3, getLineValue(line, 7));
            setCellValue(row, 4, getLineValue(line, 8));
            setCellValue(row, 5, getLineValue(line, 9));
        }

        var contractTotalAmount = sumLine(ctx.lineRows(), 9);
        setCellValue(sheet, 44, 5, formatDecimal(contractTotalAmount, 2));
        setCellValue(sheet, 46, 2, ctx.incoterms());
        setCellValue(sheet, 48, 2, ctx.shipFrom());
        setCellValue(sheet, 49, 2, ctx.destination());
        setCellValue(sheet, 53, 1, ctx.sellerNameEn());
        setCellValue(sheet, 53, 4, ctx.buyerNameEn());
    }

    public void fillBulkInvoiceSheet(CustomsDeclarationExportContext ctx, Sheet sheet) {
        if (sheet == null) return;

        setCellValue(sheet, 3, 0, ctx.sellerNameEn());
        setCellValue(sheet, 3, 3, ctx.invoiceNo());
        setCellValue(sheet, 3, 6, ctx.invoiceDate());
        setCellValue(sheet, 4, 0, ctx.sellerAddressEn());
        setCellValue(sheet, 5, 4, ctx.invoiceNo());
        setCellValue(sheet, 7, 0, ctx.buyerNameEn());
        setCellValue(sheet, 7, 3, ctx.buyerNameEn());
        setCellValue(sheet, 11, 0, ctx.shipFrom());
        setCellValue(sheet, 11, 2, ctx.destination());
        setCellValue(sheet, 13, 0, ctx.transportMode());
        setCellValue(sheet, 13, 2, ctx.paymentMethod());
        setCellValue(sheet, 15, 0, ctx.invoiceDate());
        setCellValue(sheet, 17, 4, ctx.incoterms());

        int bodyStartRow = 18;
        int bodyEndRow = 18;
        for (int i = 0; i < ctx.lineRows().size(); i++) {
            int currentRow = bodyStartRow + i + 1;
            Row row = getOrCreateRow(sheet, currentRow);
            String[] line = ctx.lineRows().get(i);
            String idx = getIdxFromLine(line, 0, i + 1);
            setCellValue(row, 0, idx + "、");
            setCellValue(row, 1, getLineValueOrEmpty(line, 10));
            setCellValue(row, 3, getLineValue(line, 6));
            setCellValue(row, 4, getLineValue(line, 7));
            setCellValue(row, 5, getLineValue(line, 8));
            setCellValue(row, 6, getLineValue(line, 9));

            Row detailRow1 = getOrCreateRow(sheet, currentRow + 1);
            setCellValue(detailRow1, 1, getLineValue(line, 3));

            Row detailRow2 = getOrCreateRow(sheet, currentRow + 2);
            setCellValue(detailRow2, 1, "PO:" + getLineValue(line, 2));

            Row detailRow3 = getOrCreateRow(sheet, currentRow + 3);
            setCellValue(detailRow3, 1, "BRAND: " + getLineValueOrEmpty(line, 1));

            bodyStartRow = currentRow + 3;
            if (i == ctx.lineRows().size() - 1) {
                bodyEndRow = currentRow + 3;
            }
        }

        var totalQty = sumLine(ctx.lineRows(), 6);
        var totalAmount = sumLine(ctx.lineRows(), 9);
        setCellValue(sheet, bodyEndRow + 2, 1, "Total");
        setCellValue(sheet, bodyEndRow + 2, 3, formatDecimal(totalQty, 2));
        setCellValue(sheet, bodyEndRow + 2, 6, formatDecimal(totalAmount, 2));
    }

    public void fillBulkPackingSheet(CustomsDeclarationExportContext ctx, Sheet sheet) {
        if (sheet == null) return;

        setCellValue(sheet, 3, 0, ctx.sellerNameEn());
        setCellValue(sheet, 3, 3, ctx.invoiceNo());
        setCellValue(sheet, 3, 6, ctx.invoiceDate());
        setCellValue(sheet, 7, 0, ctx.buyerNameEn());
        setCellValue(sheet, 7, 3, ctx.buyerNameEn());
        setCellValue(sheet, 11, 0, ctx.shipFrom());
        setCellValue(sheet, 11, 2, ctx.destination());
        setCellValue(sheet, 13, 0, ctx.transportMode());
        setCellValue(sheet, 13, 2, ctx.paymentMethod());
        setCellValue(sheet, 15, 0, ctx.invoiceDate());
        setCellValue(sheet, 17, 4, ctx.incoterms());

        int bodyStartRow = 18;
        int bodyEndRow = 18;

        for (int i = 0; i < ctx.packingRows().size(); i++) {
            int currentRow = bodyStartRow + i + 1;
            Row row = getOrCreateRow(sheet, currentRow);
            String[] line = ctx.packingRows().get(i);
            String[] invoiceLine = ctx.lineRows().get(i);
            String idx = getIdxFromLine(invoiceLine, 0, i + 1);
            setCellValue(row, 0, idx + "、");
            setCellValue(row, 1, getLineValueOrEmpty(invoiceLine, 10));
            setCellValue(row, 3, getLineValueOrEmpty(line, 3));
            setCellValue(row, 5, getLineValueOrEmpty(line, 5));
            setCellValue(row, 6, getLineValueOrEmpty(line, 6));

            Row detailRow1 = getOrCreateRow(sheet, currentRow + 1);
            setCellValue(detailRow1, 1, getLineValueOrEmpty(invoiceLine, 3));

            Row detailRow2 = getOrCreateRow(sheet, currentRow + 2);
            setCellValue(detailRow2, 1, "PO:" + getLineValueOrEmpty(line, 2));

            Row detailRow3 = getOrCreateRow(sheet, currentRow + 3);
            setCellValue(detailRow3, 1, "BRAND: " + getLineValueOrEmpty(invoiceLine, 1));
            bodyStartRow = currentRow + 3;
            if (i == ctx.lineRows().size() - 1) {
                bodyEndRow = currentRow + 3;
            }
        }

        var totalQty = sumLine(ctx.lineRows(), 6);
        setCellValue(sheet, bodyEndRow + 2, 1, "Total");
        setCellValue(sheet, bodyEndRow + 2, 3, formatDecimal(totalQty, 2));
        setCellValue(sheet, bodyEndRow + 2, 5, ctx.packingTotalNetWeight());
        setCellValue(sheet, bodyEndRow + 2, 6, ctx.packingTotalGrossWeight());

        setCellValue(sheet, bodyEndRow + 4, 1, "Q.TTL:");
        setCellValue(sheet, bodyEndRow + 5, 1, "G.TTL:  GW:");
        setCellValue(sheet, bodyEndRow + 5, 2, ctx.packingTotalGrossWeight());
        setCellValue(sheet, bodyEndRow + 6, 1, " NW:");
        setCellValue(sheet, bodyEndRow + 6, 2, ctx.packingTotalNetWeight());
    }

    public void fillBulkContractSheet(CustomsDeclarationExportContext ctx, Sheet sheet) {
        if (sheet == null) return;

        setCellValue(sheet, 1, 6, ctx.invoiceNo());
        setCellValue(sheet, 2, 6, ctx.invoiceDate());
        setCellValue(sheet, 2, 2, ctx.sellerNameCn());
        setCellValue(sheet, 3, 2, ctx.sellerNameEn());
        setCellValue(sheet, 4, 2, ctx.sellerAddressEn());
        setCellValue(sheet, 6, 2, ctx.buyerNameEn());

        int bodyStartRow = 11;

        for (int i = 0; i < ctx.lineRows().size(); i++) {
            Row row = getOrCreateRow(sheet, bodyStartRow + i);
            String[] line = ctx.lineRows().get(i);
            setCellValue(row, 1, getLineValueOrEmpty(line, 10));
            setCellValue(row, 2, getLineValue(line, 2));
            setCellValue(row, 3, getLineValue(line, 6));
            setCellValue(row, 4, getLineValue(line, 7));
            setCellValue(row, 5, getLineValue(line, 8));
            setCellValue(row, 7, getLineValue(line, 9));
        }

        var totalQty = sumLine(ctx.lineRows(), 6);
        var totalAmount = sumLine(ctx.lineRows(), 9);
        int totalRow = bodyStartRow + ctx.lineRows().size() + 1;
        setCellValue(sheet, totalRow, 1, "TOTAL");
        setCellValue(sheet, totalRow, 3, formatDecimal(totalQty, 0));
        setCellValue(sheet, totalRow, 4, "PCS");
        setCellValue(sheet, totalRow, 7, formatDecimal(totalAmount, 2));

        setCellValue(sheet, totalRow + 3, 1, "(5)TIME OF SHIPMENT,LOADING PORT & DESTINATION:");
        setCellValue(sheet, totalRow + 4, 1, "    FROM " + ctx.shipFrom() + " TO " + ctx.destination() + " FROM ");
        setCellValue(sheet, totalRow + 5, 1, "(6)INSURANCE:");
        setCellValue(sheet, totalRow + 5, 4, "TO BE EFFECTED BY THE BUYER.");
        setCellValue(sheet, totalRow + 6, 1, "(7)TERMS OF PAYMENT:");
        setCellValue(sheet, totalRow + 6, 4, ctx.paymentMethod());
        setCellValue(sheet, totalRow + 7, 1, "(8)TERMS OF PRICE:");
        setCellValue(sheet, totalRow + 7, 4, ctx.incoterms());
        setCellValue(sheet, totalRow + 9, 1, "SELLERS：");
        setCellValue(sheet, totalRow + 9, 4, "BUYERS:");
        setCellValue(sheet, totalRow + 10, 1, ctx.sellerNameEn());
        setCellValue(sheet, totalRow + 10, 4, ctx.buyerNameEn());
    }

    public void fillDeclareSheet(CustomsDeclarationExportContext ctx, Sheet declareSheet) {
        if (declareSheet == null) return;

        setCellValue(declareSheet, 5, 4, ctx.transportMode());
        setCellValue(declareSheet, 9, 0, ctx.invoiceNo());
        setCellValue(declareSheet, 9, 4, ctx.shipFrom());
        setCellValue(declareSheet, 9, 6, ctx.destination());
        setCellValue(declareSheet, 11, 4, ctx.packingTotalCartonQty());
        setCellValue(declareSheet, 11, 5, ctx.packingTotalGrossWeight());
        setCellValue(declareSheet, 11, 6, ctx.packingTotalNetWeight());
        setCellValue(declareSheet, 11, 9, ctx.incoterms());

        int bodyStartRow = 18;
        int reservedCount = 13;
        shiftFixedAreaIfOverflow(declareSheet, bodyStartRow, reservedCount, ctx.lineRows().size());

        for (int i = 0; i < ctx.lineRows().size(); i++) {
            Row row = getOrCreateRow(declareSheet, bodyStartRow + i);
            String[] line = ctx.lineRows().get(i);
            String idx = getIdxFromLine(line, 0, i + 1);
            setCellValue(row, 0, idx);
            setCellValue(row, 1, getLineValue(line, 4));
            setCellValue(row, 3, getLineValue(line, 1));
            setCellValue(row, 6, getLineValue(line, 6));
            setCellValue(row, 7, getLineValue(line, 7));
            setCellValue(row, 8, getLineValue(line, 8));
            setCellValue(row, 9, getLineValue(line, 9));
            setCellValue(row, 10, ctx.currency());
            setCellValue(row, 11, getLineValue(line, 5));
            setCellValue(row, 12, ctx.destination());
            setCellValue(row, 14, getLineValue(line, 12));
            setCellValue(row, 17, null);
            setCellValue(row, 18, getLineValue(line, 3));
        }
    }

    public void fillImportInvoiceSheet(CustomsDeclarationExportContext ctx, Sheet sheet) {
        if (sheet == null) return;

        setCellValue(sheet, 2, 1, ctx.sellerNameEn());
        setCellValue(sheet, 2, 6, ctx.invoiceNo());
        setCellValue(sheet, 2, 10, ctx.invoiceDate());
        setCellValue(sheet, 3, 1, ctx.sellerAddressEn());
        setCellValue(sheet, 7, 1, ctx.buyerNameEn());
        setCellValue(sheet, 8, 1, ctx.buyerAddressEn());
        setCellValue(sheet, 16, 1, ctx.shipFrom());
        setCellValue(sheet, 16, 4, ctx.destination());
        setCellValue(sheet, 18, 1, null);
        setCellValue(sheet, 18, 4, LocalDate.now().plusDays(19).format(DateTimeFormatter.ofPattern("yyyy-MM-dd")));

        int bodyStartRow = 22;

        for (int i = 0; i < ctx.lineRows().size(); i++) {
            Row row = getOrCreateRow(sheet, bodyStartRow + i);
            String[] line = ctx.lineRows().get(i);
            String idx = getIdxFromLine(line, 0, i + 1);
            setCellValue(row, 2, idx);
            setCellValue(row, 3, getLineValueOrEmpty(line, 1));
            setCellValue(row, 7, getLineValue(line, 6));
            setCellValue(row, 9, getLineValue(line, 8));
            setCellValue(row, 10, getLineValue(line, 9));
        }

        var totalQty = sumLine(ctx.lineRows(), 6);
        var totalAmount = sumLine(ctx.lineRows(), 9);
        int sumIdx = 22 + ctx.lineRows().size() + 1;
        setCellValue(sheet, sumIdx, 3, "TTL:");
        setCellValue(sheet, sumIdx, 7, formatDecimal(totalQty, 0));
        setCellValue(sheet, sumIdx, 10, formatDecimal(totalAmount, 2));
    }

    public void fillImportPackingSheet(CustomsDeclarationExportContext ctx, Sheet sheet) {
        if (sheet == null) return;

        setCellValue(sheet, 2, 1, ctx.sellerNameEn());
        setCellValue(sheet, 2, 6, ctx.invoiceNo());
        setCellValue(sheet, 2, 10, ctx.invoiceDate());
        setCellValue(sheet, 3, 1, ctx.sellerAddressEn());
        setCellValue(sheet, 7, 1, ctx.buyerNameEn());
        setCellValue(sheet, 8, 1, ctx.buyerAddressEn());
        setCellValue(sheet, 16, 1, ctx.shipFrom());
        setCellValue(sheet, 16, 4, ctx.destination());
        setCellValue(sheet, 18, 1, null);
        setCellValue(sheet, 18, 4, LocalDate.now().plusDays(19).format(DateTimeFormatter.ofPattern("yyyy-MM-dd")));

        int bodyStartRow = 22;

        for (int i = 0; i < ctx.packingRows().size(); i++) {
            Row row = getOrCreateRow(sheet, bodyStartRow + i);
            String[] line = ctx.packingRows().get(i);
            String[] invoiceLine = i < ctx.lineRows().size() ? ctx.lineRows().get(i) : null;
            String idx = getIdxFromLine(invoiceLine, 0, i + 1);
            setCellValue(row, 2, idx);
            setCellValue(row, 3, getLineValueOrEmpty(line, 0));
            setCellValue(row, 4, getLineValueOrEmpty(line, 1));
            setCellValue(row, 5, getLineValueOrEmpty(line, 2));
            setCellValue(row, 7, getLineValue(line, 3));
            setCellValue(row, 8, getLineValue(line, 4));
            setCellValue(row, 9, getLineValue(line, 5));
            setCellValue(row, 11, getLineValue(line, 6));
        }

        var totalQty = sumLine(ctx.packingRows(), 3);
        var totalNetWeight = sumLine(ctx.packingRows(), 5);
        var totalGrossWeight = sumLine(ctx.packingRows(), 6);
        int sumIdx = 22 + ctx.lineRows().size() + 1;
        setCellValue(sheet, sumIdx, 3, "TTL:");
        setCellValue(sheet, sumIdx, 7, formatDecimal(totalQty, 0));
        setCellValue(sheet, sumIdx, 9, formatDecimal(totalNetWeight, 2));
        setCellValue(sheet, sumIdx, 11, formatDecimal(totalGrossWeight, 2));
    }

    public void fillImportContractSheet(CustomsDeclarationExportContext ctx, Sheet sheet) {
        if (sheet == null) return;

        setCellValue(sheet, 3, 3, ctx.invoiceNo());
        setCellValue(sheet, 3, 10, ctx.invoiceDate());
        setCellValue(sheet, 5, 2, ctx.sellerNameEn());
        setCellValue(sheet, 5, 7, ctx.buyerNameCn());
        setCellValue(sheet, 7, 2, ctx.sellerNameEn());
        setCellValue(sheet, 9, 3, ctx.buyerNameEn());

        int bodyStartRow = 17;
        int reservedCount = 14;
        int extra = shiftFixedAreaIfOverflow(sheet, bodyStartRow, reservedCount, ctx.lineRows().size());

        for (int i = 0; i < ctx.lineRows().size(); i++) {
            Row row = getOrCreateRow(sheet, bodyStartRow + i);
            String[] line = ctx.lineRows().get(i);
            setCellValue(row, 2, getLineValueOrEmpty(line, 1));
            setCellValue(row, 5, getLineValue(line, 6));
            setCellValue(row, 6, getLineValue(line, 7));
            setCellValue(row, 8, getLineValue(line, 8));
            setCellValue(row, 9, getLineValue(line, 9));
        }

        var contractTotalAmount = sumLine(ctx.lineRows(), 9);
        setCellValue(sheet, 32 + extra, 9, formatDecimal(contractTotalAmount, 2));
    }

    public void fillDeclarationElementSheet(CustomsDeclarationExportContext ctx, Sheet sheet, DeliveryTradeMode tradeMode, DeliveryGoodType goodType) {
        if (sheet == null) return;

        var goods = ctx.cusDeclareGoods();
        if (goods == null || goods.isEmpty()) return;

        if (goodType == DeliveryGoodType.BULK) {
            fillBulkExportDeclarationElementSheet(sheet, goods);
        } else {
            fillMaterialDeclarationElementSheet(sheet, goods);
        }
    }

    private void fillMaterialDeclarationElementSheet(Sheet sheet, List<CusDeclareGood> goods) {
        int startRow = 3;
        for (int i = 0; i < goods.size(); i++) {
            CusDeclareGood good = goods.get(i);
            Row row = sheet.getRow(startRow + i);
            if (row == null) row = sheet.createRow(startRow + i);

            setCellValue(row, 0, String.valueOf(i + 1));
            setCellValue(row, 1, good.getGdsHsCode());
            setCellValue(row, 2, good.getGdsName());
            setCellValue(row, 3, good.getDeclarationElement());
            setCellValue(row, 4, good.getDeclUnit());
            setCellValue(row, 5, good.getDestPlaceCode());
        }
    }

    private void fillBulkExportDeclarationElementSheet(Sheet sheet, List<CusDeclareGood> goods) {
        int currentRow = 1;
        for (int i = 0; i < goods.size(); i++) {
            CusDeclareGood good = goods.get(i);

            setCellValue(sheet, currentRow, 1, "申报要素 第" + (i + 1) + "项：" + (good.getDeclQty() != null ? good.getDeclQty().intValue() : "") + "件");
            currentRow++;

            setCellValue(sheet, currentRow, 1, "HS编码:");
            setCellValue(sheet, currentRow, 2, good.getGdsHsCode());
            currentRow++;

            setCellValue(sheet, currentRow, 1, "1：中文品名：");
            setCellValue(sheet, currentRow, 2, good.getGdsName());
            currentRow++;

            String declarationElement = good.getDeclarationElement();
            if (declarationElement != null && !declarationElement.isBlank()) {
                String[] elements = declarationElement.split("\n");
                for (String s : elements) {
                    String element = s.trim();
                    if (!element.isEmpty()) {
                        setCellValue(sheet, currentRow, 1, element.split(";")[0] + ";");
                        String[] parts = element.split(";");
                        if (parts.length > 1) {
                            setCellValue(sheet, currentRow, 2, parts[1].trim());
                        }
                        currentRow++;
                    }
                }
            }

            currentRow += 2;
        }
    }

    private int shiftFixedAreaIfOverflow(Sheet sheet, int bodyStartRow, int reservedCount, int actualCount) {
        int extra = Math.max(0, actualCount - reservedCount);
        if (extra <= 0) return 0;
        int fixedStartRow = bodyStartRow + reservedCount;
        sheet.shiftRows(fixedStartRow, sheet.getLastRowNum(), extra, true, false);
        return extra;
    }

    private void writeTableRows(Sheet sheet, int startRow, int dataStartCol, List<String[]> rows, int maxCols, Integer indexCol) {
        for (int i = 0; i < rows.size(); i++) {
            Row row = sheet.getRow(startRow + i);
            if (row == null) row = sheet.createRow(startRow + i);
            if (indexCol != null) {
                setCellValue(row, indexCol, String.valueOf(i + 1));
            }
            String[] line = rows.get(i);
            for (int c = 0; c < line.length && c < maxCols; c++) {
                setCellValue(row, dataStartCol + c, line[c]);
            }
        }
    }

    private BigDecimal sumLine(List<String[]> rows, int colIndex) {
        BigDecimal total = BigDecimal.ZERO;
        for (String[] line : rows) {
            if (line.length <= colIndex) continue;
            String v = line[colIndex];
            if (v == null || v.isBlank()) continue;
            total = total.add(new BigDecimal(v.trim()));
        }
        return total;
    }

    private void setCellValue(Sheet sheet, int rowIndex, int colIndex, String value) {
        Row row = sheet.getRow(rowIndex);
        if (row == null) row = sheet.createRow(rowIndex);
        setCellValue(row, colIndex, value);
    }

    private void setCellValue(Row row, int colIndex, String value) {
        Cell cell = row.getCell(colIndex);
        if (cell == null) cell = row.createCell(colIndex);
        cell.setCellValue(value != null ? value : "");
    }

    public String formatDecimal(BigDecimal value, int scale) {
        if (value == null || value.compareTo(BigDecimal.ZERO) == 0) return null;
        return value.setScale(scale, RoundingMode.HALF_UP).toPlainString();
    }

    public String getUnitLabel(String unitCode) {
        if (unitCode == null || unitCode.isBlank()) return null;
        String label = dictionaryReader.getLabelIfExist("MaterialUnit", unitCode);
        return label != null && !label.isBlank() ? label : unitCode;
    }

    private String getLineValue(String[] line, int index) {
        if (line == null || index < 0 || index >= line.length) return null;
        return line[index];
    }

    private String getLineValueOrEmpty(String[] line, int index) {
        String value = getLineValue(line, index);
        return value != null ? value : "";
    }

    private String getIdxFromLine(String[] line, int index) {
        String idx = getLineValue(line, index);
        return idx != null && !idx.isBlank() ? idx : null;
    }

    private String getIdxFromLine(String[] line, int index, int fallbackIndex) {
        String idx = getIdxFromLine(line, index);
        return idx != null ? idx : String.valueOf(fallbackIndex);
    }

    private Row getOrCreateRow(Sheet sheet, int rowIndex) {
        Row row = sheet.getRow(rowIndex);
        return row != null ? row : sheet.createRow(rowIndex);
    }
}