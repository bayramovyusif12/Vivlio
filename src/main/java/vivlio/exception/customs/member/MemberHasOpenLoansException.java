package vivlio.exception.customs.member;

import org.springframework.http.HttpStatus;
import vivlio.exception.customs.ApiException;

public class MemberHasOpenLoansException extends ApiException {
    public MemberHasOpenLoansException() {
        super(HttpStatus.CONFLICT, "error.member.has-open-loans");
    }
}
