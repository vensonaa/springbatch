package com.example.processor;

import com.example.model.User;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.batch.item.ItemProcessor;
import org.springframework.stereotype.Component;

import java.util.regex.Pattern;

@Component
public class UserItemProcessor implements ItemProcessor<User, User> {

    private static final Logger log = LoggerFactory.getLogger(UserItemProcessor.class);
    private static final Pattern EMAIL_PATTERN = Pattern.compile("^[A-Za-z0-9+_.-]+@(.+)$");

    @Override
    public User process(User user) throws Exception {
        // Validate email
        if (user.getEmail() == null || !isValidEmail(user.getEmail())) {
            log.warn("Invalid email for user: {} {}", user.getFirstName(), user.getLastName());
            return null; // Skip this record
        }

        // Validate required fields
        if (user.getFirstName() == null || user.getFirstName().trim().isEmpty()) {
            log.warn("Missing first name for user with email: {}", user.getEmail());
            return null;
        }

        if (user.getLastName() == null || user.getLastName().trim().isEmpty()) {
            log.warn("Missing last name for user with email: {}", user.getEmail());
            return null;
        }

        // Transform data
        User transformedUser = new User();
        transformedUser.setFirstName(user.getFirstName().trim());
        transformedUser.setLastName(user.getLastName().trim());
        transformedUser.setEmail(user.getEmail().toLowerCase().trim());
        transformedUser.setPhoneNumber(user.getPhoneNumber() != null ? user.getPhoneNumber().trim() : null);
        transformedUser.setDepartment(user.getDepartment() != null ? user.getDepartment().trim() : null);
        transformedUser.setSalary(user.getSalary());
        transformedUser.setHireDate(user.getHireDate());

        // Business logic: Capitalize names
        transformedUser.setFirstName(capitalize(transformedUser.getFirstName()));
        transformedUser.setLastName(capitalize(transformedUser.getLastName()));

        // Business logic: Set default department if not specified
        if (transformedUser.getDepartment() == null || transformedUser.getDepartment().isEmpty()) {
            transformedUser.setDepartment("General");
        }

        // Business logic: Validate salary
        if (transformedUser.getSalary() == null || transformedUser.getSalary() < 0) {
            transformedUser.setSalary(0.0);
        }

        log.info("Converting ({}) into ({})", user, transformedUser);
        return transformedUser;
    }

    private boolean isValidEmail(String email) {
        return email != null && EMAIL_PATTERN.matcher(email).matches();
    }

    private String capitalize(String str) {
        if (str == null || str.isEmpty()) {
            return str;
        }
        return str.substring(0, 1).toUpperCase() + str.substring(1).toLowerCase();
    }
}
