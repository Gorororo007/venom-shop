package org.example.practos81.repository;

import org.example.practos81.model.Employee;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Query;
import org.springframework.stereotype.Repository;

import java.util.List;
import java.util.Optional;

@Repository
public interface EmployeeRepository extends JpaRepository<Employee, Long> {
    Optional<Employee> findByEmail(String email);
    boolean existsByEmail(String email);
    
    @Query("SELECT COUNT(e) FROM Employee e WHERE e.role = 'ADMIN'")
    long countByRoleAdmin();
    
    List<Employee> findByRole(String role);
}

