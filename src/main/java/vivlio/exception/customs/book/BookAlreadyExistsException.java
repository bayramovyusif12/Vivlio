package vivlio.exception.customs.book;

import org.springframework.http.HttpStatus;
import vivlio.exception.customs.ApiException;

public class BookAlreadyExistsException extends ApiException {
    public BookAlreadyExistsException() {
        super(HttpStatus.CONFLICT, "error.book.already-exists");
    }
}
