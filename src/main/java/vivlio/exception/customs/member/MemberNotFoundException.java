package vivlio.exception.customs.member;

import org.springframework.http.HttpStatus;
import vivlio.exception.customs.ApiException;

public class MemberNotFoundException extends ApiException {
    public MemberNotFoundException(Long id) {
        super(HttpStatus.NOT_FOUND, "error.member.not-found", String.valueOf(id));
    }
}
