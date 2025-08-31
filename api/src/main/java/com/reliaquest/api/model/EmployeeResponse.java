package com.reliaquest.api.model;

import lombok.*;

import java.util.List;

@Data
@NoArgsConstructor
@AllArgsConstructor
public class EmployeeResponse <T>{

    private T data;
    private String status;
}
