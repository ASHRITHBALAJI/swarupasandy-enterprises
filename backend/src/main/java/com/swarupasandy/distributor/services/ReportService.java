package com.swarupasandy.distributor.services;

import com.itextpdf.io.font.constants.StandardFonts;
import com.itextpdf.kernel.font.PdfFont;
import com.itextpdf.kernel.font.PdfFontFactory;
import com.itextpdf.kernel.pdf.PdfDocument;
import com.itextpdf.kernel.pdf.PdfWriter;
import com.itextpdf.layout.Document;
import com.itextpdf.layout.element.Cell;
import com.itextpdf.layout.element.Paragraph;
import com.itextpdf.layout.element.Table;
import com.itextpdf.layout.properties.TextAlignment;
import com.swarupasandy.distributor.entities.Buyer;
import com.swarupasandy.distributor.entities.Inventory;
import com.swarupasandy.distributor.entities.Invoice;
import com.swarupasandy.distributor.repositories.BuyerRepository;
import com.swarupasandy.distributor.repositories.InventoryRepository;
import com.swarupasandy.distributor.repositories.InvoiceRepository;
import lombok.RequiredArgsConstructor;
import org.apache.poi.ss.usermodel.Row;
import org.apache.poi.ss.usermodel.Sheet;
import org.apache.poi.ss.usermodel.Workbook;
import org.apache.poi.xssf.usermodel.XSSFWorkbook;
import org.springframework.stereotype.Service;

import java.io.ByteArrayOutputStream;
import java.time.format.DateTimeFormatter;
import java.util.List;

@Service
@RequiredArgsConstructor
public class ReportService {

    private final InvoiceRepository invoiceRepository;
    private final InventoryRepository inventoryRepository;
    private final BuyerRepository buyerRepository;

    public ByteArrayOutputStream generateSalesExcel() {
        List<Invoice> invoices = invoiceRepository.findAll();
        ByteArrayOutputStream out = new ByteArrayOutputStream();

        try (Workbook workbook = new XSSFWorkbook()) {
            Sheet sheet = workbook.createSheet("Sales Report");

            Row headerRow = sheet.createRow(0);
            String[] columns = {"Invoice ID", "Date", "Buyer", "Subtotal", "GST Total", "Grand Total", "Status"};
            for (int i = 0; i < columns.length; i++) {
                org.apache.poi.ss.usermodel.Cell cell = headerRow.createCell(i);
                cell.setCellValue(columns[i]);
            }

            int rowIdx = 1;
            for (Invoice invoice : invoices) {
                Row row = sheet.createRow(rowIdx++);
                row.createCell(0).setCellValue(invoice.getInvoiceNumber());
                row.createCell(1).setCellValue(invoice.getCreatedAt().format(DateTimeFormatter.ofPattern("dd-MM-yyyy")));
                row.createCell(2).setCellValue(invoice.getBuyerNameSnapshot() != null ? invoice.getBuyerNameSnapshot() : "");
                row.createCell(3).setCellValue(invoice.getSubTotal().doubleValue());
                row.createCell(4).setCellValue(invoice.getGstTotal().doubleValue());
                row.createCell(5).setCellValue(invoice.getGrandTotal().doubleValue());
                row.createCell(6).setCellValue(invoice.getPaymentStatus().name());
            }

            workbook.write(out);
        } catch (Exception e) {
            throw new RuntimeException("Failed to generate Excel report", e);
        }

        return out;
    }

    public ByteArrayOutputStream generateSalesPdf() {
        List<Invoice> invoices = invoiceRepository.findAll();
        return generatePdfTable("Sales Report", new String[]{"Invoice Number", "Date", "Buyer", "Grand Total", "Status"},
                (table, font) -> {
                    for (Invoice invoice : invoices) {
                        table.addCell(new Cell().add(new Paragraph(invoice.getInvoiceNumber()).setFont(font)));
                        table.addCell(new Cell().add(new Paragraph(invoice.getCreatedAt().format(DateTimeFormatter.ofPattern("dd-MM-yyyy"))).setFont(font)));
                        table.addCell(new Cell().add(new Paragraph(invoice.getBuyerNameSnapshot() != null ? invoice.getBuyerNameSnapshot() : "").setFont(font)));
                        table.addCell(new Cell().add(new Paragraph(invoice.getGrandTotal().toString()).setFont(font)));
                        table.addCell(new Cell().add(new Paragraph(invoice.getPaymentStatus().name()).setFont(font)));
                    }
                });
    }

