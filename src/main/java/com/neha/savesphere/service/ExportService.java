package com.neha.savesphere.service;

import com.itextpdf.text.*;
import com.itextpdf.text.pdf.*;
import com.neha.savesphere.model.Transaction;
import com.neha.savesphere.model.User;
import com.opencsv.CSVWriter;
import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Service;

import java.io.*;
import java.time.LocalDate;
import java.time.format.DateTimeFormatter;
import java.util.List;

@Service
@RequiredArgsConstructor
public class ExportService {

    private final TransactionService transactionService;
    private static final DateTimeFormatter FMT = DateTimeFormatter.ofPattern("dd/MM/yyyy");

    public byte[] exportCsv(User user, LocalDate start, LocalDate end) throws IOException {
        List<Transaction> txns = transactionService.getTransactionsBetween(user, start, end);
        StringWriter sw = new StringWriter();
        try (CSVWriter writer = new CSVWriter(sw)) {
            writer.writeNext(new String[]{"Date", "Title", "Description", "Type", "Category", "Amount"});
            for (Transaction t : txns) {
                writer.writeNext(new String[]{
                        t.getTransactionDate().format(FMT),
                        t.getTitle(),
                        t.getDescription() != null ? t.getDescription() : "",
                        t.getType().name(),
                        t.getCategory().getDisplayName(),
                        t.getAmount().toPlainString()
                });
            }
        }
        return sw.toString().getBytes();
    }

    public byte[] exportPdf(User user, LocalDate start, LocalDate end) throws DocumentException, IOException {
        List<Transaction> txns = transactionService.getTransactionsBetween(user, start, end);
        ByteArrayOutputStream baos = new ByteArrayOutputStream();
        Document doc = new Document(PageSize.A4.rotate());
        PdfWriter.getInstance(doc, baos);
        doc.open();

        Font titleFont = new Font(Font.FontFamily.HELVETICA, 16, Font.BOLD, new BaseColor(99, 102, 241));
        Font headerFont = new Font(Font.FontFamily.HELVETICA, 10, Font.BOLD, BaseColor.WHITE);
        Font cellFont = new Font(Font.FontFamily.HELVETICA, 9, Font.NORMAL, BaseColor.DARK_GRAY);

        Paragraph title = new Paragraph("SaveSphere — Transaction Report", titleFont);
        title.setAlignment(Element.ALIGN_CENTER);
        doc.add(title);
        doc.add(new Paragraph("Period: " + start.format(FMT) + " to " + end.format(FMT) +
                "   |   User: " + user.getFullName(),
                new Font(Font.FontFamily.HELVETICA, 9, Font.NORMAL, BaseColor.GRAY)));
        doc.add(Chunk.NEWLINE);

        PdfPTable table = new PdfPTable(6);
        table.setWidthPercentage(100);
        table.setWidths(new float[]{2f, 3f, 3f, 2f, 2.5f, 2f});

        BaseColor headerBg = new BaseColor(99, 102, 241);
        for (String h : new String[]{"Date", "Title", "Description", "Type", "Category", "Amount"}) {
            PdfPCell cell = new PdfPCell(new Phrase(h, headerFont));
            cell.setBackgroundColor(headerBg);
            cell.setPadding(6);
            table.addCell(cell);
        }

        boolean alt = false;
        for (Transaction t : txns) {
            BaseColor rowBg = alt ? new BaseColor(245, 247, 250) : BaseColor.WHITE;
            for (String val : new String[]{
                    t.getTransactionDate().format(FMT),
                    t.getTitle(),
                    t.getDescription() != null ? t.getDescription() : "",
                    t.getType().name(),
                    t.getCategory().getDisplayName(),
                    (t.getType().name().equals("INCOME") ? "+" : "-") + "₹" + t.getAmount().toPlainString()
            }) {
                PdfPCell cell = new PdfPCell(new Phrase(val, cellFont));
                cell.setBackgroundColor(rowBg);
                cell.setPadding(5);
                table.addCell(cell);
            }
            alt = !alt;
        }
        doc.add(table);
        doc.close();
        return baos.toByteArray();
    }
}
