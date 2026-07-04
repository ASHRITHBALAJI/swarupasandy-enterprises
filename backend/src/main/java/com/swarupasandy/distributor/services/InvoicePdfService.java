package com.swarupasandy.distributor.services;

import com.itextpdf.io.font.constants.StandardFonts;
import com.itextpdf.kernel.colors.DeviceRgb;
import com.itextpdf.kernel.colors.ColorConstants;
import com.itextpdf.kernel.font.PdfFont;
import com.itextpdf.kernel.font.PdfFontFactory;
import com.itextpdf.kernel.pdf.PdfDocument;
import com.itextpdf.kernel.pdf.PdfWriter;
import com.itextpdf.layout.Document;
import com.itextpdf.layout.element.Cell;
import com.itextpdf.layout.element.Paragraph;
import com.itextpdf.layout.element.Table;
import com.itextpdf.layout.properties.HorizontalAlignment;
import com.itextpdf.layout.properties.TextAlignment;
import com.itextpdf.layout.properties.VerticalAlignment;
import com.itextpdf.layout.borders.SolidBorder;
import com.itextpdf.layout.borders.Border;
import com.swarupasandy.distributor.entities.Invoice;
import com.swarupasandy.distributor.entities.InvoiceItem;
import com.swarupasandy.distributor.repositories.InvoiceRepository;
import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Service;

import java.io.ByteArrayOutputStream;
import java.math.BigDecimal;
import java.math.RoundingMode;
import java.time.format.DateTimeFormatter;
import java.util.HashMap;
import java.util.Map;

@Service
@RequiredArgsConstructor
public class InvoicePdfService {

    private final InvoiceRepository invoiceRepository;

