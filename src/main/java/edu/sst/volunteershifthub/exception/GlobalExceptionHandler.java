
package edu.sst.volunteershifthub.exception;

import edu.sst.volunteershifthub.dto.ErrorResponse;

import jakarta.servlet.http.HttpServletRequest;
import jakarta.validation.ConstraintViolation;
import jakarta.validation.ConstraintViolationException;

import java.util.LinkedHashMap;
import java.util.Map;

import org.slf4j.Logger;
import org.slf4j.LoggerFactory;

import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.http.converter.HttpMessageNotReadableException;

import org.springframework.validation.FieldError;
import org.springframework.web.bind.MethodArgumentNotValidException;
import org.springframework.web.method.annotation.MethodArgumentTypeMismatchException;
import org.springframework.web.bind.MissingServletRequestParameterException;
import org.springframework.web.HttpRequestMethodNotSupportedException;
import org.springframework.web.HttpMediaTypeNotSupportedException;

import org.springframework.web.bind.annotation.ExceptionHandler;
import org.springframework.web.bind.annotation.RestControllerAdvice;

@RestControllerAdvice //Handles exceptions across all controllers
public class GlobalExceptionHandler {

    //Logger for recording unexpected server errors
    private static final Logger logger =
            LoggerFactory.getLogger(GlobalExceptionHandler.class);

    //Handle missing organizer profiles (404)
    @ExceptionHandler(OrganizerProfileNotFoundException.class)
    public ResponseEntity<ErrorResponse> handleOrganizerProfileNotFound(
            OrganizerProfileNotFoundException ex,
            HttpServletRequest request) {

        return buildResponse(
                HttpStatus.NOT_FOUND, ex.getMessage(),
                request, Map.of());
    }

    //Handle missing volunteer shifts (404)
    @ExceptionHandler(VolunteerShiftNotFoundException.class)
    public ResponseEntity<ErrorResponse> handleVolunteerShiftNotFound(
            VolunteerShiftNotFoundException ex,
            HttpServletRequest request) {

        return buildResponse(
                HttpStatus.NOT_FOUND, ex.getMessage(),
                request, Map.of());
    }

    //Handle duplicate organizer email (409)
    @ExceptionHandler(DuplicateOrganizerProfileEmailException.class)
    public ResponseEntity<ErrorResponse> handleDuplicateOrganizerProfileEmail(
            DuplicateOrganizerProfileEmailException ex,
            HttpServletRequest request) {

        return buildResponse(
                HttpStatus.CONFLICT, ex.getMessage(),
                request, Map.of());
    }

    //Handle custom invalid requests (400)
    @ExceptionHandler(InvalidRequestException.class)
    public ResponseEntity<ErrorResponse> handleInvalidRequest(
            InvalidRequestException ex,
            HttpServletRequest request) {

        return buildResponse(
                HttpStatus.BAD_REQUEST, ex.getMessage(),
                request, Map.of());
    }

    //Handle DTO validation errors from @Valid
    @ExceptionHandler(MethodArgumentNotValidException.class)
    public ResponseEntity<ErrorResponse> handleBodyValidation(
            MethodArgumentNotValidException ex,
            HttpServletRequest request) {

        Map<String, String> errors = new LinkedHashMap<>();

        for (FieldError error : ex.getBindingResult().getFieldErrors()) {
            errors.put(error.getField(), error.getDefaultMessage());
        }

        // NEW: Include class-level validation errors when present
        ex.getBindingResult().getGlobalErrors().forEach(error ->
                errors.put(error.getObjectName(), error.getDefaultMessage()));

        return buildResponse(
                HttpStatus.BAD_REQUEST,
                "Request validation failed",
                request,
                errors);
    }

    //Handle path-variable and query-parameter validation errors
    @ExceptionHandler(ConstraintViolationException.class)
    public ResponseEntity<ErrorResponse> handleParameterValidation(
            ConstraintViolationException ex,
            HttpServletRequest request) {

        Map<String, String> errors = new LinkedHashMap<>();

        for (ConstraintViolation<?> violation :
                ex.getConstraintViolations()) {

            errors.put(
                    violation.getPropertyPath().toString(),
                    violation.getMessage());
        }

        return buildResponse(
                HttpStatus.BAD_REQUEST,
                "Request parameter validation failed",
                request,
                errors);
    }

    //Handle malformed JSON, incorrect parameter types and missing parameters
    @ExceptionHandler({
            HttpMessageNotReadableException.class,
            MethodArgumentTypeMismatchException.class,
            MissingServletRequestParameterException.class
    })
    public ResponseEntity<ErrorResponse> handleMalformedRequest(
            Exception ex,
            HttpServletRequest request) {

        return buildResponse(
                HttpStatus.BAD_REQUEST,
                "Malformed request or invalid parameter",
                request,
                Map.of());
    }

    //Preserve HTTP 405 for unsupported methods
    @ExceptionHandler(HttpRequestMethodNotSupportedException.class)
    public ResponseEntity<ErrorResponse> handleMethodNotAllowed(
            HttpRequestMethodNotSupportedException ex,
            HttpServletRequest request) {

        return buildResponse(
                HttpStatus.METHOD_NOT_ALLOWED,
                "HTTP method not supported",
                request,
                Map.of());
    }

    //Preserve HTTP 415 for unsupported media types
    @ExceptionHandler(HttpMediaTypeNotSupportedException.class)
    public ResponseEntity<ErrorResponse> handleUnsupportedMediaType(
            HttpMediaTypeNotSupportedException ex,
            HttpServletRequest request) {

        return buildResponse(
                HttpStatus.UNSUPPORTED_MEDIA_TYPE,
                "Unsupported media type",
                request,
                Map.of());
    }

    //Catch unexpected exceptions safely (500)
    @ExceptionHandler(Exception.class)
    public ResponseEntity<ErrorResponse> catchAll(
            Exception ex,
            HttpServletRequest request) {

        //Log the actual exception on the server, not in the API response
        logger.error("Unexpected server error", ex);

        return buildResponse(
                HttpStatus.INTERNAL_SERVER_ERROR,
                "Internal server error",
                request,
                Map.of());
    }

    //Common method to construct ErrorResponse
    private ResponseEntity<ErrorResponse> buildResponse(
            HttpStatus status,
            String message,
            HttpServletRequest request,
            Map<String, String> errors) {

        ErrorResponse response = new ErrorResponse(
                status.value(),
                message,
                request.getRequestURI(),
                errors
        );

        return ResponseEntity.status(status).body(response);
    }
}
