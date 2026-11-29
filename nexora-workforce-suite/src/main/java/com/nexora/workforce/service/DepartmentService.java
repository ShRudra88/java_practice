package com.nexora.workforce.service;

import com.nexora.workforce.entity.Department;
import com.nexora.workforce.entity.Employee;
import com.nexora.workforce.exception.DuplicateResourceException;
import com.nexora.workforce.exception.ResourceNotFoundException;
import com.nexora.workforce.repository.DepartmentRepository;
import java.time.LocalDate;
import java.util.List;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

@Service
public class DepartmentService {

    private final DepartmentRepository departmentRepository;
    private final EmployeeService employeeService;

    public DepartmentService(
            DepartmentRepository departmentRepository,
            EmployeeService employeeService) {
        this.departmentRepository = departmentRepository;
        this.employeeService = employeeService;
    }

    @Transactional
    public Department createDepartment(Department department) {
        if (department == null) {
            throw new IllegalArgumentException("Department is required");
        }

        String name = department.getName();
        if (name == null || name.trim().isEmpty()) {
            throw new IllegalArgumentException("Department name is required");
        }

        name = name.trim();
        if (name.length() > 100) {
            throw new IllegalArgumentException(
                    "Department name must be 100 characters or fewer");
        }
        if (departmentRepository.existsByNameIgnoreCase(name)) {
            throw new DuplicateResourceException(
                    "Department already exists: " + name);
        }

        department.setName(name);
        return departmentRepository.save(department);
    }

    public List<Department> getAllDepartments() {
        return departmentRepository.findAll();
    }

    public Department getDepartmentById(Long id) {
        return departmentRepository.findWithEmployeesById(id)
                .orElseThrow(() -> new ResourceNotFoundException(
                        "Department not found: " + id));
    }

    public Employee assignEmployee(Long departmentId, Long employeeId) {
        Department department = departmentRepository.findById(departmentId)
                .orElseThrow(() -> new ResourceNotFoundException(
                        "Department not found: " + departmentId));
        return employeeService.transferEmployeeEntity(
                employeeId, department.getId(), LocalDate.now());
    }
}