    public ByteArrayOutputStream generateInvoicePdf(Long invoiceId) {
        Invoice invoice = invoiceRepository.findById(invoiceId)
                .orElseThrow(() -> new IllegalArgumentException("Invoice not found"));

        ByteArrayOutputStream outputStream = new ByteArrayOutputStream();

        try {
            PdfWriter writer = new PdfWriter(outputStream);
            PdfDocument pdfDoc = new PdfDocument(writer);
            Document document = new Document(pdfDoc);

            PdfFont titleFont = PdfFontFactory.createFont(StandardFonts.HELVETICA_BOLD);
            PdfFont headerFont = PdfFontFactory.createFont(StandardFonts.HELVETICA_BOLD);
            PdfFont normalFont = PdfFontFactory.createFont(StandardFonts.HELVETICA);
            PdfFont smallFont = PdfFontFactory.createFont(StandardFonts.HELVETICA);

            document.setMargins(20, 20, 20, 20);

            // Brand Colors (Matching the blue theme in the receipt image)
            DeviceRgb themeBlue = new DeviceRgb(12, 74, 172); // Royal Blue
            DeviceRgb darkGrey = new DeviceRgb(60, 60, 60);

            // 1. Top Header Table (2 Columns: Left has company details, Right has Retina logo)
            Table topHeaderTable = new Table(new float[]{3.8f, 2.2f});
            topHeaderTable.setWidth(document.getPageEffectiveArea(null).getWidth());

            // Left Column: Swarupasandy enterprises details
            Cell companyCell = new Cell().setBorder(Border.NO_BORDER);
            companyCell.add(new Paragraph("Swarupasandy enterprises")
                    .setFont(titleFont)
                    .setFontSize(22)
                    .setFontColor(themeBlue)
                    .setMarginBottom(2));
            companyCell.add(new Paragraph("21-2-195/15/A/2 , Markendeya coloney,Ramagundam-505209,Telengana")
                    .setFont(normalFont)
                    .setFontSize(8.5f)
                    .setFontColor(darkGrey)
                    .setMarginBottom(1));
            companyCell.add(new Paragraph("E-mail : swarupasandy@gmail.com")
                    .setFont(normalFont)
                    .setFontSize(8.5f)
                    .setFontColor(darkGrey)
                    .setMarginBottom(1));
            companyCell.add(new Paragraph("Website : www.retinapaints.com")
                    .setFont(normalFont)
                    .setFontSize(8.5f)
                    .setFontColor(darkGrey));
            topHeaderTable.addCell(companyCell);

            // Right Column: Retina logo text design
            Cell logoCell = new Cell().setBorder(Border.NO_BORDER).setTextAlignment(TextAlignment.RIGHT);
            logoCell.add(new Paragraph("retina")
                    .setFont(titleFont)
                    .setFontSize(28)
                    .setFontColor(themeBlue)
                    .setMarginBottom(0));
            logoCell.add(new Paragraph("PAINTS LIMITED")
                    .setFont(headerFont)
                    .setFontSize(8)
                    .setFontColor(themeBlue)
                    .setMarginBottom(2));
            logoCell.add(new Paragraph("AN ISO 9001:2015 Certified Company")
                    .setFont(smallFont)
                    .setFontSize(7)
                    .setFontColor(darkGrey)
                    .setMarginBottom(2));
            logoCell.add(new Paragraph("Exclusive Showroom")
                    .setFont(headerFont)
                    .setFontSize(8)
                    .setFontColor(ColorConstants.WHITE)
                    .setBackgroundColor(themeBlue)
                    .setPadding(3)
                    .setTextAlignment(TextAlignment.CENTER));
            topHeaderTable.addCell(logoCell);

            document.add(topHeaderTable);
            document.add(new Paragraph("").setHeight(5));

            // Tax Invoice centered heading
            Paragraph taxInvoiceTitle = new Paragraph("Tax Invoice")
                    .setFont(titleFont)
                    .setFontSize(14)
                    .setFontColor(themeBlue)
                    .setTextAlignment(TextAlignment.CENTER)
                    .setUnderline()
                    .setMarginBottom(5);
            document.add(taxInvoiceTitle);

            // 2. GSTIN/PAN and State banner
            Table taxIdTable = new Table(new float[]{2.5f, 1.5f, 1.2f, 0.8f});
            taxIdTable.setWidth(document.getPageEffectiveArea(null).getWidth());
            
            Cell gstinCell = new Cell().setBorder(Border.NO_BORDER)
                    .setBorderTop(new SolidBorder(themeBlue, 1.5f))
                    .setBorderBottom(new SolidBorder(themeBlue, 1.5f))
                    .setPadding(5)
                    .add(new Paragraph("GSTIN No. : 36KUTPK2767M1ZH").setFont(headerFont).setFontSize(9).setFontColor(themeBlue));
            taxIdTable.addCell(gstinCell);

            Cell panCell = new Cell().setBorder(Border.NO_BORDER)
                    .setBorderTop(new SolidBorder(themeBlue, 1.5f))
                    .setBorderBottom(new SolidBorder(themeBlue, 1.5f))
                    .setPadding(5)
                    .add(new Paragraph("PAN No. : ").setFont(headerFont).setFontSize(9).setFontColor(themeBlue));
            taxIdTable.addCell(panCell);

            Cell stateCell = new Cell().setBorder(Border.NO_BORDER)
                    .setBorderTop(new SolidBorder(themeBlue, 1.5f))
                    .setBorderBottom(new SolidBorder(themeBlue, 1.5f))
                    .setPadding(5)
                    .add(new Paragraph("State : Telangana").setFont(headerFont).setFontSize(9).setFontColor(themeBlue));
            taxIdTable.addCell(stateCell);

            Cell stateCodeCell = new Cell().setBorder(Border.NO_BORDER)
                    .setBorderTop(new SolidBorder(themeBlue, 1.5f))
                    .setBorderBottom(new SolidBorder(themeBlue, 1.5f))
                    .setPadding(5)
                    .setTextAlignment(TextAlignment.RIGHT)
                    .add(new Paragraph("State Code : 36").setFont(headerFont).setFontSize(9).setFontColor(themeBlue));
            taxIdTable.addCell(stateCodeCell);

            document.add(taxIdTable);
            document.add(new Paragraph("").setHeight(5));

            // 3. Client & Metadata Details double column table (Bordered)
            Table detailsTable = new Table(new float[]{3.2f, 2.8f});
            detailsTable.setWidth(document.getPageEffectiveArea(null).getWidth());
            detailsTable.setBorder(new SolidBorder(themeBlue, 1f));

            // Left side (Buyer information matching receipt)
            Cell clientCell = new Cell().setBorder(Border.NO_BORDER).setPadding(6);
            clientCell.add(new Paragraph("M/s. : " + invoice.getBuyerNameSnapshot())
                    .setFont(headerFont).setFontSize(9.5f).setBold().setMarginBottom(4));
            clientCell.add(new Paragraph("Address : " + (invoice.getBuyerAddressSnapshot() != null ? invoice.getBuyerAddressSnapshot() : ""))
                    .setFont(normalFont).setFontSize(8.5f).setFontColor(darkGrey).setMarginBottom(4));
            clientCell.add(new Paragraph("Cell No: " + (invoice.getBuyerPhoneSnapshot() != null ? invoice.getBuyerPhoneSnapshot() : ""))
                    .setFont(normalFont).setFontSize(8.5f).setMarginBottom(4));
            clientCell.add(new Paragraph("GSTIN : " + (invoice.getBuyerGstNumberSnapshot() != null ? invoice.getBuyerGstNumberSnapshot() : ""))
                    .setFont(normalFont).setFontSize(8.5f).setMarginBottom(4));
            
            String buyerState = invoice.getBuyerStateSnapshot() != null ? invoice.getBuyerStateSnapshot() : "Telangana";
            String buyerStateCode = invoice.getBuyerStateCodeSnapshot() != null ? invoice.getBuyerStateCodeSnapshot() : "36";
            clientCell.add(new Paragraph("State : " + buyerState + "        State Code : " + buyerStateCode)
                    .setFont(normalFont).setFontSize(8.5f));
            detailsTable.addCell(clientCell);

            // Right side (Invoice metadata matching receipt)
            Cell metadataCell = new Cell().setBorder(Border.NO_BORDER).setPadding(6);
            metadataCell.add(new Paragraph("Invoice No. : " + invoice.getInvoiceNumber())
                    .setFont(headerFont).setFontSize(9.5f).setBold().setMarginBottom(4));
            metadataCell.add(new Paragraph("Date : " + invoice.getCreatedAt().format(DateTimeFormatter.ofPattern("dd-MM-yyyy HH:mm")))
                    .setFont(normalFont).setFontSize(8.5f).setMarginBottom(4));
            
            String poNum = invoice.getPoNumber() != null ? invoice.getPoNumber() : "";
            String poDtStr = invoice.getPoDate() != null ? invoice.getPoDate().format(DateTimeFormatter.ofPattern("dd-MM-yyyy")) : "";
            metadataCell.add(new Paragraph("P.O. No. : " + poNum + "         Dt. : " + poDtStr)
                    .setFont(normalFont).setFontSize(8.5f).setMarginBottom(4));
            
            String despatch = invoice.getDespatchThrough() != null ? invoice.getDespatchThrough() : "";
            metadataCell.add(new Paragraph("Despatch Through : " + despatch)
                    .setFont(normalFont).setFontSize(8.5f).setMarginBottom(4));
            
            String vehicle = invoice.getVehicleNo() != null ? invoice.getVehicleNo() : "";
            metadataCell.add(new Paragraph("Vehicle No. : " + vehicle)
                    .setFont(normalFont).setFontSize(8.5f));
            detailsTable.addCell(metadataCell);

            document.add(detailsTable);
            document.add(new Paragraph("").setHeight(5));

            // 4. Main Products Table
            // Columns: S.No, Description of the Goods, Product Code, HSN Code, Qty, Rate, Tax %, Tax Amount, Before Tax Amount
            Table itemsTable = new Table(new float[]{0.4f, 2.4f, 0.7f, 0.7f, 0.4f, 0.6f, 0.5f, 0.6f, 0.7f});
            itemsTable.setWidth(document.getPageEffectiveArea(null).getWidth());

            String[] tableHeaders = {
                "S.No.", "Description of the Goods", "Product Code", "HSN Code", "Qty", "Rate", "Tax %", "Tax Amount", "Before Tax Amount"
            };
            for (String header : tableHeaders) {
                Cell headerCell = new Cell()
                        .add(new Paragraph(header).setFont(headerFont).setFontSize(8).setFontColor(ColorConstants.WHITE))
                        .setBackgroundColor(themeBlue)
                        .setPadding(4)
                        .setTextAlignment(TextAlignment.CENTER)
                        .setVerticalAlignment(VerticalAlignment.MIDDLE);
                itemsTable.addHeaderCell(headerCell);
            }

            int idx = 1;
            for (InvoiceItem item : invoice.getItems()) {
                itemsTable.addCell(new Cell().add(new Paragraph(String.valueOf(idx)).setFont(normalFont).setFontSize(8))
                        .setTextAlignment(TextAlignment.CENTER).setPadding(4));
                itemsTable.addCell(new Cell().add(new Paragraph(item.getProduct().getBrand() + " " + item.getProduct().getName())
                        .setFont(normalFont).setFontSize(8)).setPadding(4));
                itemsTable.addCell(new Cell().add(new Paragraph(item.getProduct().getProductCode() != null ? item.getProduct().getProductCode() : "").setFont(normalFont).setFontSize(8))
                        .setTextAlignment(TextAlignment.CENTER).setPadding(4));
                itemsTable.addCell(new Cell().add(new Paragraph(item.getProduct().getHsnCode() != null ? item.getProduct().getHsnCode() : "").setFont(normalFont).setFontSize(8))
                        .setTextAlignment(TextAlignment.CENTER).setPadding(4));
                itemsTable.addCell(new Cell().add(new Paragraph(String.valueOf(item.getQuantity())).setFont(normalFont).setFontSize(8))
                        .setTextAlignment(TextAlignment.CENTER).setPadding(4));
                itemsTable.addCell(new Cell().add(new Paragraph("₹" + item.getUnitPriceSnapshot().toString()).setFont(normalFont).setFontSize(8))
                        .setTextAlignment(TextAlignment.RIGHT).setPadding(4));
                itemsTable.addCell(new Cell().add(new Paragraph(item.getGstPercentageSnapshot() + "%").setFont(normalFont).setFontSize(8))
                        .setTextAlignment(TextAlignment.CENTER).setPadding(4));
                
                // Tax Amount = Before Tax * (GST % / 100)
                BigDecimal taxAmt = item.getTotalPrice().multiply(BigDecimal.valueOf(item.getGstPercentageSnapshot() / 100.0)).setScale(2, RoundingMode.HALF_UP);
                itemsTable.addCell(new Cell().add(new Paragraph("₹" + taxAmt.toString()).setFont(normalFont).setFontSize(8))
                        .setTextAlignment(TextAlignment.RIGHT).setPadding(4));
                
                // Before Tax Amount
                itemsTable.addCell(new Cell().add(new Paragraph("₹" + item.getTotalPrice().toString()).setFont(normalFont).setFontSize(8))
                        .setTextAlignment(TextAlignment.RIGHT).setPadding(4));
                idx++;
            }

            document.add(itemsTable);
            document.add(new Paragraph("").setHeight(5));

            // 5. Totals & Tax Matrix Layout
            // Columns: 1. Amount in Words & Tax Matrix, 2. Summary Totals
            Table totalsLayout = new Table(new float[]{3.6f, 2.4f});
            totalsLayout.setWidth(document.getPageEffectiveArea(null).getWidth());

            // Left Box: Amount in words & dynamic tax matrix grid
            Cell taxGridCell = new Cell().setBorder(Border.NO_BORDER).setPaddingRight(10);
            
            // Amount in words
            String amtInWords = NumberToWords.convert(invoice.getGrandTotal().doubleValue());
            taxGridCell.add(new Paragraph("Amount in words : ")
                    .setFont(headerFont).setFontSize(8.5f).setFontColor(themeBlue).setMarginBottom(1));
            taxGridCell.add(new Paragraph(amtInWords)
                    .setFont(normalFont).setFontSize(8f).setItalic().setFontColor(darkGrey).setMarginBottom(6));

            // Populate GST Matrix values
            // We need to calculate tax amount totals for 12%, 18%, and 28% categories
            Map<Integer, BigDecimal> beforeTaxByGst = new HashMap<>();
            beforeTaxByGst.put(12, BigDecimal.ZERO);
            beforeTaxByGst.put(18, BigDecimal.ZERO);
            beforeTaxByGst.put(28, BigDecimal.ZERO);

            Map<Integer, BigDecimal> taxByGst = new HashMap<>();
            taxByGst.put(12, BigDecimal.ZERO);
            taxByGst.put(18, BigDecimal.ZERO);
            taxByGst.put(28, BigDecimal.ZERO);

            for (InvoiceItem item : invoice.getItems()) {
                int rate = (int) Math.round(item.getGstPercentageSnapshot());
                BigDecimal beforeTax = item.getTotalPrice();
                BigDecimal tax = beforeTax.multiply(BigDecimal.valueOf(item.getGstPercentageSnapshot() / 100.0)).setScale(2, RoundingMode.HALF_UP);
                
                if (beforeTaxByGst.containsKey(rate)) {
                    beforeTaxByGst.put(rate, beforeTaxByGst.get(rate).add(beforeTax));
                    taxByGst.put(rate, taxByGst.get(rate).add(tax));
                }
            }

            // Draw Tax Matrix Table
            // Columns: GST%, 28%, 18%, 12%
            // Rows: CGST, SGST, IGST
            Table taxMatrixTable = new Table(new float[]{1.0f, 1.2f, 1.2f, 1.2f});
            taxMatrixTable.setWidth(document.getPageEffectiveArea(null).getWidth() * 0.58f);

            // Matrix Header Row
            taxMatrixTable.addCell(createGridHeaderCell("GST%", themeBlue, headerFont));
            taxMatrixTable.addCell(createGridHeaderCell("28%", themeBlue, headerFont));
            taxMatrixTable.addCell(createGridHeaderCell("18%", themeBlue, headerFont));
            taxMatrixTable.addCell(createGridHeaderCell("12%", themeBlue, headerFont));

            boolean isLocalGst = buyerStateCode.equals("36") || buyerStateCode.isEmpty();

            // CGST Row
            taxMatrixTable.addCell(createGridLabelCell("CGST", headerFont));
            taxMatrixTable.addCell(createGridValueCell(isLocalGst ? taxByGst.get(28).multiply(BigDecimal.valueOf(0.5)) : BigDecimal.ZERO, normalFont));
            taxMatrixTable.addCell(createGridValueCell(isLocalGst ? taxByGst.get(18).multiply(BigDecimal.valueOf(0.5)) : BigDecimal.ZERO, normalFont));
            taxMatrixTable.addCell(createGridValueCell(isLocalGst ? taxByGst.get(12).multiply(BigDecimal.valueOf(0.5)) : BigDecimal.ZERO, normalFont));

            // SGST Row
            taxMatrixTable.addCell(createGridLabelCell("SGST", headerFont));
            taxMatrixTable.addCell(createGridValueCell(isLocalGst ? taxByGst.get(28).multiply(BigDecimal.valueOf(0.5)) : BigDecimal.ZERO, normalFont));
            taxMatrixTable.addCell(createGridValueCell(isLocalGst ? taxByGst.get(18).multiply(BigDecimal.valueOf(0.5)) : BigDecimal.ZERO, normalFont));
            taxMatrixTable.addCell(createGridValueCell(isLocalGst ? taxByGst.get(12).multiply(BigDecimal.valueOf(0.5)) : BigDecimal.ZERO, normalFont));

            // IGST Row
            taxMatrixTable.addCell(createGridLabelCell("IGST", headerFont));
            taxMatrixTable.addCell(createGridValueCell(!isLocalGst ? taxByGst.get(28) : BigDecimal.ZERO, normalFont));
            taxMatrixTable.addCell(createGridValueCell(!isLocalGst ? taxByGst.get(18) : BigDecimal.ZERO, normalFont));
            taxMatrixTable.addCell(createGridValueCell(!isLocalGst ? taxByGst.get(12) : BigDecimal.ZERO, normalFont));

            taxGridCell.add(taxMatrixTable);
            totalsLayout.addCell(taxGridCell);

            // Right Box: Invoice Summary Totals Table
            Cell totalsSummaryCell = new Cell().setBorder(Border.NO_BORDER);
            Table totalsTable = new Table(2);
            totalsTable.setWidth(document.getPageEffectiveArea(null).getWidth() * 0.4f);
            totalsTable.setHorizontalAlignment(HorizontalAlignment.RIGHT);

            addSummaryRow(totalsTable, "Sub Total", "₹" + invoice.getSubTotal().toString(), normalFont);
            
            BigDecimal cgstTotal = isLocalGst ? invoice.getGstTotal().multiply(BigDecimal.valueOf(0.5)).setScale(2, RoundingMode.HALF_UP) : BigDecimal.ZERO;
            BigDecimal sgstTotal = isLocalGst ? invoice.getGstTotal().multiply(BigDecimal.valueOf(0.5)).setScale(2, RoundingMode.HALF_UP) : BigDecimal.ZERO;
            BigDecimal igstTotal = !isLocalGst ? invoice.getGstTotal() : BigDecimal.ZERO;

            addSummaryRow(totalsTable, "Total CGST", "₹" + cgstTotal.toString(), normalFont);
            addSummaryRow(totalsTable, "Total SGST", "₹" + sgstTotal.toString(), normalFont);
            addSummaryRow(totalsTable, "Total IGST", "₹" + igstTotal.toString(), normalFont);

            // Grand Total Header Row
            Cell grandTotalLabelCell = new Cell()
                    .add(new Paragraph("Grand Total").setFont(headerFont).setFontSize(9.5f).setFontColor(ColorConstants.WHITE))
                    .setBackgroundColor(themeBlue)
                    .setPadding(5);
            totalsTable.addCell(grandTotalLabelCell);

            Cell grandTotalCell = new Cell()
                    .add(new Paragraph("₹" + invoice.getGrandTotal().toString()).setFont(headerFont).setFontSize(9.5f).setFontColor(ColorConstants.WHITE))
                    .setBackgroundColor(themeBlue)
                    .setTextAlignment(TextAlignment.RIGHT)
                    .setPadding(5);
            totalsTable.addCell(grandTotalCell);

            if (invoice.getPaidAmount().compareTo(BigDecimal.ZERO) > 0) {
                addSummaryRow(totalsTable, "Paid Amount", "₹" + invoice.getPaidAmount().toString(), normalFont);
                BigDecimal remainingAmount = invoice.getGrandTotal().subtract(invoice.getPaidAmount());
                addSummaryRow(totalsTable, "Outstanding Dues", "₹" + remainingAmount.toString(), normalFont);
            }

            totalsSummaryCell.add(totalsTable);
            totalsLayout.addCell(totalsSummaryCell);

            document.add(totalsLayout);
            document.add(new Paragraph("").setHeight(10));

            // 6. Bottom Signatures and Terms Box
            Table bottomTable = new Table(new float[]{2.5f, 1.5f, 2.0f});
            bottomTable.setWidth(document.getPageEffectiveArea(null).getWidth());
            bottomTable.setBorder(new SolidBorder(themeBlue, 1f));

            // Left Cell: Terms & Conditions
            Cell termsCell = new Cell().setBorder(Border.NO_BORDER).setPadding(6);
            termsCell.add(new Paragraph("Terms & Conditions :").setFont(headerFont).setFontSize(8).setFontColor(themeBlue).setMarginBottom(3));
            termsCell.add(new Paragraph("1) Goods are sold on purchasers risk only.").setFont(smallFont).setFontSize(7).setFontColor(darkGrey).setMarginBottom(1));
            termsCell.add(new Paragraph("2) Goods once sold will not be taken back in any condition.").setFont(smallFont).setFontSize(7).setFontColor(darkGrey).setMarginBottom(1));
            termsCell.add(new Paragraph("3) Subject to Hyderabad Jurisdiction.").setFont(smallFont).setFontSize(7).setFontColor(darkGrey));
            bottomTable.addCell(termsCell);

            // Middle Cell: Receiver's Signature
            Cell receiverCell = new Cell().setBorder(Border.NO_BORDER).setPadding(6).setVerticalAlignment(VerticalAlignment.BOTTOM);
            receiverCell.add(new Paragraph("Receiver's Signature\nwith seal")
                    .setFont(normalFont).setFontSize(8).setFontColor(darkGrey).setTextAlignment(TextAlignment.CENTER));
            bottomTable.addCell(receiverCell);

            // Right Cell: Authorised Signatory
            Cell signatoryCell = new Cell().setBorder(Border.NO_BORDER).setPadding(6).setTextAlignment(TextAlignment.RIGHT).setVerticalAlignment(VerticalAlignment.BOTTOM);
            signatoryCell.add(new Paragraph("Certified that the particulars given above are true and correct :")
                    .setFont(smallFont).setFontSize(7.5f).setFontColor(darkGrey).setMarginBottom(15));
            signatoryCell.add(new Paragraph("For Swarupasandy enterprises")
                    .setFont(headerFont).setFontSize(8).setFontColor(themeBlue).setMarginBottom(20));
            signatoryCell.add(new Paragraph("Authorised Signatory")
                    .setFont(headerFont).setFontSize(8).setFontColor(themeBlue));
            bottomTable.addCell(signatoryCell);

            document.add(bottomTable);

            document.close();
        } catch (Exception e) {
            throw new RuntimeException("Failed to generate PDF: " + e.getMessage(), e);
        }

        return outputStream;
    }

