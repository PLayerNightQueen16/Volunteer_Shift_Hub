
package edu.sst.volunteershifthub.dto;

import java.util.Map;

public class ErrorResponse {

    //HTTP status code, such as 400, 404, or 500
    private int status;

    //Human-readable error message
    private String message;

    //Request path where the error occurred
    private String path;

    //Field-specific validation errors
    private Map<String, String> errors;

    //Constructor to initialize the error response
    public ErrorResponse(
            int status,
            String message,
            String path,
            Map<String, String> errors) {
        this.status = status;
        this.message = message;
        this.path = path;
        this.errors = errors;
    }

    //Getters for JSON serialization

    public int getStatus() {
        return status;
    }

    public String getMessage() {
        return message;
    }

    public String getPath() {
        return path;
    }

    public Map<String, String> getErrors() {
        return errors;
    }
}
