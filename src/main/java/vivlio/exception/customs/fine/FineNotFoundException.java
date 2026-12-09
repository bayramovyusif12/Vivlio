package vivlio.exception.customs.fine;

import org.springframework.http.HttpStatus;
import vivlio.exception.customs.ApiException;

public class FineNotFoundException extends ApiException {
    public FineNotFoundException(Long fineId) {
        super(HttpStatus.NOT_FOUND, "error.fine.not-found", String.valueOf(fineId));
    }
}
