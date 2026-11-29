package com.nexora.workforce.service;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertThrows;
import static org.mockito.ArgumentMatchers.any;
import static org.mockito.Mockito.never;
import static org.mockito.Mockito.verify;
import static org.mockito.Mockito.when;

import com.nexora.workforce.entity.Department;
import com.nexora.workforce.entity.Employee;
import com.nexora.workforce.exception.DuplicateResourceException;
import com.nexora.workforce.exception.ResourceNotFoundException;
import com.nexora.workforce.repository.DepartmentRepository;
import java.time.LocalDate;
import java.util.Optional;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.InjectMocks;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;

@ExtendWith(MockitoExtension.class)
class DepartmentServiceTest {

    @Mock
    private DepartmentRepository departmentRepository;

    @Mock
    private EmployeeService employeeService;

    @InjectMocks
    private DepartmentService departmentService;

    @Test
    void createsDepartmentWithTrimmedName() {
        Department department = new Department();
        department.setName("  Engineering  ");
        when(departmentRepository.existsByNameIgnoreCase("Engineering"))
                .thenReturn(false);
        when(departmentRepository.save(any(Department.class)))
                .thenAnswer(invocation -> invocation.getArgument(0));

        Department created = departmentService.createDepartment(department);

        assertEquals("Engineering", created.getName());
        verify(departmentRepository).save(department);
    }

    @Test
    void rejectsBlankDepartmentName() {
        Department department = new Department();
        department.setName("   ");

        assertThrows(
                IllegalArgumentException.class,
                () -> departmentService.createDepartment(department));
        verify(departmentRepository, never()).save(any(Department.class));
    }

    @Test
    void rejectsOverlongDepartmentName() {
        Department department = new Department();
        department.setName("A".repeat(101));

        assertThrows(
                IllegalArgumentException.class,
                () -> departmentService.createDepartment(department));
        verify(departmentRepository, never()).save(any(Department.class));
    }

    @Test
    void rejectsDuplicateDepartmentNameIgnoringCase() {
        Department department = new Department();
        department.setName("Engineering");
        when(departmentRepository.existsByNameIgnoreCase("Engineering"))
                .thenReturn(true);

        assertThrows(
                DuplicateResourceException.class,
                () -> departmentService.createDepartment(department));
        verify(departmentRepository, never()).save(any(Department.class));
    }

    @Test
    void rejectsMissingDepartmentWhenGettingById() {
        when(departmentRepository.findWithEmployeesById(404L))
                .thenReturn(Optional.empty());

        assertThrows(
                ResourceNotFoundException.class,
                () -> departmentService.getDepartmentById(404L));
    }

    @Test
    void assignsEmployeeToExistingDepartment() {
        Department department = new Department();
        department.setId(7L);
        department.setName("Engineering");
        Employee employee = new Employee();
        employee.setId(12L);

        when(departmentRepository.findById(7L))
                .thenReturn(Optional.of(department));
        when(employeeService.transferEmployeeEntity(12L, 7L, LocalDate.now()))
                .thenReturn(employee);

        Employee assigned = departmentService.assignEmployee(7L, 12L);

        assertEquals(employee, assigned);
        verify(employeeService).transferEmployeeEntity(
                12L, 7L, LocalDate.now());
    }
}
