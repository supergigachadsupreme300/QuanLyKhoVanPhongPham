package com.quanlykhov.dao;

import com.quanlykhov.model.Employee;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.stereotype.Repository;
import java.util.List;

@Repository
public interface EmployeeRepository extends JpaRepository<Employee, String> {
    List<Employee> findByHoTenContainingIgnoreCase(String keyword);
    Employee findBySdt(String sdt);
}