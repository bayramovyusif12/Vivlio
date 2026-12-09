package vivlio.exception.customs.loan;

import org.springframework.http.HttpStatus;
import vivlio.exception.customs.ApiException;

public class MemberHasDelayedLoansException extends ApiException {
    public MemberHasDelayedLoansException() {
        super(HttpStatus.CONFLICT, "error.member.has-delayed-loans");
    }
}

