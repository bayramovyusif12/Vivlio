package vivlio.exception.customs.loan;

import org.springframework.http.HttpStatus;
import vivlio.exception.customs.ApiException;

public class DuplicateLoanException extends ApiException {
    public DuplicateLoanException() {
        super(HttpStatus.CONFLICT, "error.loan.duplicate");
    }
}
