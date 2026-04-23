package com.inventory.util;

import com.opencsv.CSVWriter;
import org.springframework.stereotype.Component;

import java.io.File;
import java.io.FileWriter;
import java.io.IOException;
import java.util.List;

@Component
public class CSVWriterUtil {

    public void appendRow(String filePath, String[] row) {
        try {
            File file = new File(filePath);
            File parent = file.getParentFile();
            if (parent != null && !parent.exists()) {
                parent.mkdirs();
            }
            try (CSVWriter writer = new CSVWriter(new FileWriter(file, true))) {
                writer.writeNext(row);
            }
        } catch (IOException e) {
            System.err.println("Error appending to CSV: " + filePath + " - " + e.getMessage());
        }
    }

    public void writeAll(String filePath, String[] header, List<String[]> rows) {
        try {
            File file = new File(filePath);
            File parent = file.getParentFile();
            if (parent != null && !parent.exists()) {
                parent.mkdirs();
            }
            try (CSVWriter writer = new CSVWriter(new FileWriter(file, false))) {
                writer.writeNext(header);
                writer.writeAll(rows);
            }
        } catch (IOException e) {
            System.err.println("Error writing CSV: " + filePath + " - " + e.getMessage());
        }
    }
}
