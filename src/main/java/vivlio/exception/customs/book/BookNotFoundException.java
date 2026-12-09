package vivlio.exception.customs.book;

import org.springframework.http.HttpStatus;
import vivlio.exception.customs.ApiException;

public class BookNotFoundException extends ApiException {
    public BookNotFoundException(Long id) {
        super(HttpStatus.NOT_FOUND, "error.book.not-found", String.valueOf(id));
    }
}
