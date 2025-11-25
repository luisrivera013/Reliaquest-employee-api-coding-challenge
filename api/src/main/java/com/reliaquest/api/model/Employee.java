package com.reliaquest.api.model;

import com.fasterxml.jackson.annotation.JsonProperty;
import jakarta.validation.constraints.*;
import lombok.*;
import lombok.extern.jackson.Jacksonized;

import java.util.UUID;

@Data
@Builder
@Jacksonized
public class Employee {

    @JsonProperty("id")
    private UUID id;

    @NotBlank
    @NotNull
    @JsonProperty("employee_name")
    private String employeeName;

    @Positive
    @NotNull
    @JsonProperty("employee_salary")
    private Integer employeeSalary;

    @NotNull
    @Min(16)
    @Max(75)
    @JsonProperty("employee_age")
    private Integer employeeAge;

    @NotBlank
    @NotNull
    @JsonProperty("employee_title")
    private String employeeTitle;

    @JsonProperty("employee_email")
    private String employeeEmail;

}