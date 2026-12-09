package vivlio.exception.customs.closedDays;

import org.springframework.http.HttpStatus;
import vivlio.exception.customs.ApiException;

import java.time.LocalDate;

public class ClosedDayNotFoundException extends ApiException {
    public ClosedDayNotFoundException(LocalDate date) {
        super(HttpStatus.NOT_FOUND, "error.closed-days.not-found", date);
    }
}
