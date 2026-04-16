package com.digicore.config.utils;

import org.apache.poi.ss.usermodel.*;
import org.apache.poi.xssf.usermodel.XSSFWorkbook;

import java.io.ByteArrayOutputStream;
import java.lang.reflect.Field;
import java.time.format.DateTimeFormatter;
import java.util.Base64;
import java.util.List;

public class GenericExcelExporter {

    public static <T> String exportToExcelBase64(List<T> dataList) throws Exception {
        if (dataList == null || dataList.isEmpty()) {
            return null;
        }

        Class<?> clazz = dataList.get(0).getClass();
        Field[] fields = clazz.getDeclaredFields();

        try (Workbook workbook = new XSSFWorkbook()) {
            Sheet sheet = workbook.createSheet(clazz.getSimpleName());

            int rowIndex = 0;
            Row headerRow = sheet.createRow(rowIndex++);

            // Header
            for (int i = 0; i < fields.length; i++) {
                fields[i].setAccessible(true);
                headerRow.createCell(i).setCellValue(fields[i].getName());
            }

            // Data rows
            DateTimeFormatter dtf = DateTimeFormatter.ofPattern("yyyy-MM-dd HH:mm:ss");
            for (T item : dataList) {
                Row row = sheet.createRow(rowIndex++);
                for (int i = 0; i < fields.length; i++) {
                    Object value = fields[i].get(item);
                    String cellValue;

                    if (value instanceof java.time.LocalDateTime) {
                        cellValue = dtf.format((java.time.LocalDateTime) value);
                    } else {
                        cellValue = value != null ? value.toString() : "";
                    }

                    row.createCell(i).setCellValue(cellValue);
                }
            }

            // Autosize columns
            for (int i = 0; i < fields.length; i++) {
                sheet.autoSizeColumn(i);
            }

            // Write to byte array and convert to Base64
            ByteArrayOutputStream out = new ByteArrayOutputStream();
            workbook.write(out);
            return Base64.getEncoder().encodeToString(out.toByteArray());
        }
    }
}
