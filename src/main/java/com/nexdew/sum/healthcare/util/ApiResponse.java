package com.nexdew.sum.healthcare.util;

import com.fasterxml.jackson.annotation.JsonFormat;
import lombok.Data;

import org.springframework.http.HttpStatus;

import java.time.LocalDateTime;

@Data
public class ApiResponse {

    private HttpStatus status;
    @JsonFormat(shape = JsonFormat.Shape.STRING, pattern = "dd-MM-yyyy hh:mm:ss")
    private LocalDateTime timestamp;
    private String message;
    private Object data;

    public ApiResponse() {
        timestamp = LocalDateTime.now();
    }
 
    public ApiResponse(HttpStatus status) {
        this();
        this.status = status;
    }

    public ApiResponse(HttpStatus status, String message) {
    	this();
        this.status = status;
        this.message = message;
    }
    
    public ApiResponse(HttpStatus status, String message, Object data) {
        this();
        this.status = status;
        this.message = message;
        this.data = data;
    }
 


	
}
