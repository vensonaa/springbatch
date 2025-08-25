package com.example.reader;

import com.example.model.User;
import com.opencsv.CSVReader;
import com.opencsv.exceptions.CsvValidationException;
import org.springframework.batch.item.ItemReader;
import org.springframework.batch.item.NonTransientResourceException;
import org.springframework.batch.item.ParseException;
import org.springframework.batch.item.UnexpectedInputException;
import org.springframework.stereotype.Component;

import java.io.FileReader;
import java.io.IOException;
import java.time.LocalDate;
import java.time.format.DateTimeFormatter;

@Component
public class CsvItemReader implements ItemReader<User> {
    
    private CSVReader csvReader;
    private boolean isInitialized = false;
    private String[] currentLine;
    
    public void setResource(String filePath) {
        try {
            this.csvReader = new CSVReader(new FileReader(filePath));
            this.isInitialized = true;
            // Skip header
            csvReader.readNext();
        } catch (IOException | CsvValidationException e) {
            throw new RuntimeException("Error reading CSV file: " + filePath, e);
        }
    }
    
    @Override
    public User read() throws Exception, UnexpectedInputException, ParseException, NonTransientResourceException {
        if (!isInitialized) {
            return null;
        }
        
        try {
            currentLine = csvReader.readNext();
            if (currentLine == null) {
                return null;
            }
            
            return parseUserFromCsvLine(currentLine);
        } catch (CsvValidationException | IOException e) {
            throw new RuntimeException("Error reading CSV line", e);
        }
    }
    
    private User parseUserFromCsvLine(String[] line) {
        if (line.length < 7) {
            throw new IllegalArgumentException("Invalid CSV line format. Expected 7 columns.");
        }
        
        User user = new User();
        user.setFirstName(line[0]);
        user.setLastName(line[1]);
        user.setEmail(line[2]);
        user.setPhoneNumber(line[3]);
        user.setDepartment(line[4]);
        
        try {
            user.setSalary(Double.parseDouble(line[5]));
        } catch (NumberFormatException e) {
            user.setSalary(0.0);
        }
        
        try {
            DateTimeFormatter formatter = DateTimeFormatter.ofPattern("yyyy-MM-dd");
            user.setHireDate(LocalDate.parse(line[6], formatter));
        } catch (Exception e) {
            user.setHireDate(LocalDate.now());
        }
        
        return user;
    }
    
    public void close() {
        if (csvReader != null) {
            try {
                csvReader.close();
            } catch (IOException e) {
                // Log error
            }
        }
    }
}
