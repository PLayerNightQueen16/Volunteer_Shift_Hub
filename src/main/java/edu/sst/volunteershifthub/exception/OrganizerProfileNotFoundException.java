
package edu.sst.volunteershifthub.exception;

//Custom exception for a missing organizer profile.
public class OrganizerProfileNotFoundException extends RuntimeException {

    public OrganizerProfileNotFoundException(String message) {
        super(message);
    }
}
