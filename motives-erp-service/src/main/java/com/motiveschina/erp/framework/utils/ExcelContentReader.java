package com.motiveschina.erp.framework.utils;

import org.apache.poi.hssf.usermodel.HSSFClientAnchor;
import org.apache.poi.hssf.usermodel.HSSFPatriarch;
import org.apache.poi.hssf.usermodel.HSSFPicture;
import org.apache.poi.hssf.usermodel.HSSFSheet;
import org.apache.poi.hssf.usermodel.HSSFWorkbook;
import org.apache.poi.poifs.filesystem.FileMagic;
import org.apache.poi.ss.usermodel.Cell;
import org.apache.poi.ss.usermodel.CellType;
import org.apache.poi.ss.usermodel.DataFormatter;
import org.apache.poi.ss.usermodel.PictureData;
import org.apache.poi.ss.usermodel.Row;
import org.apache.poi.ss.usermodel.Sheet;
import org.apache.poi.ss.usermodel.Workbook;
import org.apache.poi.ss.util.CellRangeAddress;
import org.apache.poi.xssf.usermodel.XSSFClientAnchor;
import org.apache.poi.xssf.usermodel.XSSFDrawing;
import org.apache.poi.xssf.usermodel.XSSFPicture;
import org.apache.poi.xssf.usermodel.XSSFSheet;
import org.apache.poi.xssf.usermodel.XSSFWorkbook;

import java.io.IOException;
import java.io.InputStream;
import java.util.ArrayList;
import java.util.List;

@Deprecated
public final class ExcelContentReader {

    private static final DataFormatter DATA_FORMATTER = new DataFormatter();

    private ExcelContentReader() {
    }

    public static List<ExcelSheetContent> read(InputStream inputStream) throws IOException {
        Workbook workbook = createWorkbook(inputStream);
        try {
            List<ExcelSheetContent> result = new ArrayList<>();
            int numberOfSheets = workbook.getNumberOfSheets();
            for (int i = 0; i < numberOfSheets; i++) {
                Sheet sheet = workbook.getSheetAt(i);
                ExcelSheetContent content = readSheet(sheet);
                result.add(content);
            }
            return result;
        } finally {
            workbook.close();
        }
    }

    private static Workbook createWorkbook(InputStream inputStream) throws IOException {
        InputStream peeked = FileMagic.prepareToCheckMagic(inputStream);
        FileMagic magic = FileMagic.valueOf(peeked);
        if (magic == FileMagic.OLE2) {
            return new HSSFWorkbook(peeked);
        }
        if (magic == FileMagic.OOXML) {
            return new XSSFWorkbook(peeked);
        }
        throw new IllegalArgumentException("不支持的 Excel 格式，仅支持 .xls 或 .xlsx");
    }

    private static ExcelSheetContent readSheet(Sheet sheet) {
        String sheetName = sheet.getSheetName();
        ExcelSheetContent content = new ExcelSheetContent(sheetName);
        content.setTextRows(readSheetText(sheet));
        content.setImages(readSheetImages(sheet));
        return content;
    }

    private static List<List<String>> readSheetText(Sheet sheet) {
        List<List<String>> rows = new ArrayList<>();
        int firstRow = sheet.getFirstRowNum();
        int lastRow = sheet.getLastRowNum();
        if (lastRow < firstRow) {
            return rows;
        }
        List<CellRangeAddress> mergedRegions = sheet.getMergedRegions();
        for (int r = firstRow; r <= lastRow; r++) {
            Row row = sheet.getRow(r);
            List<String> cellValues = new ArrayList<>();
            if (row == null) {
                continue;
            }
            int lastCol = row.getLastCellNum() <= 0 ? -1 : row.getLastCellNum() - 1;
            for (int c = 0; c <= lastCol; c++) {
                String value = getCellValueAsString(sheet, r, c, mergedRegions);
                if ("".equals(value)) {
                    continue;
                }
                if (!cellValues.isEmpty()) {
                    String prev = cellValues.get(cellValues.size() - 1);
                    if (prev != null && prev.equals(value)) {
                        continue;
                    }
                }
                cellValues.add(value);
            }
            List<String> trimmed = trimRowBlanks(cellValues);
            if (!trimmed.isEmpty() && !isRowBlank(trimmed)) {
                rows.add(trimmed);
            }
        }
        return rows;
    }

