package com.ideavault.backend.service.impl;

import com.ideavault.backend.entity.Idea;
import com.ideavault.backend.entity.User;
import com.ideavault.backend.exception.ResourceNotFoundException;
import com.ideavault.backend.repository.IdeaRepository;
import com.ideavault.backend.repository.UserRepository;
import com.ideavault.backend.service.ExportService;
import com.lowagie.text.Document;
import com.lowagie.text.DocumentException;
import com.lowagie.text.Element;
import com.lowagie.text.Font;
import com.lowagie.text.FontFactory;
import com.lowagie.text.PageSize;
import com.lowagie.text.Paragraph;
import com.lowagie.text.Phrase;
import com.lowagie.text.pdf.PdfPCell;
import com.lowagie.text.pdf.PdfPTable;
import com.lowagie.text.pdf.PdfWriter;
import org.apache.poi.ss.usermodel.Workbook;
import org.apache.poi.ss.usermodel.Sheet;
import org.apache.poi.ss.usermodel.Row;
import org.apache.poi.ss.usermodel.Cell;
import org.apache.poi.ss.usermodel.CellStyle;
import org.apache.poi.ss.usermodel.IndexedColors;
import org.apache.poi.ss.usermodel.FillPatternType;
import org.apache.poi.xssf.usermodel.XSSFWorkbook;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;

import java.io.ByteArrayInputStream;
import java.io.ByteArrayOutputStream;
import java.io.IOException;
import java.time.format.DateTimeFormatter;
import java.util.List;

@Service
public class ExportServiceImpl implements ExportService {

    @Autowired
    private IdeaRepository ideaRepository;

    @Autowired
    private UserRepository userRepository;

    private List<Idea> getUserIdeas(String email) {
        User user = userRepository.findByEmail(email)
                .orElseThrow(() -> new ResourceNotFoundException("User not found"));
        return ideaRepository.findAllByUserId(user.getId());
    }

    @Override
    public ByteArrayInputStream exportToPdf(String email) {
        List<Idea> ideas = getUserIdeas(email);
        Document document = new Document(PageSize.A4.rotate());
        ByteArrayOutputStream out = new ByteArrayOutputStream();

        try {
            PdfWriter.getInstance(document, out);
            document.open();

            // Font styles
            Font titleFont = FontFactory.getFont(FontFactory.HELVETICA_BOLD, 18);
            Paragraph titlePara = new Paragraph("IdeaVault - Exported Ideas List", titleFont);
            titlePara.setAlignment(Element.ALIGN_CENTER);
            titlePara.setSpacingAfter(20);
            document.add(titlePara);

            // Table headers
            PdfPTable table = new PdfPTable(6);
            table.setWidthPercentage(100);
            table.setWidths(new float[]{3f, 15f, 5f, 4f, 4f, 6f});

            Font headFont = FontFactory.getFont(FontFactory.HELVETICA_BOLD, 10);
            String[] headers = {"ID", "Title", "Category", "Status", "Priority", "Created Date"};

            for (String header : headers) {
                PdfPCell cell = new PdfPCell(new Phrase(header, headFont));
                cell.setHorizontalAlignment(Element.ALIGN_CENTER);
                cell.setBackgroundColor(new java.awt.Color(230, 230, 230));
                cell.setPadding(6);
                table.addCell(cell);
            }

            Font cellFont = FontFactory.getFont(FontFactory.HELVETICA, 9);
            DateTimeFormatter formatter = DateTimeFormatter.ofPattern("yyyy-MM-dd HH:mm");

            for (Idea idea : ideas) {
                table.addCell(new Phrase(String.valueOf(idea.getId()), cellFont));
                table.addCell(new Phrase(idea.getTitle(), cellFont));
                table.addCell(new Phrase(idea.getCategory() != null ? idea.getCategory() : "-", cellFont));
                table.addCell(new Phrase(idea.getStatus(), cellFont));
                table.addCell(new Phrase(idea.getPriority(), cellFont));
                table.addCell(new Phrase(idea.getCreatedAt() != null ? idea.getCreatedAt().format(formatter) : "-", cellFont));
            }

            document.add(table);
            document.close();

        } catch (DocumentException e) {
            e.printStackTrace();
        }

        return new ByteArrayInputStream(out.toByteArray());
    }

