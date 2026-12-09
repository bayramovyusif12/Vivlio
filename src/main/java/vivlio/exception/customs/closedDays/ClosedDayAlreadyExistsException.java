package vivlio.exception.customs.closedDays;

import org.springframework.http.HttpStatus;
import vivlio.exception.customs.ApiException;

import java.time.LocalDate;

public class ClosedDayAlreadyExistsException extends ApiException {
    public ClosedDayAlreadyExistsException(LocalDate date) {
        super(HttpStatus.CONFLICT, "error.closed-days.already-exists", date);
    }
}
