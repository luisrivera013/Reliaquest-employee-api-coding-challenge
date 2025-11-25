package com.reliaquest.api.service;

import com.fasterxml.jackson.core.JsonProcessingException;
import com.fasterxml.jackson.core.type.TypeReference;
import com.fasterxml.jackson.databind.ObjectMapper;
import com.reliaquest.api.exception.EmployeeException;
import com.reliaquest.api.model.CreateEmployeeInput;
import com.reliaquest.api.model.DeleteEmployeeInput;
import com.reliaquest.api.model.Employee;
import com.reliaquest.api.model.ResponseWrapper;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.cache.annotation.Cacheable;
import org.springframework.core.ParameterizedTypeReference;
import org.springframework.http.*;
import org.springframework.stereotype.Service;
import org.springframework.web.client.HttpClientErrorException;
import org.springframework.web.client.RestClientException;
import org.springframework.web.client.RestTemplate;
import java.util.*;
import java.util.stream.Collectors;

@Slf4j
@Service
@RequiredArgsConstructor
public class EmployeeService {

    private final ObjectMapper objectMapper = new ObjectMapper();
    private final RestTemplate restTemplate;

    private String getEmployeeUrl() {
        return "http://localhost:8112/api/v1/employee";
    }

    @Cacheable("employees")
    public List<Employee> getAllEmployees() {
        log.info("Reliaquest Employee API:Fetching all employees");
        try {
            ResponseEntity<ResponseWrapper> response = restTemplate.exchange(
                    getEmployeeUrl(),
                    HttpMethod.GET,
                    null,
                    new ParameterizedTypeReference<>() {});
            return extractEmployeesFromResponse(response);
        } catch (RestClientException e) {
            log.error("Reliaquest Employee API: Error occurred while fetching all employees", e);
            throw new EmployeeException("Reliaquest Employee API: Error fetching all employees");
        }

    }

    @Cacheable(value = "employeeById", key = "#employeeId")
    public Employee getEmployeeById(String employeeId) {
        log.info("Reliaquest Employee API:Fetching employee with id: {}", employeeId);
        try {
            ResponseEntity<ResponseWrapper> response = restTemplate.exchange(
                    getEmployeeUrl() + "/"+employeeId,
                    HttpMethod.GET,
                    null,
                    new ParameterizedTypeReference<>() {}
            );
            return extractEmployeesFromResponse(response)
                    .stream()
                    .findFirst()
                    .orElseThrow(() -> new EmployeeException("Employee not found for id: " + employeeId));
        } catch (HttpClientErrorException.NotFound e) {
            log.error("Reliaquest Employee API: Employee with id {} not found.", employeeId, e);
            throw new EmployeeException("Employee not found for id: " + employeeId);
        } catch (RestClientException e) {
            log.error("Reliaquest Employee API: Error occurred while fetching employee with id: {}", employeeId, e);
            throw new EmployeeException("Reliaquest Employee API: Error fetching employee with id: " + employeeId);
        }

    }

    @Cacheable(value = "employeesByName", key = "#employeeName")
    public List<Employee> getEmployeesByNameSearch(String employeeName) {
        log.info("Reliaquest Employee API: Searching employees with name containing: {}", employeeName);
        try {
            return getAllEmployees().stream()
                    .filter(emp -> emp.getEmployeeName().toLowerCase()
                            .contains(employeeName.toLowerCase()))
                    .collect(Collectors.toList());
        } catch (RestClientException e) {
            log.error("Reliaquest Employee API: Error occurred while searching employees by name: {}", employeeName, e);
            throw new EmployeeException("Reliaquest Employee API: Error searching employees with name: " + employeeName);
        }


    }

