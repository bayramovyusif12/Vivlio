package vivlio.exception.customs.member;

import org.springframework.http.HttpStatus;
import vivlio.exception.customs.ApiException;

public class PhoneNumberAlreadyExistsException extends ApiException {
    public PhoneNumberAlreadyExistsException() {
        super(HttpStatus.CONFLICT, "error.member.phone-exists");
    }
}
