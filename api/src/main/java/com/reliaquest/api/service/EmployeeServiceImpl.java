package com.reliaquest.api.service;

import com.reliaquest.api.model.CreateEmployeeInput;
import com.reliaquest.api.model.Employee;
import com.reliaquest.api.model.EmployeeResponse;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.core.ParameterizedTypeReference;
import org.springframework.http.*;
import org.springframework.stereotype.Service;
import org.springframework.web.client.HttpClientErrorException;
import org.springframework.web.client.RestTemplate;

import java.util.*;

@Service
public class EmployeeServiceImpl implements EmployeeService{


    private static final Logger logger = LoggerFactory.getLogger(EmployeeServiceImpl.class);


    @Autowired
    private RestTemplate restTemplate;
    @Override
    public List<Employee> getAllEmployees() {
        //List<MockEmployee> mockEmployees = restTemplate.getForObject("http://localhost:8112/api/v1/employee", List<MockEmployee>.class)
        logger.info("Inside getAllEmployees method");

        try {
            ResponseEntity<EmployeeResponse<List<Employee>>>response = restTemplate.exchange(
                    "http://localhost:8112/api/v1/employee",
                    HttpMethod.GET,
                    null,
                    new ParameterizedTypeReference<EmployeeResponse<List<Employee>>>() {}
            );
            EmployeeResponse<List<Employee>> employees = response.getBody();
            if (employees != null && employees.getData() != null) {
                logger.info("Successfully fetched Employee from Mock Server");
                return employees.getData();
            } else {
                logger.warn("Received Empty Response");
                throw new RuntimeException("Employee List is Empty");
            }
        } catch (Exception e) {
            logger.error("Error fetching Employee", e);
            throw new RuntimeException(e.getMessage());
        }
    }

    @Override
    public List<Employee> getEmployeesByNameSearch(String searchString) {

        try {
            List<Employee> employees = getAllEmployees();
            List<Employee> employeesFilteredByName = employees.stream()
                    .filter(employee -> employee.getName() != null && employee.getName().toLowerCase().contains(searchString.toLowerCase()))
                    .toList();
            logger.info("Filtered Employee List '{}'",employeesFilteredByName);
            logger.info("Found employees with search string '{}'", searchString);
            if(!employeesFilteredByName.isEmpty()){
                return employeesFilteredByName;
            }
            else{
                logger.info("Employee not found with searchString: '{}'", searchString);
                throw new RuntimeException("Employee Not Found");
            }

        }
        catch (Exception e){
            logger.error("Error fetching Employee filtered by name", e);
            throw new RuntimeException(e.getMessage());
        }
    }

    @Override
    public Employee getEmployeeById(String id) {
        logger.info("Fetching Employee by id: '{}'",id);
        UUID employeeId;
        try{
            employeeId=UUID.fromString(id);

            String url = "http://localhost:8112/api/v1/employee/"+employeeId;
            ResponseEntity<EmployeeResponse<Employee>> response = restTemplate.exchange(
                    url,
                    HttpMethod.GET,
                    null,
                    new ParameterizedTypeReference<EmployeeResponse<Employee>>() {}
            );
            EmployeeResponse<Employee> employee =  response.getBody();
            if(employee!=null && employee.getData()!=null){
                logger.info("Successfully fetch data for employee with id: '{}'",id);
                return employee.getData();
            }else{
                logger.warn("Employee not found with ID: '{}'", id);
                throw new RuntimeException("Employee Not Found");
            }
        }catch (HttpClientErrorException.NotFound e) {
            // 404 Not Found — handle specifically
            logger.info("Received 404 from employee service. Possibly employee not found. Response body: {}", e.getResponseBodyAsString());

            // You can also inspect the response body if needed
            String responseBody = e.getResponseBodyAsString();
            logger.info("ResponseBody:"+responseBody);
            if (responseBody != null && responseBody.contains("Successfully processed request")) {
                // Custom response even with 404
                throw new RuntimeException("Employee Not Found");
            }

            // Generic 404
            throw new RuntimeException("Employee Not Found", e);

        }
        catch(IllegalArgumentException e){
            logger.warn("Invalid UUID format provided: '{}'",id);
            throw new IllegalArgumentException("Invalid Employee ID Format");
        }
        catch(Exception e) {
            logger.error("Error fetching employee by ID: '{}'", id, e);
            throw new RuntimeException("Failed to fetch employee by ID", e);
        }
    }

