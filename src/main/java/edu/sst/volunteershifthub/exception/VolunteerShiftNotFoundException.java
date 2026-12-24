
package edu.sst.volunteershifthub.exception;

//Custom exception for missing volunteer shifts
public class VolunteerShiftNotFoundException extends RuntimeException {

    //Constructor accepts the error message
    public VolunteerShiftNotFoundException(String message) {
        super(message);
    }
}