    public Employee createEmployee(Employee employeeToBeCreated) {
        log.debug("Attempting to create a new employee: {}", employeeToBeCreated.toString());
        try {

            CreateEmployeeInput payload = new CreateEmployeeInput(employeeToBeCreated);

            if (payload.getName() == null || payload.getTitle() == null || payload.getAge() == null || payload.getSalary() == null) {
                throw new IllegalArgumentException("Reliaquest Employee API: One or more required fields are null (name, title, age, or salary).");
            }

            HttpHeaders headers = new HttpHeaders();
            headers.setContentType(MediaType.APPLICATION_JSON);
            String requestBody = objectMapper.writeValueAsString(payload);
            HttpEntity<String> requestEntity = new HttpEntity<>(requestBody, headers);

            ResponseEntity<ResponseWrapper> response = restTemplate.exchange(
                    getEmployeeUrl(),
                    HttpMethod.POST,
                    requestEntity,
                    new ParameterizedTypeReference<>() {}
            );
            Employee createdEmployee = extractEmployeesFromResponse(response).stream().findFirst().orElse(null);
            log.info("Reliaquest Employee API: Successfully created employee with id: {}, and name: {}",createdEmployee.getId(),
                    createdEmployee.getEmployeeName());
            return createdEmployee;
        } catch (RestClientException e) {
            log.error("Reliaquest Employee API: Error occurred while creating an employee", e);
            throw new EmployeeException("Error occurred while creating the employee");
        } catch (JsonProcessingException e) {
            log.error("Reliaquest Employee API: JSON serialization error for creating employee: {}", e.getMessage(), e);
            throw new EmployeeException("Reliaquest Employee API: Failed to construct request payload for creating employee");
        }

    }

    public String deleteEmployee(String employeeId) {
        log.info("Reliaquest Employee API: Fetching data for employee with id: {}", employeeId);

        String employeeName = Optional.ofNullable(getEmployeeById(employeeId))
                .map(Employee::getEmployeeName)
                .orElseThrow(() -> new EmployeeException("Reliaquest Employee API: Employee does not exist for id: " + employeeId));


        log.info("Reliaquest Employee API: Attempting to delete employee with id: {}, and name: {}", employeeId, employeeName);
        try {

            DeleteEmployeeInput payload = new DeleteEmployeeInput();
            payload.setName(employeeName);

            HttpHeaders headers = new HttpHeaders();
            headers.setContentType(MediaType.APPLICATION_JSON);
            String requestBody = objectMapper.writeValueAsString(payload);
            HttpEntity<String> requestEntity = new HttpEntity<>(requestBody, headers);

            restTemplate.exchange(
                    getEmployeeUrl(),
                    HttpMethod.DELETE,
                    requestEntity,
                    Void.class
            );
            log.info("Reliaquest Employee API: Successfully deleted employee with id: {}, and name: {}", employeeId, employeeName);
            return employeeName;
        } catch (RestClientException e) {
            log.error("Reliaquest Employee API: Error occurred while deleting employee with id: {}", employeeId, e);
            throw new EmployeeException("Reliaquest Employee API: Error deleting employee with id: " + employeeId);
        } catch (JsonProcessingException e) {
            log.error("Reliaquest Employee API: JSON serialization error for deleting employee: {}", e.getMessage(), e);
            throw new EmployeeException("Reliaquest Employee API: Failed to construct request payload for deleting employee");
        }


    }

    @Cacheable(value = "highestSalary")
    public Integer getHighestSalary() {
        try {
            return getAllEmployees().stream()
                    .mapToInt(Employee::getEmployeeSalary)
                    .max()
                    .orElse(0);
        } catch (Exception e) {
            log.error("Reliaquest Employee API: Error occurred while fetching the highest salary of employees", e);
            throw new EmployeeException("Reliaquest Employee API: Failed to fetch the highest salary of employees");
        }

    }

    @Cacheable(value = "top10Highest")
    public List<Employee> getTop10HighestEarningEmployees() {
        try {
            return getAllEmployees().stream()
                    .sorted(Comparator.comparingInt(Employee::getEmployeeSalary).reversed())
                    .limit(10)
                    .collect(Collectors.toList());
        } catch (Exception e) {
            log.error("Reliaquest Employee API: Error occurred while fetching top 10 highest earning employees", e);
            throw new EmployeeException("Reliaquest Employee API: Failed to fetch top 10 highest earning employees");
        }

    }

    private List<Employee> extractEmployeesFromResponse(ResponseEntity<ResponseWrapper> response) {
        if (response.getBody() == null || response.getBody().getData() == null) {
            return Collections.emptyList();
        }

        Object data = response.getBody().getData();
        if (data instanceof List) {
            return objectMapper.convertValue(data, new TypeReference<>() {
            });
        } else if (data instanceof Map) {
            Employee singleEmployee = objectMapper.convertValue(data, Employee.class);
            return Collections.singletonList(singleEmployee);
        } else {
            throw new IllegalArgumentException("Reliaquest Employee API: Unexpected response structure");
        }
    }
}