    @Override
    public Integer getHighestSalaryOfEmployees() {
        try {
            ResponseEntity<EmployeeResponse<List<Employee>>> response = restTemplate.exchange(
                    "http://localhost:8112/api/v1/employee",
                    HttpMethod.GET,
                    null,
                    new ParameterizedTypeReference<EmployeeResponse<List<Employee>>>() {}
            );

            List<Employee> employees = response.getBody().getData();
            if(employees.isEmpty()){
                logger.info("Getting Empty list of employees");
                throw new RuntimeException("Employee List is Empty");
            }
            logger.info("Fetching highest salary of employee");
            Integer highestSalary = employees.stream()
                    .map(Employee::getSalary)
                    .max(Integer::compareTo)
                    .orElse(0);

            logger.info("Fetched highest salary of employee '{}'", highestSalary);
            return highestSalary;
        }catch (Exception e){
            logger.error("Error fetching highestSalary", e);
            throw new RuntimeException(e.getMessage());
        }
    }

    @Override
    public List<String> getTopTenHighestEarningEmployeeNames() {
        List<String> employeesTopTen = new ArrayList<String>() ;
        try {
            List<Employee> employees = getAllEmployees();
            if (!employees.isEmpty()) {
                List<Employee> top10Employees = employees.stream()
                        .sorted(Comparator.comparing(Employee::getSalary).reversed()) // sort by salary desc
                        .limit(10)                                                    // take top 10
                        .toList();
                if (!top10Employees.isEmpty()) {
                    employeesTopTen  = top10Employees.stream()
                            .map(Employee::getName)  // extract name
                            .toList();
                }
            } else
                throw new RuntimeException("Employee List is Empty");

        } catch (Exception e) {

            logger.error("Error fetching Employee", e);
            throw new RuntimeException(e.getMessage());

        }
        return employeesTopTen;
    }


    @Override
    public Employee createEmployee(CreateEmployeeInput employeeInput) {

        try{
            String url = "http://localhost:8112/api/v1/employee";
            HttpHeaders headers = new HttpHeaders();
            headers.setContentType(MediaType.APPLICATION_JSON);

            // Wrap input in HttpEntity
            HttpEntity<CreateEmployeeInput> request = new HttpEntity<>(employeeInput, headers);

            ResponseEntity<EmployeeResponse<Employee>> response = restTemplate.exchange(
                    url,
                    HttpMethod.POST,
                    request,
                    new ParameterizedTypeReference<EmployeeResponse<Employee>>() {}
            );
            EmployeeResponse<Employee> employee =  response.getBody();
            if(employee!=null && employee.getData()!=null){
                logger.info("Successfully fetch data for employee");
                return employee.getData();
            }else{
                logger.warn("Employee creation failed");
                throw new RuntimeException("Employee creation failed");
            }
        }catch (Exception e) {
            logger.error("Error fetching Employee", e);
            if(e.getMessage().contains("Validation failed")){
                throw new RuntimeException("Invalid Input Request");
            }
            throw new RuntimeException(e.getMessage());
        }
    }
    @Override
    public String deleteEmployeeById(String id) {
        try {
            Employee emp = getEmployeeById(id);
            String name = emp.getName();
            String url = "http://localhost:8112/api/v1/employee";

            // Create request body
            Map<String, String> requestBody = new HashMap<>();
            requestBody.put("name", name);

            // Wrap request body inside HttpEntity
            HttpEntity<Map<String, String>> requestEntity = new HttpEntity<>(requestBody);

            // Send DELETE request with body
            ResponseEntity<EmployeeResponse<Boolean>> response = restTemplate.exchange(
                    url,
                    HttpMethod.DELETE,
                    requestEntity,
                    new ParameterizedTypeReference<EmployeeResponse<Boolean>>() {});

            if (response.getBody() != null
                    && response.getBody().getData() != null
                    && response.getBody().getData()) {
                logger.info("Successfully deleted employee with name: '{}' (ID: '{}')", name, id);
                return name;
            } else {
                logger.warn("Failed to delete employee with name: '{}' (ID: '{}')", name, id);
                throw new RuntimeException("Failed to delete employee");
            }
        } catch (Exception e) {
            logger.error("Error fetching Employee", e);
            if (e.getMessage().contains("Validation failed")) {
                throw new RuntimeException("Invalid Input Request");
            }
            throw new RuntimeException(e.getMessage());
        }
    }
}
