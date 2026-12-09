package vivlio.exception.customs.loan;

import org.springframework.http.HttpStatus;
import vivlio.exception.customs.ApiException;

public class LoanLimitReachedException extends ApiException {
    public LoanLimitReachedException() {
        super(HttpStatus.CONFLICT, "error.loan.limit-reached");
    }
}
