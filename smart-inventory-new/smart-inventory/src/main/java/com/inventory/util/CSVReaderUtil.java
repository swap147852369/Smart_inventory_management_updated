package com.inventory.util;

import com.opencsv.CSVReader;
import com.opencsv.exceptions.CsvException;
import org.springframework.stereotype.Component;

import java.io.File;
import java.io.FileReader;
import java.io.IOException;
import java.util.ArrayList;
import java.util.List;

@Component
public class CSVReaderUtil {

    public List<String[]> readAll(String filePath) {
        List<String[]> records = new ArrayList<>();
        File file = new File(filePath);
        if (!file.exists()) {
            return records;
        }

        try (CSVReader reader = new CSVReader(new FileReader(file))) {
            List<String[]> all = reader.readAll();
            if (all.size() > 1) {
                records = all.subList(1, all.size());
            }
        } catch (IOException | CsvException e) {
            System.err.println("Error reading CSV: " + filePath + " - " + e.getMessage());
        }
        return records;
    }

    public String[] readHeader(String filePath) {
        File file = new File(filePath);
        if (!file.exists()) {
            return new String[]{};
        }
        try (CSVReader reader = new CSVReader(new FileReader(file))) {
            String[] header = reader.readNext();
            return header != null ? header : new String[]{};
        } catch (IOException | CsvException e) {
            System.err.println("Error reading CSV header: " + filePath + " - " + e.getMessage());
            return new String[]{};
        }
    }

    public int getNextId(String filePath, int idColumnIndex) {
        List<String[]> rows = readAll(filePath);
        int maxId = 500;
        for (String[] row : rows) {
            if (row.length <= idColumnIndex) {
                continue;
            }
            try {
                int id = Integer.parseInt(row[idColumnIndex].trim());
                if (id > maxId) {
                    maxId = id;
                }
            } catch (NumberFormatException ignored) {
            }
        }
        return maxId + 1;
    }
}
