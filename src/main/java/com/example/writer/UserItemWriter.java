package com.example.writer;

import com.example.model.User;
import com.example.repository.UserRepository;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.batch.item.Chunk;
import org.springframework.batch.item.ItemWriter;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Component;

@Component
public class UserItemWriter implements ItemWriter<User> {

    private static final Logger log = LoggerFactory.getLogger(UserItemWriter.class);

    @Autowired
    private UserRepository userRepository;

    @Override
    public void write(Chunk<? extends User> chunk) throws Exception {
        log.info("Writing {} users to database", chunk.size());
        
        for (User user : chunk.getItems()) {
            try {
                // Check if user already exists by email
                if (userRepository.findByEmail(user.getEmail()).isPresent()) {
                    log.warn("User with email {} already exists, skipping", user.getEmail());
                    continue;
                }
                
                User savedUser = userRepository.save(user);
                log.info("Saved user: {} {} with ID: {}", 
                    savedUser.getFirstName(), 
                    savedUser.getLastName(), 
                    savedUser.getId());
                    
            } catch (Exception e) {
                log.error("Error saving user: {} {}", user.getFirstName(), user.getLastName(), e);
                throw e;
            }
        }
        
        log.info("Successfully wrote {} users to database", chunk.size());
    }
}