    private Cell createGridHeaderCell(String label, DeviceRgb color, PdfFont font) {
        return new Cell()
                .add(new Paragraph(label).setFont(font).setFontSize(8).setFontColor(ColorConstants.WHITE))
                .setBackgroundColor(color)
                .setTextAlignment(TextAlignment.CENTER)
                .setPadding(3);
    }

    private Cell createGridLabelCell(String label, PdfFont font) {
        return new Cell()
                .add(new Paragraph(label).setFont(font).setFontSize(8))
                .setTextAlignment(TextAlignment.CENTER)
                .setPadding(3);
    }

    private Cell createGridValueCell(BigDecimal value, PdfFont font) {
        String str = value.compareTo(BigDecimal.ZERO) > 0 ? "₹" + value.setScale(2, RoundingMode.HALF_UP).toString() : "-";
        return new Cell()
                .add(new Paragraph(str).setFont(font).setFontSize(8))
                .setTextAlignment(TextAlignment.RIGHT)
                .setPadding(3);
    }

    private void addSummaryRow(Table table, String label, String value, PdfFont font) {
        Cell labelCell = new Cell().add(new Paragraph(label).setFont(font).setFontSize(8.5f)).setBorder(Border.NO_BORDER).setPadding(3);
        table.addCell(labelCell);

        Cell valueCell = new Cell().add(new Paragraph(value).setFont(font).setFontSize(8.5f))
                .setTextAlignment(TextAlignment.RIGHT).setBorder(Border.NO_BORDER).setPadding(3);
        table.addCell(valueCell);
    }
}
