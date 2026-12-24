package edu.sst.volunteershifthub.exception;

//Custom exception for duplicate organizer email addresses.
public class DuplicateOrganizerProfileEmailException extends RuntimeException {

    public DuplicateOrganizerProfileEmailException(String message) {
        super(message);
    }
}
