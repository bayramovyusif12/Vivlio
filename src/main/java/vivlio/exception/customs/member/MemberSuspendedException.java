package vivlio.exception.customs.member;

import org.springframework.http.HttpStatus;
import vivlio.exception.customs.ApiException;

public class MemberSuspendedException extends ApiException {
    public MemberSuspendedException(Long id) {
        super(HttpStatus.CONFLICT, "error.member.suspended", String.valueOf(id));
    }
}