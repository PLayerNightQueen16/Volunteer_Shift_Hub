package edu.sst.volunteershifthub.exception;

//Custom exception for invalid application requests
public class InvalidRequestException extends RuntimeException {

    public InvalidRequestException(String message) {
        super(message);
    }
}
