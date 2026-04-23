package com.inventory.util;

import com.opencsv.CSVReader;
import com.opencsv.CSVWriter;
import com.opencsv.exceptions.CsvException;
import org.springframework.stereotype.Component;

import java.io.*;
import java.util.ArrayList;
import java.util.List;

@Component
public class CsvUtil {

    public List<String[]> readAll(String filePath) {
        List<String[]> records = new ArrayList<>();
        File file = new File(filePath);
        if (!file.exists()) return records;

        try (CSVReader reader = new CSVReader(new FileReader(file))) {
            List<String[]> all = reader.readAll();
            if (all.size() > 1) {
                records = all.subList(1, all.size()); // skip header
            }
        } catch (IOException | CsvException e) {
            System.err.println("Error reading CSV: " + filePath + " - " + e.getMessage());
        }
        return records;
    }

    public String[] readHeader(String filePath) {
        File file = new File(filePath);
        if (!file.exists()) return new String[]{};
        try (CSVReader reader = new CSVReader(new FileReader(file))) {
            String[] header = reader.readNext();
            return header != null ? header : new String[]{};
        } catch (IOException | CsvException e) {
            return new String[]{};
        }
    }

    public void appendRow(String filePath, String[] row) {
        try (CSVWriter writer = new CSVWriter(new FileWriter(filePath, true))) {
            writer.writeNext(row);
        } catch (IOException e) {
            System.err.println("Error appending to CSV: " + filePath + " - " + e.getMessage());
        }
    }

    public void writeAll(String filePath, String[] header, List<String[]> rows) {
        try (CSVWriter writer = new CSVWriter(new FileWriter(filePath, false))) {
            writer.writeNext(header);
            writer.writeAll(rows);
        } catch (IOException e) {
            System.err.println("Error writing CSV: " + filePath + " - " + e.getMessage());
        }
    }

    public int getNextId(String filePath, int idColumnIndex) {
        List<String[]> rows = readAll(filePath);
        int maxId = 500;
        for (String[] row : rows) {
            try {
                int id = Integer.parseInt(row[idColumnIndex].trim());
                if (id > maxId) maxId = id;
            } catch (NumberFormatException ignored) {}
        }
        return maxId + 1;
    }
}
