package vivlio.exception.customs.membership;

import org.springframework.http.HttpStatus;
import vivlio.exception.customs.ApiException;

public class MembershipNotActiveException extends ApiException {
    public MembershipNotActiveException() {
        super(HttpStatus.CONFLICT, "error.membership.not-active");
    }
}
