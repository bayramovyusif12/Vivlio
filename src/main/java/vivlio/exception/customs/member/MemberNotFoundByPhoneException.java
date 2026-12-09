package vivlio.exception.customs.member;

import org.springframework.http.HttpStatus;
import vivlio.exception.customs.ApiException;

public class MemberNotFoundByPhoneException extends ApiException {
    public MemberNotFoundByPhoneException(String phoneNumber) {
        super(HttpStatus.NOT_FOUND, "error.member.not-found-phone", phoneNumber);
    }
}