package com.billing.service;

import com.billing.model.Bill;
import com.billing.model.BillItem;
import com.google.zxing.BarcodeFormat;
import com.google.zxing.client.j2se.MatrixToImageWriter;
import com.google.zxing.common.BitMatrix;
import com.google.zxing.qrcode.QRCodeWriter;
import com.itextpdf.text.*;
import com.itextpdf.text.pdf.PdfPCell;
import com.itextpdf.text.pdf.PdfPTable;
import com.itextpdf.text.pdf.PdfWriter;

import java.io.ByteArrayOutputStream;
import java.io.FileOutputStream;
import java.text.SimpleDateFormat;

/**
 * PDFGenerator - Generates a professional GST invoice PDF using iTextPDF.
 * Also embeds a QR code via ZXing for quick receipt verification.
 * Demonstrates: Static utility class, Method decomposition.
 */
public class PDFGenerator {

    private static final String COMPANY_NAME    = "SUPER STORE PVT. LTD.";
    private static final String COMPANY_ADDR    = "123 Commerce Road, Tech City - 400001";
    private static final String COMPANY_PHONE   = "Phone: +91-98765-43210";
    private static final String COMPANY_GSTIN   = "GSTIN: 22AAAAA0000A1Z5";
    private static final String COMPANY_EMAIL   = "Email: billing@superstore.com";

    private static final BaseColor ACCENT       = new BaseColor(41, 128, 185);
    private static final BaseColor LIGHT_GRAY   = new BaseColor(236, 240, 241);

    /** Main entry point – generates receipt PDF at the given file path. */
    public static void generateReceipt(Bill bill, String filePath) {
        Document doc = new Document(PageSize.A4, 36, 36, 36, 36);
        FileOutputStream fos = null;
        try {
            fos = new FileOutputStream(filePath);
            PdfWriter.getInstance(doc, fos);
            doc.open();

            addHeader(doc);
            addReceiptMeta(doc, bill);
            doc.add(Chunk.NEWLINE);
            addItemsTable(doc, bill);
            doc.add(Chunk.NEWLINE);
            addTotalsTable(doc, bill);
            doc.add(Chunk.NEWLINE);
            addQRCode(doc, bill);
            addFooter(doc);

        } catch (Exception e) {
            e.printStackTrace();
            throw new RuntimeException("PDF generation failed: " + e.getMessage(), e);
        } finally {
            // CRITICAL: doc.close() finalizes the PDF — without this the file is corrupt
            if (doc.isOpen()) {
                doc.close(); // also flushes and closes the underlying FileOutputStream
            } else if (fos != null) {
                try { fos.close(); } catch (Exception ignored) {}
            }
        }
    }

    // ─── Sections ────────────────────────────────────────────────────────────────

    private static void addHeader(Document doc) throws DocumentException {
        Font bigBold = FontFactory.getFont(FontFactory.HELVETICA_BOLD, 20, ACCENT);
        Font small   = FontFactory.getFont(FontFactory.HELVETICA, 10, BaseColor.DARK_GRAY);

        Paragraph company = new Paragraph(COMPANY_NAME, bigBold);
        company.setAlignment(Element.ALIGN_CENTER);
        doc.add(company);

        for (String line : new String[]{COMPANY_ADDR, COMPANY_PHONE, COMPANY_EMAIL, COMPANY_GSTIN}) {
            Paragraph p = new Paragraph(line, small);
            p.setAlignment(Element.ALIGN_CENTER);
            doc.add(p);
        }

        // Horizontal rule
        doc.add(new Paragraph("\n"));
        PdfPTable rule = new PdfPTable(1);
        rule.setWidthPercentage(100);
        PdfPCell ruleCell = new PdfPCell();
        ruleCell.setBackgroundColor(ACCENT);
        ruleCell.setFixedHeight(3f);
        ruleCell.setBorder(Rectangle.NO_BORDER);
        rule.addCell(ruleCell);
        doc.add(rule);
        doc.add(Chunk.NEWLINE);

        Font invFont = FontFactory.getFont(FontFactory.HELVETICA_BOLD, 14, BaseColor.WHITE);
        PdfPTable title = new PdfPTable(1);
        title.setWidthPercentage(100);
        PdfPCell titleCell = new PdfPCell(new Phrase("TAX INVOICE / RECEIPT", invFont));
        titleCell.setBackgroundColor(ACCENT);
        titleCell.setHorizontalAlignment(Element.ALIGN_CENTER);
        titleCell.setPadding(6f);
        titleCell.setBorder(Rectangle.NO_BORDER);
        title.addCell(titleCell);
        doc.add(title);
        doc.add(Chunk.NEWLINE);
    }

