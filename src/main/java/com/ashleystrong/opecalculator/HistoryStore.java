package com.ashleystrong.opecalculator;

import java.io.BufferedWriter;
import java.io.FileInputStream;
import java.io.FileOutputStream;
import java.io.IOException;
import java.nio.charset.StandardCharsets;
import java.nio.file.Files;
import java.nio.file.Path;
import java.nio.file.Paths;
import java.nio.file.StandardCopyOption;
import java.time.LocalTime;
import java.time.format.DateTimeFormatter;

import org.apache.poi.ss.usermodel.Cell;
import org.apache.poi.ss.usermodel.CellStyle;
import org.apache.poi.ss.usermodel.CellType;
import org.apache.poi.ss.usermodel.DataFormatter;
import org.apache.poi.ss.usermodel.Font;
import org.apache.poi.ss.usermodel.Row;
import org.apache.poi.ss.usermodel.Sheet;
import org.apache.poi.ss.usermodel.Workbook;
import org.apache.poi.xssf.usermodel.XSSFWorkbook;

final class HistoryStore {
    private static final String CSV_HEADER =
        "Date,Shift,Supervisor,Department,"
        + "Time,ScheduledTime,PlannedBreaks,"
        + "Downtime,TargetProduction,"
        + "ActualProduction,RejectedUnits,"
        + "DowntimeReason,DowntimeNotes,"
        + "Availability,Performance,"
        + "Quality,OPE";

    private static final String[] EXCEL_HEADERS = {
        "Date",
        "Shift",
        "Supervisor",
        "Department",
        "Time",
        "Scheduled PT",
        "Planned Breaks",
        "Downtime",
        "Target Production",
        "Actual Production",
        "Rejected Units",
        "Downtime Reason",
        "Downtime Notes",
        "Availability",
        "Performance",
        "Quality",
        "OPE"
    };

    private static final int[] EXCEL_COLUMN_WIDTHS = {
        12, 14, 20, 14, 12, 16, 16, 13, 20,
        20, 16, 24, 40, 16, 16, 14, 14
    };

    private static final DateTimeFormatter TIME_FORMAT =
        DateTimeFormatter.ofPattern("HH:mm:ss");

    private final Path historyFolder = Paths.get(
        System.getProperty("user.home"),
        "Documents",
        "OPE Calculator"
    );
    private final Path legacyCsvFile = historyFolder.resolve("ope_history.csv");
    private final Path excelHistoryFile = historyFolder.resolve("OPE_History.xlsx");

    record ShiftRecord(
        String date,
        String shift,
        String supervisor,
        String department,
        double scheduledProductionTime,
        double plannedBreaks,
        double downtime,
        double targetProduction,
        double actualProduction,
        double rejectedUnits,
        String downtimeReason,
        String downtimeNotes,
        double availability,
        double performance,
        double quality,
        double ope
    ) {}

    // Return the folder used for application history.
    Path historyFolder() {
        return historyFolder;
    }

    // Return the authoritative Excel history file.
    Path excelHistoryFile() {
        return excelHistoryFile;
    }

    // Check whether an Excel history workbook exists.
    boolean hasExcelHistory() {
        return Files.exists(excelHistoryFile);
    }

    // Include pre-versioned CSV history when checking whether history exists.
    boolean hasAnyHistory() {
        return hasExcelHistory() || Files.exists(legacyCsvFile);
    }

    // Create the history folder before opening it in the desktop file manager.
    void ensureHistoryFolderExists() throws IOException {
        Files.createDirectories(historyFolder);
    }

    // Append a shift record to the authoritative Excel workbook.
    void saveRecord(ShiftRecord record) throws IOException {
        ensureHistoryFolderExists();

        Workbook workbook = hasExcelHistory()
            ? openWorkbook()
            : createWorkbookWithHeaders();

        try (Workbook workbookToClose = workbook) {
            if (workbookToClose.getNumberOfSheets() == 0) {
                throw new IOException("History file format is invalid.");
            }

            Sheet sheet = workbookToClose.getSheetAt(0);
            sheet.createFreezePane(0, 1);
            Row row = sheet.createRow(sheet.getLastRowNum() + 1);

            row.createCell(0).setCellValue(record.date());
            row.createCell(1).setCellValue(record.shift());
            row.createCell(2).setCellValue(record.supervisor());
            row.createCell(3).setCellValue(record.department());
            row.createCell(4).setCellValue(LocalTime.now().format(TIME_FORMAT));
            row.createCell(5).setCellValue(record.scheduledProductionTime());
            row.createCell(6).setCellValue(record.plannedBreaks());
            row.createCell(7).setCellValue(record.downtime());
            row.createCell(8).setCellValue(record.targetProduction());
            row.createCell(9).setCellValue(record.actualProduction());
            row.createCell(10).setCellValue(record.rejectedUnits());
            row.createCell(11).setCellValue(record.downtimeReason());
            row.createCell(12).setCellValue(record.downtimeNotes());
            row.createCell(13).setCellValue(record.availability());
            row.createCell(14).setCellValue(record.performance());
            row.createCell(15).setCellValue(record.quality());
            row.createCell(16).setCellValue(record.ope());

            try (FileOutputStream output = new FileOutputStream(excelHistoryFile.toFile())) {
                workbookToClose.write(output);
            }
        }
    }

