package vivlio.exception.customs.book;

import org.springframework.http.HttpStatus;
import vivlio.exception.customs.ApiException;

public class SearchCriteriaRequiredException extends ApiException {
    public SearchCriteriaRequiredException() {
        super(HttpStatus.BAD_REQUEST, "error.book.search-criteria");
    }
}