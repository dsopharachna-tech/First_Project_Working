package com.company.leavetracker.exception;

// we import java.util.List to use the List interface for holding multiple error messages in the ErrorResponse class.
import java.util.Map;
import java.util.List;
// public class ErrorResponse {
//     private String message;
//     private List<String> details;

//     public ErrorResponse(String message, List<String> details) {
//         this.message = message;
//         this.details = details;
//     }

//     public String getMessage() {
//         return message;
//     }

//     public void setMessage(String message) {
//         this.message = message;
//     }

//     public List<String> getDetails() {
//         return details;
//     }

//     public void setDetails(List<String> details) {
//         this.details = details;
//     }
// }

public record ErrorResponse(String message, Map<String, String> errors) {

}