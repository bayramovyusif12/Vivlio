package vivlio.exception.customs.membership;

import org.springframework.http.HttpStatus;
import vivlio.exception.customs.ApiException;
import vivlio.model.enums.MembershipTypes;

public class MembershipNotFoundException extends ApiException {
    public MembershipNotFoundException(MembershipTypes membershipType) {
        super(HttpStatus.NOT_FOUND, "error.membership.not-found", membershipType);
    }
}
