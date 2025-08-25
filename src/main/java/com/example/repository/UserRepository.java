package com.example.repository;

import com.example.model.User;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Query;
import org.springframework.stereotype.Repository;

import java.util.List;
import java.util.Optional;

@Repository
public interface UserRepository extends JpaRepository<User, Long> {
    
    Optional<User> findByEmail(String email);
    
    List<User> findByDepartment(String department);
    
    @Query("SELECT u FROM User u WHERE u.salary > ?1")
    List<User> findUsersWithSalaryGreaterThan(Double salary);
    
    @Query("SELECT COUNT(u) FROM User u WHERE u.department = ?1")
    Long countByDepartment(String department);
    
    @Query("SELECT AVG(u.salary) FROM User u WHERE u.department = ?1")
    Double getAverageSalaryByDepartment(String department);
}
