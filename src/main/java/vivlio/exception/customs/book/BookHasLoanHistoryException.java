package vivlio.exception.customs.book;

import org.springframework.http.HttpStatus;
import vivlio.exception.customs.ApiException;

public class BookHasLoanHistoryException extends ApiException {
    public BookHasLoanHistoryException() {
        super(HttpStatus.CONFLICT, "error.book.has-loan-history");
    }
}