    public ByteArrayOutputStream generateInventoryPdf() {
        List<Inventory> inventoryList = inventoryRepository.findAll();
        return generatePdfTable("Inventory Report", new String[]{"Product", "Brand", "Buy Price", "Sell Price", "Current Stock", "Status"},
                (table, font) -> {
                    for (Inventory inv : inventoryList) {
                        table.addCell(new Cell().add(new Paragraph(inv.getProduct().getBrand() + " " + inv.getProduct().getCategory()).setFont(font)));
                        table.addCell(new Cell().add(new Paragraph(inv.getProduct().getBrand()).setFont(font)));
                        table.addCell(new Cell().add(new Paragraph(inv.getProduct().getImportPrice() != null ? inv.getProduct().getImportPrice().toString() : "").setFont(font)));
                        table.addCell(new Cell().add(new Paragraph(inv.getProduct().getSellingPrice().toString()).setFont(font)));
                        table.addCell(new Cell().add(new Paragraph(String.valueOf(inv.getCurrentStock())).setFont(font)));
                        String status = inv.getCurrentStock() <= inv.getLowStockThreshold() ? "LOW STOCK" : "OK";
                        table.addCell(new Cell().add(new Paragraph(status).setFont(font)));
                    }
                });
    }

    public ByteArrayOutputStream generateBuyersPdf() {
        List<Buyer> buyers = buyerRepository.findAll();
        return generatePdfTable("Buyers Report", new String[]{"Buyer Name", "Shop Name", "GST Number", "Total Purchases", "Pending Amount"},
                (table, font) -> {
                    for (Buyer buyer : buyers) {
                        table.addCell(new Cell().add(new Paragraph(buyer.getBuyerName()).setFont(font)));
                        table.addCell(new Cell().add(new Paragraph(buyer.getShopName() != null ? buyer.getShopName() : "").setFont(font)));
                        table.addCell(new Cell().add(new Paragraph(buyer.getGstNumber() != null ? buyer.getGstNumber() : "").setFont(font)));
                        table.addCell(new Cell().add(new Paragraph(buyer.getTotalPurchases().toString()).setFont(font)));
                        table.addCell(new Cell().add(new Paragraph(buyer.getPendingAmount().toString()).setFont(font)));
                    }
                });
    }

    private ByteArrayOutputStream generatePdfTable(String title, String[] headers, TablePopulator populator) {
        ByteArrayOutputStream outputStream = new ByteArrayOutputStream();
        try {
            PdfWriter writer = new PdfWriter(outputStream);
            PdfDocument pdfDoc = new PdfDocument(writer);
            Document document = new Document(pdfDoc);

            PdfFont titleFont = PdfFontFactory.createFont(StandardFonts.HELVETICA_BOLD);
            PdfFont normalFont = PdfFontFactory.createFont(StandardFonts.HELVETICA);

            Paragraph header = new Paragraph(title)
                    .setFont(titleFont)
                    .setFontSize(18)
                    .setTextAlignment(TextAlignment.CENTER);
            document.add(header);
            document.add(new Paragraph(""));

            Table table = new Table(headers.length);
            table.setWidth(document.getPageEffectiveArea(null).getWidth());

            for (String h : headers) {
                table.addHeaderCell(new Cell().add(new Paragraph(h).setFont(titleFont).setFontSize(10))
                        .setBackgroundColor(com.itextpdf.kernel.colors.ColorConstants.LIGHT_GRAY));
            }

            populator.populate(table, normalFont);

            document.add(table);
            document.close();
        } catch (Exception e) {
            throw new RuntimeException("Failed to generate PDF report", e);
        }
        return outputStream;
    }

    @FunctionalInterface
    private interface TablePopulator {
        void populate(Table table, PdfFont font);
    }
}
