package com.example.config;

import com.example.model.User;
import com.example.processor.UserItemProcessor;
import com.example.reader.CsvItemReader;
import com.example.writer.UserItemWriter;
import org.springframework.batch.core.Job;
import org.springframework.batch.core.Step;
import org.springframework.batch.core.job.builder.JobBuilder;
import org.springframework.batch.core.repository.JobRepository;
import org.springframework.batch.core.step.builder.StepBuilder;
import org.springframework.batch.item.ItemProcessor;
import org.springframework.batch.item.ItemReader;
import org.springframework.batch.item.ItemWriter;
import org.springframework.batch.item.file.FlatFileItemReader;
import org.springframework.batch.item.file.mapping.BeanWrapperFieldSetMapper;
import org.springframework.batch.item.file.mapping.DefaultLineMapper;
import org.springframework.batch.item.file.mapping.FieldSetMapper;
import org.springframework.batch.item.file.transform.DelimitedLineTokenizer;
import org.springframework.batch.item.file.transform.FieldSet;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.context.annotation.Bean;
import org.springframework.context.annotation.Configuration;
import org.springframework.core.io.ClassPathResource;
import org.springframework.transaction.PlatformTransactionManager;
import org.springframework.validation.BindException;

import java.time.LocalDate;
import java.time.format.DateTimeFormatter;



@Configuration
public class BatchConfig {

    @Autowired
    private UserItemWriter userItemWriter;

    @Bean
    public Job importUserJob(JobRepository jobRepository, Step step1) {
        return new JobBuilder("importUserJob", jobRepository)
                .start(step1)
                .build();
    }

    @Bean
    public Step step1(JobRepository jobRepository, PlatformTransactionManager transactionManager) {
        return new StepBuilder("step1", jobRepository)
                .<User, User>chunk(10, transactionManager)
                .reader(reader())
                .processor(processor())
                .writer(writer())
                .build();
    }

    @Bean
    public ItemReader<User> reader() {
        FlatFileItemReader<User> reader = new FlatFileItemReader<>();
        reader.setResource(new ClassPathResource("sample-data.csv"));
        reader.setLinesToSkip(1); // Skip header

        DefaultLineMapper<User> lineMapper = new DefaultLineMapper<>();
        DelimitedLineTokenizer tokenizer = new DelimitedLineTokenizer();
        tokenizer.setNames("firstName", "lastName", "email", "phoneNumber", "department", "salary", "hireDate");

        // Custom FieldSetMapper to handle date conversion
        FieldSetMapper<User> fieldSetMapper = new FieldSetMapper<User>() {
            @Override
            public User mapFieldSet(FieldSet fieldSet) throws BindException {
                User user = new User();
                user.setFirstName(fieldSet.readString("firstName"));
                user.setLastName(fieldSet.readString("lastName"));
                user.setEmail(fieldSet.readString("email"));
                user.setPhoneNumber(fieldSet.readString("phoneNumber"));
                user.setDepartment(fieldSet.readString("department"));
                user.setSalary(fieldSet.readDouble("salary"));
                
                // Handle date conversion
                String hireDateStr = fieldSet.readString("hireDate");
                if (hireDateStr != null && !hireDateStr.trim().isEmpty()) {
                    try {
                        LocalDate hireDate = LocalDate.parse(hireDateStr, DateTimeFormatter.ofPattern("yyyy-MM-dd"));
                        user.setHireDate(hireDate);
                    } catch (Exception e) {
                        // Set current date if parsing fails
                        user.setHireDate(LocalDate.now());
                    }
                } else {
                    user.setHireDate(LocalDate.now());
                }
                
                return user;
            }
        };

        lineMapper.setLineTokenizer(tokenizer);
        lineMapper.setFieldSetMapper(fieldSetMapper);

        reader.setLineMapper(lineMapper);
        return reader;
    }

    @Bean
    public ItemProcessor<User, User> processor() {
        return new UserItemProcessor();
    }

    @Bean
    public ItemWriter<User> writer() {
        return userItemWriter;
    }
}
