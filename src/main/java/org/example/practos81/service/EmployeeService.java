package org.example.practos81.service;

import org.example.practos81.exception.BadRequestException;
import org.example.practos81.exception.ResourceNotFoundException;
import org.example.practos81.model.Employee;
import org.example.practos81.repository.EmployeeRepository;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.security.crypto.password.PasswordEncoder;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.util.List;

@Service
@Transactional
public class EmployeeService {

    private final EmployeeRepository employeeRepository;
    private final PasswordEncoder passwordEncoder;

    @Autowired
    public EmployeeService(EmployeeRepository employeeRepository, PasswordEncoder passwordEncoder) {
        this.employeeRepository = employeeRepository;
        this.passwordEncoder = passwordEncoder;
    }

    public List<Employee> getAllEmployees() {
        return employeeRepository.findAll();
    }

    public Employee getEmployeeById(Long id) {
        return employeeRepository.findById(id)
            .orElseThrow(() -> new ResourceNotFoundException("Сотрудник с ID " + id + " не найден"));
    }

    public Employee getEmployeeByEmail(String email) {
        return employeeRepository.findByEmail(email)
            .orElseThrow(() -> new ResourceNotFoundException("Сотрудник с email " + email + " не найден"));
    }

    public Employee createEmployee(Employee employee) {
        if (employeeRepository.existsByEmail(employee.getEmail())) {
            throw new BadRequestException("Сотрудник с email " + employee.getEmail() + " уже существует");
        }
        // Устанавливаем роль по умолчанию, если не указана
        if (employee.getRole() == null || employee.getRole().isEmpty()) {
            employee.setRole("EMPLOYEE");
        } else {
            // Приводим роль к верхнему регистру
            employee.setRole(employee.getRole().toUpperCase());
        }
        employee.setPassword(passwordEncoder.encode(employee.getPassword()));
        return employeeRepository.save(employee);
    }

    public Employee updateEmployee(Long id, Employee employeeDetails) {
        Employee employee = getEmployeeById(id);
        
        if (!employee.getEmail().equals(employeeDetails.getEmail()) && 
            employeeRepository.existsByEmail(employeeDetails.getEmail())) {
            throw new BadRequestException("Сотрудник с email " + employeeDetails.getEmail() + " уже существует");
        }

        employee.setName(employeeDetails.getName());
        employee.setPosition(employeeDetails.getPosition());
        employee.setPhone(employeeDetails.getPhone());
        employee.setEmail(employeeDetails.getEmail());
        // Приводим роль к верхнему регистру
        if (employeeDetails.getRole() != null && !employeeDetails.getRole().isEmpty()) {
            employee.setRole(employeeDetails.getRole().toUpperCase());
        }
        
        if (employeeDetails.getPassword() != null && !employeeDetails.getPassword().isEmpty()) {
            employee.setPassword(passwordEncoder.encode(employeeDetails.getPassword()));
        }

        return employeeRepository.save(employee);
    }

    public void deleteEmployee(Long id) {
        Employee employee = getEmployeeById(id);
        employeeRepository.delete(employee);
    }

    public Employee createAdmin(Employee employee) {
        if (employeeRepository.existsByEmail(employee.getEmail())) {
            throw new BadRequestException("Сотрудник с email " + employee.getEmail() + " уже существует");
        }
        employee.setRole("ADMIN");
        employee.setPassword(passwordEncoder.encode(employee.getPassword()));
        return employeeRepository.save(employee);
    }

    public boolean hasAdminUsers() {
        return employeeRepository.countByRoleAdmin() > 0;
    }
}