    /** 去掉行首、行尾的空白单元格，减少空位存储，中间空白保留以维持列对应关系 */
    private static List<String> trimRowBlanks(List<String> row) {
        if (row == null || row.isEmpty()) {
            return new ArrayList<>();
        }
        int start = 0;
        while (start < row.size() && isCellBlank(row.get(start))) {
            start++;
        }
        int end = row.size() - 1;
        while (end >= start && isCellBlank(row.get(end))) {
            end--;
        }
        if (start > end) {
            return new ArrayList<>();
        }
        return new ArrayList<>(row.subList(start, end + 1));
    }

    private static boolean isCellBlank(String cell) {
        return cell == null || cell.trim().isEmpty();
    }

    private static boolean isRowBlank(List<String> cellValues) {
        if (cellValues == null || cellValues.isEmpty()) {
            return true;
        }
        for (String cell : cellValues) {
            if (cell != null && !cell.trim().isEmpty()) {
                return false;
            }
        }
        return true;
    }

    private static String getCellValueAsString(Sheet sheet,  int rowIndex, int colIndex,
                                               List<CellRangeAddress> mergedRegions) {
        int actualRow = rowIndex;
        int actualCol = colIndex;
        for (CellRangeAddress region : mergedRegions) {
            if (region.isInRange(rowIndex, colIndex)) {
                actualRow = region.getFirstRow();
                actualCol = region.getFirstColumn();
                break;
            }
        }
        Row targetRow = sheet.getRow(actualRow);
        if (targetRow == null) {
            return "";
        }
        Cell cell = targetRow.getCell(actualCol);
        if (cell == null) {
            return "";
        }
        CellType type = cell.getCellType();
        if (type == CellType.BLANK) {
            return "";
        }
        if (type == CellType.STRING) {
            String s = cell.getStringCellValue();
            return s == null ? "" : s;
        }
        if (type == CellType.NUMERIC) {
            return DATA_FORMATTER.formatCellValue(cell);
        }
        if (type == CellType.BOOLEAN) {
            return String.valueOf(cell.getBooleanCellValue());
        }
        if (type == CellType.FORMULA) {
            try {
                return DATA_FORMATTER.formatCellValue(cell);
            } catch (Exception e) {
                return cell.getCellFormula();
            }
        }
        if (type == CellType.ERROR) {
            return "";
        }
        return "";
    }

    private static List<ExcelSheetImageInfo> readSheetImages(Sheet sheet) {
        List<ExcelSheetImageInfo> list = new ArrayList<>();
        if (sheet instanceof XSSFSheet) {
            readXSSFSheetImages((XSSFSheet) sheet, list);
        } else if (sheet instanceof HSSFSheet) {
            readHSSFSheetImages((HSSFSheet) sheet, list);
        }
        return list;
    }

    private static void readXSSFSheetImages(XSSFSheet sheet, List<ExcelSheetImageInfo> out) {
        XSSFDrawing drawing = sheet.getDrawingPatriarch();
        if (drawing == null) {
            return;
        }
        for (org.apache.poi.xssf.usermodel.XSSFShape shape : drawing.getShapes()) {
            if (shape instanceof XSSFPicture) {
                XSSFPicture picture = (XSSFPicture) shape;
                PictureData pictureData = picture.getPictureData();
                if (pictureData != null) {
                    byte[] data = pictureData.getData();
                    String contentType = pictureData.getMimeType();
                    Integer row = null;
                    Integer col = null;
                    if (picture.getAnchor() instanceof XSSFClientAnchor) {
                        XSSFClientAnchor anchor = (XSSFClientAnchor) picture.getAnchor();
                        row = anchor.getRow1();
                        col = (int) anchor.getCol1();
                    }
                    out.add(new ExcelSheetImageInfo(data, contentType, row, col));
                }
            }
        }
    }

    private static void readHSSFSheetImages(HSSFSheet sheet, List<ExcelSheetImageInfo> out) {
        HSSFPatriarch patriarch = sheet.getDrawingPatriarch();
        if (patriarch == null) {
            return;
        }
        for (Object child : patriarch.getChildren()) {
            if (child instanceof HSSFPicture) {
                HSSFPicture picture = (HSSFPicture) child;
                PictureData pictureData = picture.getPictureData();
                if (pictureData != null) {
                    byte[] data = pictureData.getData();
                    String contentType = pictureData.getMimeType();
                    Integer row = null;
                    Integer col = null;
                    if (picture.getClientAnchor() instanceof HSSFClientAnchor) {
                        HSSFClientAnchor anchor = picture.getClientAnchor();
                        row = anchor.getRow1();
                        col = (int) anchor.getCol1();
                    }
                    out.add(new ExcelSheetImageInfo(data, contentType, row, col));
                }
            }
        }
    }


}
