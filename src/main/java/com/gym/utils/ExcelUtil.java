package com.gym.util;

import com.gym.entity.Attendance;
import com.gym.entity.Member;
import com.gym.entity.Payment;
import org.apache.poi.ss.usermodel.*;
import org.apache.poi.ss.util.CellRangeAddress;
import org.apache.poi.xssf.usermodel.XSSFWorkbook;
import org.springframework.stereotype.Component;

import java.io.ByteArrayOutputStream;
import java.io.IOException;
import java.util.List;

@Component
public class ExcelUtil {

    public byte[] exportMembers(List<Member> members) throws IOException {
        try (Workbook workbook = new XSSFWorkbook()) {
            Sheet sheet = workbook.createSheet("Members");

            // Header style
            CellStyle headerStyle = createHeaderStyle(workbook);
            CellStyle dataStyle = createDataStyle(workbook);
            CellStyle altStyle = createAltDataStyle(workbook);

            // Title row
            Row titleRow = sheet.createRow(0);
            Cell titleCell = titleRow.createCell(0);
            titleCell.setCellValue("GYM MEMBER REPORT");
            CellStyle titleStyle = workbook.createCellStyle();
            Font titleFont = workbook.createFont();
            titleFont.setBold(true);
            titleFont.setFontHeightInPoints((short) 14);
            titleFont.setColor(IndexedColors.WHITE.getIndex());
            titleStyle.setFont(titleFont);
            titleStyle.setFillForegroundColor(IndexedColors.DARK_BLUE.getIndex());
            titleStyle.setFillPattern(FillPatternType.SOLID_FOREGROUND);
            titleStyle.setAlignment(HorizontalAlignment.CENTER);
            titleCell.setCellStyle(titleStyle);
            sheet.addMergedRegion(new CellRangeAddress(0, 0, 0, 9));

            // Header row
            String[] headers = {"#", "Member Code", "First Name", "Last Name", "Email",
                    "Phone", "Plan", "Join Date", "Expiry Date", "Status"};
            Row headerRow = sheet.createRow(1);
            for (int i = 0; i < headers.length; i++) {
                Cell cell = headerRow.createCell(i);
                cell.setCellValue(headers[i]);
                cell.setCellStyle(headerStyle);
            }

            // Data rows
            int rowNum = 2;
            int serial = 1;
            for (Member member : members) {
                Row row = sheet.createRow(rowNum);
                CellStyle style = (rowNum % 2 == 0) ? dataStyle : altStyle;

                createCell(row, 0, String.valueOf(serial++), style);
                createCell(row, 1, member.getMemberCode(), style);
                createCell(row, 2, member.getFirstName(), style);
                createCell(row, 3, member.getLastName(), style);
                createCell(row, 4, member.getEmail() != null ? member.getEmail() : "", style);
                createCell(row, 5, member.getPhone(), style);
                createCell(row, 6, member.getMembershipPlan() != null ? member.getMembershipPlan().name() : "", style);
                createCell(row, 7, member.getJoinDate() != null ? member.getJoinDate().toString() : "", style);
                createCell(row, 8, member.getExpiryDate() != null ? member.getExpiryDate().toString() : "", style);
                createCell(row, 9, member.getStatus() != null ? member.getStatus().name() : "", style);
                rowNum++;
            }

            // Auto-size columns
            for (int i = 0; i < headers.length; i++) {
                sheet.autoSizeColumn(i);
                sheet.setColumnWidth(i, sheet.getColumnWidth(i) + 1024);
            }

            ByteArrayOutputStream out = new ByteArrayOutputStream();
            workbook.write(out);
            return out.toByteArray();
        }
    }

    public byte[] exportPayments(List<Payment> payments) throws IOException {
        try (Workbook workbook = new XSSFWorkbook()) {
            Sheet sheet = workbook.createSheet("Payments");
            CellStyle headerStyle = createHeaderStyle(workbook);
            CellStyle dataStyle = createDataStyle(workbook);
            CellStyle altStyle = createAltDataStyle(workbook);

            String[] headers = {"#", "Invoice No", "Transaction ID", "Member Name",
                    "Amount", "Method", "Date", "Plan Start", "Plan End", "Status"};
            Row headerRow = sheet.createRow(0);
            for (int i = 0; i < headers.length; i++) {
                Cell cell = headerRow.createCell(i);
                cell.setCellValue(headers[i]);
                cell.setCellStyle(headerStyle);
            }

            int rowNum = 1;
            int serial = 1;
            for (Payment payment : payments) {
                Row row = sheet.createRow(rowNum);
                CellStyle style = (rowNum % 2 == 0) ? dataStyle : altStyle;

                createCell(row, 0, String.valueOf(serial++), style);
                createCell(row, 1, payment.getInvoiceNumber() != null ? payment.getInvoiceNumber() : "", style);
                createCell(row, 2, payment.getTransactionId() != null ? payment.getTransactionId() : "", style);
                createCell(row, 3,
                        payment.getMember().getFirstName() + " " + payment.getMember().getLastName(), style);
                createCell(row, 4, payment.getAmount() != null ? payment.getAmount().toString() : "0", style);
                createCell(row, 5,
                        payment.getPaymentMethod() != null ? payment.getPaymentMethod().name() : "", style);
                createCell(row, 6,
                        payment.getPaymentDate() != null ? payment.getPaymentDate().toString() : "", style);
                createCell(row, 7,
                        payment.getPlanStartDate() != null ? payment.getPlanStartDate().toString() : "", style);
                createCell(row, 8,
                        payment.getPlanEndDate() != null ? payment.getPlanEndDate().toString() : "", style);
                createCell(row, 9, payment.getStatus() != null ? payment.getStatus().name() : "", style);
                rowNum++;
            }

            for (int i = 0; i < headers.length; i++) {
                sheet.autoSizeColumn(i);
                sheet.setColumnWidth(i, sheet.getColumnWidth(i) + 1024);
            }

            ByteArrayOutputStream out = new ByteArrayOutputStream();
            workbook.write(out);
            return out.toByteArray();
        }
    }