    // Copy the authoritative workbook to the user-selected export path.
    void exportExcel(Path destination) throws IOException {
        Files.copy(
            excelHistoryFile,
            destination,
            StandardCopyOption.REPLACE_EXISTING
        );
    }

    // Generate the CSV export from Excel so both formats cannot drift apart.
    boolean exportCsv(Path destination) throws IOException {
        try (Workbook workbook = openWorkbook()) {
            if (workbook.getNumberOfSheets() == 0) {
                throw new IOException("History file format is invalid.");
            }

            Sheet sheet = workbook.getSheetAt(0);
            Row header = sheet.getRow(0);
            if (header == null || !hasValidExcelHeaders(header)) {
                throw new IOException("History file format is invalid.");
            }

            if (sheet.getLastRowNum() < 1) {
                return false;
            }

            DataFormatter formatter = new DataFormatter();
            try (BufferedWriter writer = Files.newBufferedWriter(
                    destination,
                    StandardCharsets.UTF_8
            )) {
                writer.write(CSV_HEADER);
                writer.newLine();

                for (int rowIndex = 1; rowIndex <= sheet.getLastRowNum(); rowIndex++) {
                    Row row = sheet.getRow(rowIndex);
                    if (row == null) {
                        continue;
                    }

                    for (int columnIndex = 0; columnIndex < EXCEL_HEADERS.length; columnIndex++) {
                        if (columnIndex > 0) {
                            writer.write(",");
                        }

                        Cell cell = row.getCell(
                            columnIndex,
                            Row.MissingCellPolicy.RETURN_BLANK_AS_NULL
                        );
                        String value = cell == null
                            ? ""
                            : formatter.formatCellValue(cell);

                        if (columnIndex >= 13 && columnIndex <= 16 && !value.isEmpty()) {
                            value += "%";
                        }

                        writer.write(escapeCSV(value));
                    }

                    writer.newLine();
                }
            }

            return true;
        }
    }

    // Remove the workbook and any legacy CSV left by an earlier version.
    void clearHistory() throws IOException {
        Files.deleteIfExists(legacyCsvFile);
        Files.deleteIfExists(excelHistoryFile);
    }

    // Create a workbook with the expected columns and readable default widths.
    private Workbook createWorkbookWithHeaders() {
        Workbook workbook = new XSSFWorkbook();
        Sheet sheet = workbook.createSheet("Shift History");
        Row header = sheet.createRow(0);
        CellStyle headerStyle = workbook.createCellStyle();
        Font font = workbook.createFont();
        font.setBold(true);
        headerStyle.setFont(font);

        for (int i = 0; i < EXCEL_HEADERS.length; i++) {
            Cell cell = header.createCell(i);
            cell.setCellValue(EXCEL_HEADERS[i]);
            cell.setCellStyle(headerStyle);
            sheet.setColumnWidth(i, EXCEL_COLUMN_WIDTHS[i] * 256);
        }

        return workbook;
    }

    // Load the existing workbook for an append or export operation.
    private Workbook openWorkbook() throws IOException {
        try (FileInputStream input = new FileInputStream(excelHistoryFile.toFile())) {
            return new XSSFWorkbook(input);
        }
    }

    // Confirm the source workbook still matches the expected export layout.
    private boolean hasValidExcelHeaders(Row header) {
        for (int i = 0; i < EXCEL_HEADERS.length; i++) {
            Cell cell = header.getCell(i);
            if (cell == null
                    || cell.getCellType() != CellType.STRING
                    || !EXCEL_HEADERS[i].equals(cell.getStringCellValue())) {
                return false;
            }
        }
        return true;
    }

    // Quote CSV fields and escape embedded quotation marks.
    private String escapeCSV(String value) {
        if (value == null) {
            return "";
        }

        return "\"" + value.replace("\"", "\"\"") + "\"";
    }
}
