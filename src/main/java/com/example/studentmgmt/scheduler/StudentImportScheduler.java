package com.example.studentmgmt.scheduler;

import com.example.studentmgmt.dto.StudentDTO;
import com.example.studentmgmt.service.StudentService;
import jakarta.annotation.PostConstruct;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.core.io.ClassPathResource;
import org.springframework.scheduling.annotation.Scheduled;
import org.springframework.stereotype.Component;

import java.io.BufferedReader;
import java.io.IOException;
import java.io.InputStreamReader;
import java.util.ArrayList;
import java.util.List;
import java.util.concurrent.atomic.AtomicInteger;

/**
 * Scheduler that reads student data from CSV file and inserts one record every 15 seconds.
 * Sends WebSocket notification when each student is created.
 */
@Component
public class StudentImportScheduler {

    private static final Logger logger = LoggerFactory.getLogger(StudentImportScheduler.class);

    private final StudentService studentService;
    private final List<String[]> studentData = new ArrayList<>();
    private final AtomicInteger currentIndex = new AtomicInteger(0);
    private boolean dataLoaded = false;

    @Value("${scheduler.student-import.enabled:true}")
    private boolean schedulerEnabled;

    public StudentImportScheduler(StudentService studentService) {
        this.studentService = studentService;
    }

    @PostConstruct
    public void init() {
        loadCsvData();
    }

    /**
     * Load student data from CSV file at startup
     */
    private void loadCsvData() {
        try {
            ClassPathResource resource = new ClassPathResource("test-students.csv");
            try (BufferedReader reader = new BufferedReader(new InputStreamReader(resource.getInputStream()))) {
                String line;
                boolean isFirstLine = true;
                
                while ((line = reader.readLine()) != null) {
                    // Skip header line
                    if (isFirstLine) {
                        isFirstLine = false;
                        continue;
                    }
                    
                    String[] parts = line.split(",");
                    if (parts.length >= 3) {
                        studentData.add(parts);
                    }
                }
                
                dataLoaded = true;
                logger.info("========== CSV Data Loaded ==========");
                logger.info("Total students to import: {}", studentData.size());
                logger.info("Scheduler enabled: {}", schedulerEnabled);
                logger.info("Import interval: 15 seconds");
                logger.info("======================================");
            }
        } catch (IOException e) {
            logger.error("Failed to load CSV file: {}", e.getMessage());
            dataLoaded = false;
        }
    }

    /**
     * Scheduled task that runs every 15 seconds.
     * Reads the next line from CSV and inserts student into DB.
     * Sends WebSocket notification via StudentService.
     */
    @Scheduled(fixedRate = 15000, initialDelay = 15000)
    public void importNextStudent() {
        if (!schedulerEnabled) {
            logger.debug("Scheduler is disabled, skipping import");
            return;
        }

        if (!dataLoaded || studentData.isEmpty()) {
            logger.warn("No student data available for import");
            return;
        }

        int index = currentIndex.get();
        
        // Check if we've processed all students
        if (index >= studentData.size()) {
            logger.info("========== All Students Imported ==========");
            logger.info("Total students imported: {}", studentData.size());
            logger.info("Scheduler will restart from beginning on next cycle");
            logger.info("============================================");
            currentIndex.set(0); // Reset to start over
            return;
        }

        String[] studentRecord = studentData.get(index);
        String firstName = studentRecord[0].trim();
        String lastName = studentRecord[1].trim();
        String email = studentRecord[2].trim();

        try {
            // Create StudentDTO
            StudentDTO studentDTO = new StudentDTO();
            studentDTO.setFirstName(firstName);
            studentDTO.setLastName(lastName);
            studentDTO.setEmail(email);

            // Insert student (this will also send WebSocket notification)
            StudentDTO savedStudent = studentService.createStudent(studentDTO);

            logger.info("========== Student Imported ==========");
            logger.info("Index: {}/{}", index + 1, studentData.size());
            logger.info("Name: {} {}", firstName, lastName);
            logger.info("Email: {}", email);
            logger.info("Student ID: {}", savedStudent.getId());
            logger.info("WebSocket notification sent!");
            logger.info("Next import in 15 seconds...");
            logger.info("=======================================");

            // Move to next index
            currentIndex.incrementAndGet();

        } catch (IllegalArgumentException e) {
            // Email already exists, skip and move to next
            logger.warn("Skipping student {} {} - Email already exists: {}", firstName, lastName, email);
            currentIndex.incrementAndGet();
        } catch (Exception e) {
            logger.error("Failed to import student {} {}: {}", firstName, lastName, e.getMessage());
            // Move to next anyway to avoid getting stuck
            currentIndex.incrementAndGet();
        }
    }

    /**
     * Get current progress information
     */
    public String getProgress() {
        int current = currentIndex.get();
        int total = studentData.size();
        return String.format("Progress: %d/%d students imported (%.1f%%)", 
                current, total, (current * 100.0 / total));
    }

    /**
     * Reset the import to start from beginning
     */
    public void reset() {
        currentIndex.set(0);
        logger.info("Student import scheduler reset to beginning");
    }

    /**
     * Check if scheduler is enabled
     */
    public boolean isEnabled() {
        return schedulerEnabled;
    }

    /**
     * Get total count of students in CSV
     */
    public int getTotalStudents() {
        return studentData.size();
    }

    /**
     * Get current index (number of students processed)
     */
    public int getCurrentIndex() {
        return currentIndex.get();
    }
}