    @Override
    public ByteArrayInputStream exportToExcel(String email) {
        List<Idea> ideas = getUserIdeas(email);

        try (Workbook workbook = new XSSFWorkbook(); ByteArrayOutputStream out = new ByteArrayOutputStream()) {
            Sheet sheet = workbook.createSheet("My Ideas");

            // Create headers
            Row headerRow = sheet.createRow(0);
            String[] columns = {"ID", "Title", "Description", "Category", "Tags", "Status", "Priority", "Notes", "Favorite", "Pinned", "Created Date"};
            
            // Header font and style
            org.apache.poi.ss.usermodel.Font headerFont = workbook.createFont();
            headerFont.setBold(true);
            headerFont.setFontHeightInPoints((short) 12);
            headerFont.setColor(IndexedColors.WHITE.getIndex());

            CellStyle headerCellStyle = workbook.createCellStyle();
            headerCellStyle.setFont(headerFont);
            headerCellStyle.setFillForegroundColor(IndexedColors.ROYAL_BLUE.getIndex());
            headerCellStyle.setFillPattern(FillPatternType.SOLID_FOREGROUND);

            for (int i = 0; i < columns.length; i++) {
                Cell cell = headerRow.createCell(i);
                cell.setCellValue(columns[i]);
                cell.setCellStyle(headerCellStyle);
            }

            // Fill rows
            int rowIdx = 1;
            DateTimeFormatter formatter = DateTimeFormatter.ofPattern("yyyy-MM-dd HH:mm");
            for (Idea idea : ideas) {
                Row row = sheet.createRow(rowIdx++);

                row.createCell(0).setCellValue(idea.getId());
                row.createCell(1).setCellValue(idea.getTitle());
                row.createCell(2).setCellValue(idea.getDescription());
                row.createCell(3).setCellValue(idea.getCategory() != null ? idea.getCategory() : "");
                row.createCell(4).setCellValue(idea.getTags() != null ? idea.getTags() : "");
                row.createCell(5).setCellValue(idea.getStatus());
                row.createCell(6).setCellValue(idea.getPriority());
                row.createCell(7).setCellValue(idea.getNotes() != null ? idea.getNotes() : "");
                row.createCell(8).setCellValue(idea.getFavorite() != null && idea.getFavorite() ? "Yes" : "No");
                row.createCell(9).setCellValue(idea.getPinned() != null && idea.getPinned() ? "Yes" : "No");
                row.createCell(10).setCellValue(idea.getCreatedAt() != null ? idea.getCreatedAt().format(formatter) : "");
            }

            // Auto-size columns
            for (int i = 0; i < columns.length; i++) {
                sheet.autoSizeColumn(i);
            }

            workbook.write(out);
            return new ByteArrayInputStream(out.toByteArray());

        } catch (IOException e) {
            throw new RuntimeException("Fail to import data to Excel file: " + e.getMessage());
        }
    }

    @Override
    public ByteArrayInputStream exportToCsv(String email) {
        List<Idea> ideas = getUserIdeas(email);
        StringBuilder csv = new StringBuilder();
        csv.append("ID,Title,Category,Status,Priority,Created Date\n");

        DateTimeFormatter formatter = DateTimeFormatter.ofPattern("yyyy-MM-dd HH:mm");

        for (Idea idea : ideas) {
            csv.append(idea.getId()).append(",")
               .append(escapeCsvField(idea.getTitle())).append(",")
               .append(escapeCsvField(idea.getCategory() != null ? idea.getCategory() : "")).append(",")
               .append(idea.getStatus()).append(",")
               .append(idea.getPriority()).append(",")
               .append(idea.getCreatedAt() != null ? idea.getCreatedAt().format(formatter) : "")
               .append("\n");
        }

        return new ByteArrayInputStream(csv.toString().getBytes());
    }

    private String escapeCsvField(String field) {
        if (field == null) {
            return "";
        }
        String clean = field.replace("\"", "\"\"");
        if (clean.contains(",") || clean.contains("\n") || clean.contains("\"")) {
            return "\"" + clean + "\"";
        }
        return clean;
    }
}