    public byte[] exportAttendance(List<Attendance> attendances) throws IOException {
        try (Workbook workbook = new XSSFWorkbook()) {
            Sheet sheet = workbook.createSheet("Attendance");
            CellStyle headerStyle = createHeaderStyle(workbook);
            CellStyle dataStyle = createDataStyle(workbook);
            CellStyle altStyle = createAltDataStyle(workbook);

            String[] headers = {"#", "Member Code", "Member Name", "Date",
                    "Check-In", "Check-Out", "Duration (min)", "Entry Mode"};
            Row headerRow = sheet.createRow(0);
            for (int i = 0; i < headers.length; i++) {
                Cell cell = headerRow.createCell(i);
                cell.setCellValue(headers[i]);
                cell.setCellStyle(headerStyle);
            }

            int rowNum = 1;
            int serial = 1;
            for (Attendance a : attendances) {
                Row row = sheet.createRow(rowNum);
                CellStyle style = (rowNum % 2 == 0) ? dataStyle : altStyle;

                createCell(row, 0, String.valueOf(serial++), style);
                createCell(row, 1,
                        a.getMember().getMemberCode() != null ? a.getMember().getMemberCode() : "", style);
                createCell(row, 2,
                        a.getMember().getFirstName() + " " + a.getMember().getLastName(), style);
                createCell(row, 3, a.getCheckInDate() != null ? a.getCheckInDate().toString() : "", style);
                createCell(row, 4, a.getCheckInTime() != null ? a.getCheckInTime().toString() : "", style);
                createCell(row, 5, a.getCheckOutTime() != null ? a.getCheckOutTime().toString() : "", style);
                createCell(row, 6,
                        a.getDurationMinutes() != null ? String.valueOf(a.getDurationMinutes()) : "", style);
                createCell(row, 7, a.getEntryMode() != null ? a.getEntryMode().name() : "", style);
                rowNum++;
            }

            for (int i = 0; i < headers.length; i++) {
                sheet.autoSizeColumn(i);
                sheet.setColumnWidth(i, sheet.getColumnWidth(i) + 1024);
            }

            ByteArrayOutputStream out = new ByteArrayOutputStream();
            workbook.write(out);
            return out.toByteArray();
        }
    }

    // ── Style helpers ──────────────────────────────────────────────────────────

    private CellStyle createHeaderStyle(Workbook workbook) {
        CellStyle style = workbook.createCellStyle();
        Font font = workbook.createFont();
        font.setBold(true);
        font.setColor(IndexedColors.WHITE.getIndex());
        style.setFont(font);
        style.setFillForegroundColor(IndexedColors.DARK_TEAL.getIndex());
        style.setFillPattern(FillPatternType.SOLID_FOREGROUND);
        style.setAlignment(HorizontalAlignment.CENTER);
        style.setBorderBottom(BorderStyle.THIN);
        style.setBorderTop(BorderStyle.THIN);
        style.setBorderLeft(BorderStyle.THIN);
        style.setBorderRight(BorderStyle.THIN);
        return style;
    }

    private CellStyle createDataStyle(Workbook workbook) {
        CellStyle style = workbook.createCellStyle();
        style.setBorderBottom(BorderStyle.THIN);
        style.setBorderTop(BorderStyle.THIN);
        style.setBorderLeft(BorderStyle.THIN);
        style.setBorderRight(BorderStyle.THIN);
        style.setFillForegroundColor(IndexedColors.WHITE.getIndex());
        style.setFillPattern(FillPatternType.SOLID_FOREGROUND);
        return style;
    }

    private CellStyle createAltDataStyle(Workbook workbook) {
        CellStyle style = workbook.createCellStyle();
        style.setBorderBottom(BorderStyle.THIN);
        style.setBorderTop(BorderStyle.THIN);
        style.setBorderLeft(BorderStyle.THIN);
        style.setBorderRight(BorderStyle.THIN);
        style.setFillForegroundColor(IndexedColors.LIGHT_CORNFLOWER_BLUE.getIndex());
        style.setFillPattern(FillPatternType.SOLID_FOREGROUND);
        return style;
    }

    private void createCell(Row row, int col, String value, CellStyle style) {
        Cell cell = row.createCell(col);
        cell.setCellValue(value);
        cell.setCellStyle(style);
    }
}