    private static void addReceiptMeta(Document doc, Bill bill) throws DocumentException {
        Font bold  = FontFactory.getFont(FontFactory.HELVETICA_BOLD, 11, BaseColor.DARK_GRAY);
        Font plain = FontFactory.getFont(FontFactory.HELVETICA, 11, BaseColor.DARK_GRAY);

        PdfPTable meta = new PdfPTable(2);
        meta.setWidthPercentage(100);

        // Left column: customer info
        StringBuilder custInfo = new StringBuilder();
        if (bill.getCustomer() != null) {
            custInfo.append("Bill To:\n")
                    .append(bill.getCustomer().getName()).append("\n")
                    .append("Mobile: ").append(bill.getCustomer().getMobile()).append("\n");
            if (bill.getCustomer().getEmail() != null && !bill.getCustomer().getEmail().isEmpty()) {
                custInfo.append("Email: ").append(bill.getCustomer().getEmail());
            }
        }
        PdfPCell leftCell = new PdfPCell(new Phrase(custInfo.toString(), plain));
        leftCell.setBorder(Rectangle.NO_BORDER);
        meta.addCell(leftCell);

        // Right column: bill details
        String date = new SimpleDateFormat("dd-MMM-yyyy  HH:mm").format(bill.getDate());
        PdfPCell rightCell = new PdfPCell(new Phrase(
                "Receipt No: " + bill.getReceiptNo() + "\nDate: " + date, bold));
        rightCell.setBorder(Rectangle.NO_BORDER);
        rightCell.setHorizontalAlignment(Element.ALIGN_RIGHT);
        meta.addCell(rightCell);

        doc.add(meta);
    }

    private static void addItemsTable(Document doc, Bill bill) throws DocumentException {
        Font hFont  = FontFactory.getFont(FontFactory.HELVETICA_BOLD, 11, BaseColor.WHITE);
        Font rFont  = FontFactory.getFont(FontFactory.HELVETICA, 10, BaseColor.DARK_GRAY);

        PdfPTable table = new PdfPTable(7);
        table.setWidthPercentage(100);
        table.setWidths(new float[]{0.5f, 3f, 1f, 1.5f, 1f, 1f, 1.5f});

        // Header
        for (String h : new String[]{"#", "Item / Service", "Qty", "Unit Price", "Tax%", "Disc%", "Total"}) {
            PdfPCell cell = new PdfPCell(new Phrase(h, hFont));
            cell.setBackgroundColor(ACCENT);
            cell.setHorizontalAlignment(Element.ALIGN_CENTER);
            cell.setPadding(5f);
            cell.setBorder(Rectangle.NO_BORDER);
            table.addCell(cell);
        }

        // Rows
        int idx = 1;
        for (BillItem item : bill.getItems()) {
            BaseColor rowBg = (idx % 2 == 0) ? LIGHT_GRAY : BaseColor.WHITE;
            addItemRow(table, rFont, rowBg, idx++, item);
        }

        doc.add(table);
    }

    private static void addItemRow(PdfPTable t, Font f, BaseColor bg, int idx, BillItem item) {
        String[] vals = {
            String.valueOf(idx),
            item.getProductName(),
            String.valueOf(item.getQuantity()),
            String.format("%.2f", item.getPrice()),
            String.format("%.1f%%", item.getTaxPercent()),
            String.format("%.1f%%", item.getDiscountPercent()),
            String.format("%.2f", item.getTotal())
        };
        int[] aligns = {Element.ALIGN_CENTER, Element.ALIGN_LEFT, Element.ALIGN_CENTER,
                        Element.ALIGN_RIGHT, Element.ALIGN_CENTER, Element.ALIGN_CENTER, Element.ALIGN_RIGHT};
        for (int i = 0; i < vals.length; i++) {
            PdfPCell cell = new PdfPCell(new Phrase(vals[i], f));
            cell.setBackgroundColor(bg);
            cell.setHorizontalAlignment(aligns[i]);
            cell.setPadding(4f);
            cell.setBorder(Rectangle.NO_BORDER);
            t.addCell(cell);
        }
    }

