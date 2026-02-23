package com.nuketree3.example.abd.add;


import org.apache.poi.ss.usermodel.*;
import org.apache.poi.xssf.usermodel.XSSFWorkbook;

import java.io.*;
import java.time.LocalDateTime;
import java.time.format.DateTimeFormatter;
import java.util.Map;

public class TMOExporter {

    public static void exportToTxt(TMOAnalysisResult result, String filePath) throws IOException {
        try (PrintWriter writer = new PrintWriter(new FileWriter(filePath))) {
            writer.println(result.toFormattedString());
            writer.println("\n=== Детали анализа ===");
            writer.println("Сгенерировано: " + LocalDateTime.now());
            writer.println("Система: Транспортно-логистическая сеть");
        }
    }

    public static void exportToExcel(TMOAnalysisResult result, String filePath) throws IOException {
        Workbook workbook = new XSSFWorkbook();
        Sheet sheet = workbook.createSheet("ТМО Анализ");

        CellStyle headerStyle = workbook.createCellStyle();
        headerStyle.setFillForegroundColor(IndexedColors.LIGHT_BLUE.getIndex());
        headerStyle.setFillPattern(FillPatternType.SOLID_FOREGROUND);
        Font headerFont = workbook.createFont();
        headerFont.setBold(true);
        headerStyle.setFont(headerFont);

        CellStyle resultStyle = workbook.createCellStyle();
        resultStyle.setFillForegroundColor(IndexedColors.LIGHT_GREEN.getIndex());
        resultStyle.setFillPattern(FillPatternType.SOLID_FOREGROUND);

        int rowNum = 0;

        Row headerRow = sheet.createRow(rowNum++);
        Cell headerCell = headerRow.createCell(0);
        headerCell.setCellValue("Анализ ТМО - " + result.getAnalysisType());
        headerCell.setCellStyle(headerStyle);

        Row timeRow = sheet.createRow(rowNum++);
        timeRow.createCell(0).setCellValue("Время анализа:");
        timeRow.createCell(1).setCellValue(result.getTimestamp().toString());

        rowNum++;

        Row paramHeader = sheet.createRow(rowNum++);
        paramHeader.createCell(0).setCellValue("ПАРАМЕТРЫ");
        paramHeader.getCell(0).setCellStyle(headerStyle);

        for (Map.Entry<String, Object> entry : result.getParameters().entrySet()) {
            Row row = sheet.createRow(rowNum++);
            row.createCell(0).setCellValue(entry.getKey());
            row.createCell(1).setCellValue(entry.getValue().toString());
        }

        rowNum++;

        Row resultHeader = sheet.createRow(rowNum++);
        resultHeader.createCell(0).setCellValue("РЕЗУЛЬТАТЫ");
        resultHeader.getCell(0).setCellStyle(resultStyle);

        for (Map.Entry<String, Object> entry : result.getResults().entrySet()) {
            Row row = sheet.createRow(rowNum++);
            row.createCell(0).setCellValue(entry.getKey());
            row.createCell(1).setCellValue(entry.getValue().toString());
        }

        rowNum++;

        if (!result.getRecommendations().isEmpty()) {
            Row recHeader = sheet.createRow(rowNum++);
            recHeader.createCell(0).setCellValue("РЕКОМЕНДАЦИИ");
            recHeader.getCell(0).setCellStyle(headerStyle);

            for (String recommendation : result.getRecommendations()) {
                Row row = sheet.createRow(rowNum++);
                row.createCell(0).setCellValue(recommendation);
            }
        }

        for (int i = 0; i < 2; i++) {
            sheet.autoSizeColumn(i);
        }
        try (FileOutputStream fileOut = new FileOutputStream(filePath)) {
            workbook.write(fileOut);
        }

        workbook.close();
    }

    public static String generateFileName(String prefix) {
        DateTimeFormatter formatter = DateTimeFormatter.ofPattern("yyyyMMdd_HHmmss");
        return prefix + "_" + LocalDateTime.now().format(formatter);
    }
}