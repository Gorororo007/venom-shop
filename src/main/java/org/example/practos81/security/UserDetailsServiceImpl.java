package org.example.practos81.security;

import org.example.practos81.model.Customer;
import org.example.practos81.model.Employee;
import org.example.practos81.repository.CustomerRepository;
import org.example.practos81.repository.EmployeeRepository;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.security.core.authority.SimpleGrantedAuthority;
import org.springframework.security.core.userdetails.User;
import org.springframework.security.core.userdetails.UserDetails;
import org.springframework.security.core.userdetails.UserDetailsService;
import org.springframework.security.core.userdetails.UsernameNotFoundException;
import org.springframework.stereotype.Service;

import java.util.Collections;

@Service
public class UserDetailsServiceImpl implements UserDetailsService {

    private final CustomerRepository customerRepository;
    private final EmployeeRepository employeeRepository;

    @Autowired
    public UserDetailsServiceImpl(CustomerRepository customerRepository, EmployeeRepository employeeRepository) {
        this.customerRepository = customerRepository;
        this.employeeRepository = employeeRepository;
    }

    @Override
    public UserDetails loadUserByUsername(String email) throws UsernameNotFoundException {
        // Сначала проверяем в таблице сотрудников
        Employee employee = employeeRepository.findByEmail(email).orElse(null);
        if (employee != null) {
            String role = (employee.getRole() != null) ? employee.getRole().toUpperCase() : "EMPLOYEE";
            return User.builder()
                .username(employee.getEmail())
                .password(employee.getPassword())
                .authorities(Collections.singletonList(new SimpleGrantedAuthority("ROLE_" + role)))
                .build();
        }

        // Затем проверяем в таблице покупателей
        Customer customer = customerRepository.findByEmail(email).orElse(null);
        if (customer != null) {
            String role = (customer.getRole() != null) ? customer.getRole().toUpperCase() : "CUSTOMER";
            return User.builder()
                .username(customer.getEmail())
                .password(customer.getPassword())
                .authorities(Collections.singletonList(new SimpleGrantedAuthority("ROLE_" + role)))
                .build();
        }

        throw new UsernameNotFoundException("Пользователь с email " + email + " не найден");
    }
}

