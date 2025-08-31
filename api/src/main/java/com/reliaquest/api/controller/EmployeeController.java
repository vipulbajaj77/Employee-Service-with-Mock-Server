package com.reliaquest.api.controller;

import com.reliaquest.api.model.CreateEmployeeInput;
import com.reliaquest.api.model.Employee;
import com.reliaquest.api.service.EmployeeService;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;

import java.util.List;

@RestController
@RequestMapping("/api/v1/employee")
public class EmployeeController implements IEmployeeController<Employee, CreateEmployeeInput>{


    private static final Logger logger = LoggerFactory.getLogger(EmployeeController.class);

    @Autowired
    private EmployeeService employeeService;
    @Override
    public ResponseEntity<List<Employee>> getAllEmployees(){
        logger.info("Request to get all Employees");
        List<Employee> employees = employeeService.getAllEmployees();
        return new ResponseEntity<>(employees, HttpStatus.OK);
    }

    @Override
    @GetMapping("/search/{searchString}")
    public ResponseEntity<List<Employee>> getEmployeesByNameSearch(@PathVariable  String searchString) {
        logger.info("Request to get all Employees by Name: '{}'", searchString);
        List<Employee> employees = employeeService.getEmployeesByNameSearch(searchString);
        return new ResponseEntity<>(employees,HttpStatus.OK);
    }

    @Override
    @GetMapping("/{id}")
    public ResponseEntity<Employee> getEmployeeById(String id) {
        logger.info("Request to get Employee by id: '{}'",id);
        Employee employee = employeeService.getEmployeeById(id);
        return new ResponseEntity<>(employee,HttpStatus.OK);
    }

    @Override
    @GetMapping("/highestSalary")
    public ResponseEntity<Integer> getHighestSalaryOfEmployees() {
        logger.info("Request to get highest salary of Employees");
        Integer highestSalary = employeeService.getHighestSalaryOfEmployees();
        return new ResponseEntity<>(highestSalary, HttpStatus.OK);
    }

    @Override
    @GetMapping("/topTenHighestEarningEmployeeNames")
    public ResponseEntity<List<String>> getTopTenHighestEarningEmployeeNames() {
        logger.info("Request to get top 10 Employees");
        List<String> employeeNames = employeeService.getTopTenHighestEarningEmployeeNames();
        return new ResponseEntity<List<String>>(employeeNames, HttpStatus.OK);
    }

    @Override
    @PostMapping
    public ResponseEntity<Employee> createEmployee(@RequestBody CreateEmployeeInput employeeInput) {
        logger.info("Request to create Employee with payload: '{}'",employeeInput);
        Employee employeee = employeeService.createEmployee(employeeInput);
        return new ResponseEntity<>(employeee,HttpStatus.OK);
    }

    @Override
    public ResponseEntity<String> deleteEmployeeById(String id) {
        logger.info("Request to delete Employee by id: '{}'", id);
        String deletedEmployeeName = employeeService.deleteEmployeeById(id);
        logger.info("Successfully deleted employee with name: '{}' (ID: '{}')", deletedEmployeeName, id);
        return ResponseEntity.ok(deletedEmployeeName);
    }
}