    private static void addTotalsTable(Document doc, Bill bill) throws DocumentException {
        Font bold  = FontFactory.getFont(FontFactory.HELVETICA_BOLD, 12, BaseColor.DARK_GRAY);
        Font big   = FontFactory.getFont(FontFactory.HELVETICA_BOLD, 14, ACCENT);
        Font plain = FontFactory.getFont(FontFactory.HELVETICA, 11, BaseColor.DARK_GRAY);

        PdfPTable t = new PdfPTable(2);
        t.setWidthPercentage(50);
        t.setHorizontalAlignment(Element.ALIGN_RIGHT);

        addTotalRow(t, "Subtotal",       String.format("Rs %.2f", bill.getSubtotal()),        plain, bold, BaseColor.WHITE);
        addTotalRow(t, "GST Tax",        String.format("Rs %.2f", bill.getTaxAmount()),         plain, bold, LIGHT_GRAY);
        addTotalRow(t, "Discount",       String.format("- Rs %.2f", bill.getDiscountAmount()),  plain, bold, BaseColor.WHITE);
        addTotalRow(t, "Grand Total",    String.format("Rs %.2f", bill.getGrandTotal()),         big,  big,  new BaseColor(209, 236, 241));

        doc.add(t);
    }

    private static void addTotalRow(PdfPTable t, String label, String value, Font lFont, Font vFont, BaseColor bg) {
        PdfPCell lc = new PdfPCell(new Phrase(label, lFont));
        lc.setBackgroundColor(bg); lc.setPadding(4f); lc.setBorder(Rectangle.NO_BORDER);
        lc.setHorizontalAlignment(Element.ALIGN_RIGHT);

        PdfPCell vc = new PdfPCell(new Phrase(value, vFont));
        vc.setBackgroundColor(bg); vc.setPadding(4f); vc.setBorder(Rectangle.NO_BORDER);
        vc.setHorizontalAlignment(Element.ALIGN_RIGHT);

        t.addCell(lc);
        t.addCell(vc);
    }

    private static void addQRCode(Document doc, Bill bill) throws DocumentException {
        try {
            String qrData = "Receipt:" + bill.getReceiptNo() +
                            " | Customer:" + (bill.getCustomer() != null ? bill.getCustomer().getName() : "N/A") +
                            " | Total:Rs" + String.format("%.2f", bill.getGrandTotal());

            QRCodeWriter qrWriter = new QRCodeWriter();
            BitMatrix bm = qrWriter.encode(qrData, BarcodeFormat.QR_CODE, 120, 120);
            ByteArrayOutputStream baos = new ByteArrayOutputStream();
            MatrixToImageWriter.writeToStream(bm, "PNG", baos);

            Image qr = Image.getInstance(baos.toByteArray());
            qr.setAlignment(Element.ALIGN_CENTER);
            qr.scaleToFit(100, 100);
            doc.add(qr);

            Font caption = FontFactory.getFont(FontFactory.HELVETICA, 8, BaseColor.GRAY);
            Paragraph p = new Paragraph("Scan to verify receipt", caption);
            p.setAlignment(Element.ALIGN_CENTER);
            doc.add(p);
        } catch (Exception e) {
            // QR generation is optional - don't crash
            e.printStackTrace();
        }
    }

    private static void addFooter(Document doc) throws DocumentException {
        doc.add(Chunk.NEWLINE);
        PdfPTable rule = new PdfPTable(1);
        rule.setWidthPercentage(100);
        PdfPCell ruleCell = new PdfPCell();
        ruleCell.setBackgroundColor(ACCENT);
        ruleCell.setFixedHeight(2f);
        ruleCell.setBorder(Rectangle.NO_BORDER);
        rule.addCell(ruleCell);
        doc.add(rule);

        Font footerFont = FontFactory.getFont(FontFactory.HELVETICA_OBLIQUE, 11, BaseColor.DARK_GRAY);
        Paragraph footer = new Paragraph("Thank you for your business! Visit us again.", footerFont);
        footer.setAlignment(Element.ALIGN_CENTER);
        doc.add(footer);

        Font tiny = FontFactory.getFont(FontFactory.HELVETICA, 8, BaseColor.GRAY);
        Paragraph generated = new Paragraph(
                "This is a computer-generated receipt and does not require a signature.", tiny);
        generated.setAlignment(Element.ALIGN_CENTER);
        doc.add(generated);
    }
}
