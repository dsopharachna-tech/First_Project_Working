package com.company.leavetracker.exception;

// we import java.util.List to use the List interface for holding multiple error messages in the ErrorResponse class.
import java.util.Map;

public record ErrorResponse(String message, Map<String, String> errors) {

}