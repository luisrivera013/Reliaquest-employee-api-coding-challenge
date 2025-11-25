package com.reliaquest.api.model;

import jakarta.validation.constraints.*;
import lombok.Data;

@Data
public class CreateEmployeeInput {

    @NotBlank
    private String name;

    @Positive @NotNull private Integer salary;

    @Min(16)
    @Max(75)
    @NotNull private Integer age;

    @NotBlank
    private String title;

    public CreateEmployeeInput(Employee employee) {
        this.name = employee.getEmployeeName();
        this.salary = employee.getEmployeeSalary();
        this.age = employee.getEmployeeAge();
        this.title = employee.getEmployeeTitle();
    }

}
