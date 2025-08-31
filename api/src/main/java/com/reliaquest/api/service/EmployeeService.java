package com.reliaquest.api.service;

import com.reliaquest.api.model.CreateEmployeeInput;
import com.reliaquest.api.model.Employee;

import java.util.List;

public interface EmployeeService {

    List<Employee> getAllEmployees();

    List<Employee> getEmployeesByNameSearch(String searchString);

    Employee getEmployeeById(String id);

    Employee createEmployee(CreateEmployeeInput employeeInput);

    List<String> getTopTenHighestEarningEmployeeNames();

    Integer getHighestSalaryOfEmployees();

    String deleteEmployeeById(String id);
}
