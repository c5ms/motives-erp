package com.motiveschina.erp.application.service.support;

import com.motiveschina.erp.domain.financial.Invoice;
import com.motiveschina.erp.domain.financial.InvoiceItem;
import org.apache.pdfbox.pdmodel.PDDocument;
import org.apache.pdfbox.text.PDFTextStripper;

import java.io.ByteArrayInputStream;
import java.io.File;
import java.io.IOException;
import java.math.BigDecimal;
import java.nio.file.Files;
import java.time.LocalDate;
import java.util.ArrayList;
import java.util.List;
import java.util.regex.Matcher;
import java.util.regex.Pattern;

/**
 * 电子发票 PDF 文本解析，产出领域实体 {@link Invoice} 与 {@link InvoiceItem}（未持久化前 invoice 关联为空）。
 */
public final class InvoicePdfParser {

    public record InvoicePdfParseResult(Invoice invoice, List<InvoiceItem> items) {
    }

    private static String preProcessText(String text) {
        text = text.replaceAll("　", " ");
        String[] lines = text.split("\\r?\\n");
        StringBuilder sb = new StringBuilder();
        for (String line : lines) {
            String processedLine = line.trim().replaceAll(" +", " ");
            sb.append(processedLine).append("\n");
        }
        return sb.toString();
    }

    private static final Pattern INVOICE_NO_PATTERN = Pattern.compile("发票号码：\\s*(\\d+)");
    private static final Pattern INVOICE_DATE_PATTERN = Pattern.compile("开票日期：\\s*(\\d{4}年\\d{2}月\\d{2}日)");
    /** 票面「名称：」按出现顺序：第 1 个为购买方名称，第 2 个为销售方名称（与「买/售」拆行排版无关） */
    private static final Pattern NAME_AFTER_COLON_PATTERN = Pattern.compile("名称：([^\\s　]+)");
    private static final Pattern CREDIT_CODE_PATTERN = Pattern.compile("统一社会信用代码/纳税人识别号：([0-9A-Z]+)");
    private static final Pattern ITEM_HEADER_PATTERN = Pattern.compile("项目名称\\s+规格型号\\s+单\\s*位\\s+数\\s*量\\s+单\\s*价\\s+金\\s*额\\s+税率/征收率\\s+税\\s*额");
    private static final Pattern TOTAL_PRICE_TAX_PATTERN = Pattern.compile("价税合计.*?（小写）¥\\s*(\\d+\\.\\d+)");
    private static final Pattern CHINESE_DATE_PATTERN = Pattern.compile("(\\d{4})年(\\d{2})月(\\d{2})日");

    public static InvoicePdfParseResult parseInvoicePdf(byte[] pdfBytes) throws IOException {
        String rawText;
        try (PDDocument document = PDDocument.load(new ByteArrayInputStream(pdfBytes))) {
            PDFTextStripper stripper = new PDFTextStripper();
            stripper.setSortByPosition(true);
            rawText = stripper.getText(document);
        }
        return parseFromRawText(rawText);
    }

    private static InvoicePdfParseResult parseFromRawText(String rawText) {
        if (rawText.isBlank()) {
            throw new RuntimeException("PDF文本提取为空");
        }
        String pdfText = preProcessText(rawText);

        Invoice invoice = new Invoice();

        Matcher invoiceNoMatcher = INVOICE_NO_PATTERN.matcher(pdfText);
        if (invoiceNoMatcher.find()) {
            invoice.setInvoiceNo(invoiceNoMatcher.group(1));
        }
        Matcher invoiceDateMatcher = INVOICE_DATE_PATTERN.matcher(pdfText);
        if (invoiceDateMatcher.find()) {
            invoice.setInvoiceDate(parseChineseInvoiceDate(invoiceDateMatcher.group(1)));
        }

        Matcher nameMatcher = NAME_AFTER_COLON_PATTERN.matcher(pdfText);
        if (nameMatcher.find()) {
            invoice.setBuyName(nameMatcher.group(1).trim());
        }
        if (nameMatcher.find()) {
            invoice.setSellName(nameMatcher.group(1).trim());
        }

        Matcher creditCodeMatcher = CREDIT_CODE_PATTERN.matcher(pdfText);
        int codeCount = 0;
        while (creditCodeMatcher.find()) {
            codeCount++;
            if (codeCount == 1) {
                invoice.setBuyNo(creditCodeMatcher.group(1));
            } else if (codeCount == 2) {
                invoice.setSellNo(creditCodeMatcher.group(1));
                break;
            }
        }

        List<InvoiceItem> itemList = parseInvoiceItems(pdfText);
        for (InvoiceItem item : itemList) {
            item.setInvoice(invoice);
        }
        BigDecimal sumAmount = BigDecimal.ZERO;
        BigDecimal sumTax = BigDecimal.ZERO;
        for (InvoiceItem item : itemList) {
            if (item.getAmount() != null) {
                sumAmount = sumAmount.add(item.getAmount());
            }
            if (item.getTax() != null) {
                sumTax = sumTax.add(item.getTax());
            }
        }
        invoice.setAmount(sumAmount);
        invoice.setTax(sumTax);

        Matcher totalMatcher = TOTAL_PRICE_TAX_PATTERN.matcher(pdfText);
        if (totalMatcher.find()) {
            BigDecimal total = parseDecimal(totalMatcher.group(1));
            invoice.setTotalPrice(total);
            invoice.setSurplusAmount(total);
        }
        return new InvoicePdfParseResult(invoice, itemList);
    }

