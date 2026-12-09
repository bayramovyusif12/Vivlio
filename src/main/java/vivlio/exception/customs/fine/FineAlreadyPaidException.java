package vivlio.exception.customs.fine;

import org.springframework.http.HttpStatus;
import vivlio.exception.customs.ApiException;

public class FineAlreadyPaidException extends ApiException {
    public FineAlreadyPaidException(Long fineId) {
        super(HttpStatus.CONFLICT, "error.fine.already-paid", String.valueOf(fineId));

    }
}
