package vivlio.exception.customs.book;

import org.springframework.http.HttpStatus;
import vivlio.exception.customs.ApiException;

public class BookNotAvailableException extends ApiException {
    public BookNotAvailableException() {
        super(HttpStatus.CONFLICT, "error.loan.book-not-available");
    }
}