    private static List<InvoiceItem> parseInvoiceItems(String pdfText) {
        List<InvoiceItem> itemList = new ArrayList<>();
        Matcher headerMatcher = ITEM_HEADER_PATTERN.matcher(pdfText);
        if (!headerMatcher.find()) {
            return itemList;
        }

        String itemContent = pdfText.substring(headerMatcher.end());
        String[] lines = itemContent.split("\\r?\\n");

        for (String line : lines) {
            line = line.trim();
            if (line.isBlank() || line.contains("合 计") || line.contains("价税合计") ||
                line.contains("备 注") || line.contains("开票人") || line.contains("下载次数")) {
                continue;
            }

            String[] fields = line.split(" ");
            if (fields.length != 7 && fields.length != 8) {
                continue;
            }

            InvoiceItem item = new InvoiceItem();
            int index = 0;
            item.setName(fields[index++]);
            if (fields.length == 7) {
                item.setSize("");
            } else {
                item.setSize(fields[index++]);
            }
            item.setUnit(index < fields.length ? fields[index++] : "");
            BigDecimal qty = parseDecimal(index < fields.length ? fields[index++] : "");
            item.setNumber(qty);
            BigDecimal unitPrice = parseDecimal(index < fields.length ? fields[index++] : "");
            item.setPrice(unitPrice);
            BigDecimal lineAmount = parseDecimal(index < fields.length ? fields[index++] : "");
            item.setAmount(lineAmount);
            String rateStr = index < fields.length ? fields[index++] : "";
            item.setRate(parseDecimal(rateStr.replace("%", "").replace("％", "")));
            item.setTax(parseDecimal(index < fields.length ? fields[index++] : ""));
            item.setSurplusQty(qty);
            item.setSurplusAmount(lineAmount);

            if (lineAmount.signum() == 0) {
                continue;
            }
            itemList.add(item);
        }
        return itemList;
    }

    private static LocalDate parseChineseInvoiceDate(String raw) {
        if (raw == null || raw.isBlank()) {
            return null;
        }
        Matcher m = CHINESE_DATE_PATTERN.matcher(raw.trim());
        if (!m.find()) {
            return null;
        }
        try {
            return LocalDate.of(
                Integer.parseInt(m.group(1)),
                Integer.parseInt(m.group(2)),
                Integer.parseInt(m.group(3)));
        } catch (Exception e) {
            return null;
        }
    }

    private static BigDecimal parseDecimal(String s) {
        if (s == null || s.isBlank()) {
            return BigDecimal.ZERO;
        }
        String t = s.trim().replace(",", "").replace("%", "").replace("％", "");
        try {
            return new BigDecimal(t);
        } catch (Exception e) {
            return BigDecimal.ZERO;
        }
    }

//    public static void main(String[] args) {
//        try {
//            File pdfFile = new File("C:\\Users\\Lenovo\\Desktop\\MP245000096伟星18634929.pdf");
//            InvoicePdfParseResult result = parseInvoicePdf(pdfFile);
//            Invoice invoice = result.invoice();
//            System.out.println("===== 发票基础信息 =====");
//            System.out.println("发票号码：" + invoice.getInvoiceNo());
//            System.out.println("开票日期：" + invoice.getInvoiceDate());
//            System.out.println("购买方名称：" + invoice.getBuyName());
//            System.out.println("购买方税号：" + invoice.getBuyNo());
//            System.out.println("销售方名称：" + invoice.getSellName());
//            System.out.println("销售方税号：" + invoice.getSellNo());
//            System.out.println("价税合计：" + invoice.getTotalPrice());
//
//            System.out.println("\n===== 发票明细 =====");
//            List<InvoiceItem> items = result.items();
//            for (int i = 0; i < items.size(); i++) {
//                InvoiceItem item = items.get(i);
//                System.out.println("第" + (i + 1) + "条明细：");
//                System.out.println("项目名称：" + item.getName());
//                System.out.println("规格型号：【" + item.getSize() + "】");
//                System.out.println("单位：" + item.getUnit());
//                System.out.println("数量：" + item.getNumber());
//                System.out.println("单价：" + item.getPrice());
//                System.out.println("金额：" + item.getAmount());
//                System.out.println("税率：" + item.getRate());
//                System.out.println("税额：" + item.getTax());
//                System.out.println("------------------------");
//            }
//        } catch (Exception e) {
//            e.printStackTrace();
//        }
//    }
}
