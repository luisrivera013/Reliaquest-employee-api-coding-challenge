
package com.reliaquest.api.model;

import lombok.Data;

@Data
public class ResponseWrapper<T> {
    private T data;
    private String status;
}
