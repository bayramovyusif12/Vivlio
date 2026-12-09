package vivlio.exception.customs.loan;

import org.springframework.http.HttpStatus;
import vivlio.exception.customs.ApiException;

public class OpenLoanNotFoundException extends ApiException {
    public OpenLoanNotFoundException() {
        super(HttpStatus.NOT_FOUND, "error.loan.not-found-open");
    }
}
