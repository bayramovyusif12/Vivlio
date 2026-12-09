package vivlio.exception.customs.member;

import org.springframework.http.HttpStatus;
import vivlio.exception.customs.ApiException;

public class MemberHasLoanHistoryException extends ApiException {
    public MemberHasLoanHistoryException() {
        super(HttpStatus.CONFLICT, "error.member.has-loan-history");
    }
}
