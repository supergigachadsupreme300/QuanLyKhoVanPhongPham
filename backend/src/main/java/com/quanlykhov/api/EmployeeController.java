package com.quanlykhov.api;

import com.quanlykhov.dao.EmployeeRepository;
import com.quanlykhov.model.Employee;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;

import java.util.List;

@RestController
@RequestMapping("/api/employees")
@CrossOrigin(origins = "*")
public class EmployeeController {

    private final EmployeeRepository employeeRepository;

    public EmployeeController(EmployeeRepository employeeRepository) {
        this.employeeRepository = employeeRepository;
    }

    @GetMapping
    public List<Employee> getAllEmployees() {
        return employeeRepository.findAll();
    }

    @GetMapping("/{id}")
    public ResponseEntity<Employee> getEmployeeById(@PathVariable String id) {
        return employeeRepository.findById(id)
                .map(ResponseEntity::ok)
                .orElse(ResponseEntity.notFound().build());
    }

    @PostMapping
    public ResponseEntity<?> createEmployee(@RequestBody Employee employee) {
        if (employee.getMaNV() == null || employee.getMaNV().isBlank()) {
            return ResponseEntity.badRequest().body("Mã nhân viên không được để trống!");
        }
        if (employeeRepository.existsById(employee.getMaNV())) {
            return ResponseEntity.badRequest().body("Mã nhân viên đã tồn tại!");
        }
        return ResponseEntity.ok(employeeRepository.save(employee));
    }

    @PutMapping("/{id}")
    public ResponseEntity<Employee> updateEmployee(@PathVariable String id, @RequestBody Employee details) {
        return employeeRepository.findById(id)
                .map(emp -> {
                    emp.setHoTen(details.getHoTen());
                    emp.setSdt(details.getSdt());
                    return ResponseEntity.ok(employeeRepository.save(emp));
                })
                .orElse(ResponseEntity.notFound().build());
    }

    @DeleteMapping("/{id}")
    public ResponseEntity<?> deleteEmployee(@PathVariable String id) {
        if (!employeeRepository.existsById(id)) {
            return ResponseEntity.notFound().build();
        }
        try {
            employeeRepository.deleteById(id);
            return ResponseEntity.noContent().build();
        } catch (Exception e) {
            return ResponseEntity.badRequest()
                    .body("Không thể xoá nhân viên này vì đang có tài khoản hoặc phiếu nhập/xuất liên quan!");
        }
    }

    @GetMapping("/search")
    public List<Employee> searchEmployees(@RequestParam String keyword) {
        return employeeRepository.findByHoTenContainingIgnoreCase(keyword);
    }
}