package vivlio.service;

import lombok.RequiredArgsConstructor;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;
import vivlio.exception.customs.book.BookAlreadyExistsException;
import vivlio.exception.customs.book.BookHasLoanHistoryException;
import vivlio.exception.customs.book.BookNotFoundException;
import vivlio.exception.customs.book.SearchCriteriaRequiredException;
import vivlio.model.entities.BooksEntity;
import vivlio.model.requests.BookPatchRequest;
import vivlio.model.requests.BookPostRequest;
import vivlio.model.responses.BookResponse;
import vivlio.repository.BooksRepository;
import vivlio.repository.LoansRepository;

import java.util.Optional;

@Service
@RequiredArgsConstructor
public class BooksService {

    private final BooksRepository booksRepository;
    private final LoansRepository loansRepository;

    @Transactional(readOnly = true)
    public BookResponse getBookById(Long id) {
        BooksEntity book = findBookOrThrow(id);
        return toResponse(book);
    }

    @Transactional(readOnly = true)
    public Page<BookResponse> getBookByTitleOrAuthor(String title, String author, Pageable pageable) {
        String titlePart = title == null ? "" : title.trim().toUpperCase();
        String authorPart = author == null ? "" : author.trim().toUpperCase();

        if (titlePart.isEmpty() && authorPart.isEmpty()) {
            throw new SearchCriteriaRequiredException();
        }

        return booksRepository.findByTitleContainingIgnoreCaseAndAuthorContainingIgnoreCase(titlePart, authorPart, pageable)
                .map(this::toResponse);
    }

    @Transactional
    public BookResponse postBook(BookPostRequest request) {
        checkBookIsUnique(request.getTitle(), request.getAuthor(), request.getEdition());

        BooksEntity book = new BooksEntity();
        book.setTitle(request.getTitle().trim().toUpperCase());
        book.setAuthor(request.getAuthor().trim().toUpperCase());
        book.setEdition(request.getEdition());
        book.setLanguage(request.getLanguage().toLowerCase());
        book.setAvailableCopies(request.getAvailableCopies());

        return toResponse(booksRepository.save(book));
    }

    @Transactional
    public BookResponse patchBook(Long id, BookPatchRequest request) {
        BooksEntity book = findBookOrThrowForUpdate(id);

        String newTitle = request.getTitle() != null ? request.getTitle().toUpperCase() : book.getTitle();
        String newAuthor = request.getAuthor() != null ? request.getAuthor().toUpperCase() : book.getAuthor();
        Integer newEdition = request.getEdition() != null ? request.getEdition() : book.getEdition();

        if (request.getTitle() != null || request.getAuthor() != null || request.getEdition() != null) {
            checkBookIsUniqueWithId(newTitle, newAuthor, newEdition, id);
        }

        book.setTitle(newTitle);
        book.setAuthor(newAuthor);
        book.setEdition(newEdition);

        if (request.getLanguage() != null) {
            book.setLanguage(request.getLanguage().toLowerCase());
        }

        return toResponse(book);
    }

    @Transactional
    public void deleteBook(Long id) {
        BooksEntity book = findBookOrThrowForUpdate(id);
        if (loansRepository.existsByBook_BookId(id)) {
            throw new BookHasLoanHistoryException();
        }
        booksRepository.delete(book);
    }

    public BooksEntity findBookOrThrow(Long id) {
        Optional<BooksEntity> optionalBook = booksRepository.findById(id);

        if (optionalBook.isEmpty()) {
            throw new BookNotFoundException(id);
        }
        return optionalBook.get();
    }

    public BooksEntity findBookOrThrowForUpdate(Long id) {
        Optional<BooksEntity> optionalBook = booksRepository.findByIdForUpdate(id);

        if (optionalBook.isEmpty()) {
            throw new BookNotFoundException(id);
        }
        return optionalBook.get();
    }

    private void checkBookIsUnique(String title, String author, Integer edition) {
        if (booksRepository.existsByTitleIgnoreCaseAndAuthorIgnoreCaseAndEdition(title, author, edition)) {
            throw new BookAlreadyExistsException();
        }
    }

    private void checkBookIsUniqueWithId(String title, String author, Integer edition, Long bookId) {
        if (booksRepository.existsByTitleIgnoreCaseAndAuthorIgnoreCaseAndEditionAndBookIdNot(title, author, edition, bookId)) {
            throw new BookAlreadyExistsException();
        }
    }

    private BookResponse toResponse(BooksEntity book) {
        return new BookResponse(book.getBookId(), book.getTitle(), book.getAuthor(), book.getEdition(), book.getLanguage(), book.getAvailableCopies());
    }
}