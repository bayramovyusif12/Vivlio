package vivlio.service;

import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.InjectMocks;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.PageImpl;
import org.springframework.data.domain.PageRequest;
import org.springframework.data.domain.Pageable;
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

import java.util.List;
import java.util.Optional;

import static org.junit.jupiter.api.Assertions.*;
import static org.mockito.ArgumentMatchers.any;
import static org.mockito.Mockito.*;

@ExtendWith(MockitoExtension.class)
class BooksServiceTest {

    @Mock
    private BooksRepository booksRepository;
    @Mock
    private LoansRepository loansRepository;

    @InjectMocks
    private BooksService booksService;

    private BooksEntity existingBook;
    private BookPostRequest bookPostRequest;
    private BookPatchRequest bookPatchRequest;

    @BeforeEach
    void setUp() {
        existingBook = new BooksEntity();
        existingBook.setBookId(1L);
        existingBook.setTitle("TITLE");
        existingBook.setAuthor("AUTHOR");
        existingBook.setEdition(1);
        existingBook.setLanguage("lang");
        existingBook.setAvailableCopies(5);

        bookPostRequest = new BookPostRequest("TITLE", "AUTHOR", 1, "lang", 5);
        bookPatchRequest = new BookPatchRequest("TITLE", "AUTHOR", 1, "lang");
    }

    @Test
    void getBookById() {
        when(booksRepository.findById(1L)).thenReturn(Optional.of(existingBook));
        BookResponse response = booksService.getBookById(1L);
        assertEquals(1L, response.getBookId());
    }

    @Test
    void getBookByTitleOrAuthor() {
        Pageable pageable = PageRequest.of(0, 10);

        Page<BooksEntity> bookPage = new PageImpl<>(List.of(existingBook));

        when(booksRepository.findByTitleContainingIgnoreCaseAndAuthorContainingIgnoreCase("TITLE", "AUTHOR", pageable))
                .thenReturn(bookPage);

        Page<BookResponse> result = booksService.getBookByTitleOrAuthor("TITLE", "AUTHOR", pageable);

        assertEquals(1, result.getTotalElements());
        assertEquals("TITLE", result.getContent().getFirst().getTitle());
        assertEquals("AUTHOR", result.getContent().getFirst().getAuthor());
        verify(booksRepository).findByTitleContainingIgnoreCaseAndAuthorContainingIgnoreCase("TITLE", "AUTHOR", pageable);
    }

    @Test
    void getBookByTitleOnly() {
        Pageable pageable = PageRequest.of(0, 10);

        when(booksRepository.findByTitleContainingIgnoreCaseAndAuthorContainingIgnoreCase("TITLE", "", pageable))
                .thenReturn(Page.empty());

        Page<BookResponse> result = booksService.getBookByTitleOrAuthor("TITLE", null, pageable);

        assertTrue(result.isEmpty());
        verify(booksRepository).findByTitleContainingIgnoreCaseAndAuthorContainingIgnoreCase("TITLE", "", pageable);
    }

    @Test
    void getBookByAuthorOnly() {
        Pageable pageable = PageRequest.of(0, 10);

        when(booksRepository.findByTitleContainingIgnoreCaseAndAuthorContainingIgnoreCase("", "AUTHOR", pageable))
                .thenReturn(Page.empty());

        Page<BookResponse> result = booksService.getBookByTitleOrAuthor(null, "AUTHOR", pageable);

        assertTrue(result.isEmpty());
        verify(booksRepository).findByTitleContainingIgnoreCaseAndAuthorContainingIgnoreCase("", "AUTHOR", pageable);
    }

    @Test
    void getBookByTitleOrAuthorBothNull() {
        Pageable pageable = PageRequest.of(0, 10);
        assertThrows(SearchCriteriaRequiredException.class, () -> booksService.getBookByTitleOrAuthor(null, null, pageable));
        verifyNoInteractions(booksRepository);
    }

    @Test
    void postBook() {
        when(booksRepository.existsByTitleIgnoreCaseAndAuthorIgnoreCaseAndEdition("TITLE", "AUTHOR", 1)).thenReturn(false);
        when(booksRepository.save(any(BooksEntity.class))).thenReturn(existingBook);

        BookResponse response = booksService.postBook(bookPostRequest);

        assertEquals("TITLE", response.getTitle());
        assertEquals("AUTHOR", response.getAuthor());
        assertEquals(1, response.getEdition());
        assertEquals("lang", response.getLanguage());
        assertEquals(5, response.getAvailableCopies());
    }

    @Test
    void postBookWhenBookExists() {
        when(booksRepository.existsByTitleIgnoreCaseAndAuthorIgnoreCaseAndEdition("TITLE", "AUTHOR", 1)).thenReturn(true);
        assertThrows(BookAlreadyExistsException.class, () -> booksService.postBook(bookPostRequest));
        verify(booksRepository, never()).save(any());
    }

    @Test
    void patchBook() {
        bookPatchRequest.setEdition(2);

        when(booksRepository.findByIdForUpdate(1L)).thenReturn(Optional.of(existingBook));
        when(booksRepository.existsByTitleIgnoreCaseAndAuthorIgnoreCaseAndEditionAndBookIdNot(
                "TITLE", "AUTHOR", 2, 1L)).thenReturn(false);

        BookResponse response = booksService.patchBook(1L, bookPatchRequest);

        assertEquals("TITLE", response.getTitle());
        assertEquals("AUTHOR", response.getAuthor());
        assertEquals(2, response.getEdition());
        assertEquals(5, response.getAvailableCopies());
    }

    @Test
    void patchBookWhenConflict() {
        bookPatchRequest.setEdition(2);

        when(booksRepository.findByIdForUpdate(1L)).thenReturn(Optional.of(existingBook));
        when(booksRepository.existsByTitleIgnoreCaseAndAuthorIgnoreCaseAndEditionAndBookIdNot(
                "TITLE", "AUTHOR", 2, 1L)).thenReturn(true);

        assertThrows(BookAlreadyExistsException.class, () -> booksService.patchBook(1L, bookPatchRequest));
    }

    @Test
    void deleteBook() {
        when(booksRepository.findByIdForUpdate(1L)).thenReturn(Optional.of(existingBook));
        when(loansRepository.existsByBook_BookId(1L)).thenReturn(false);
        booksService.deleteBook(1L);
        verify(booksRepository).delete(existingBook);
    }

    @Test
    void deleteBookWhenActiveLoansExist() {
        when(booksRepository.findByIdForUpdate(1L)).thenReturn(Optional.of(existingBook));
        when(loansRepository.existsByBook_BookId(1L)).thenReturn(true);
        assertThrows(BookHasLoanHistoryException.class, () -> booksService.deleteBook(1L));
        verify(booksRepository, never()).delete(any());
    }

    @Test
    void findBookOrThrowWhenFound() {
        when(booksRepository.findById(1L)).thenReturn(Optional.of(existingBook));
        assertSame(existingBook, booksService.findBookOrThrow(1L));
    }

    @Test
    void findBookOrThrowWhenNotFound() {
        when(booksRepository.findById(1L)).thenReturn(Optional.empty());
        assertThrows(BookNotFoundException.class, () -> booksService.findBookOrThrow(1L));
    }

    @Test
    void findBookOrThrowForUpdateWhenFound() {
        when(booksRepository.findByIdForUpdate(1L)).thenReturn(Optional.of(existingBook));
        assertSame(existingBook, booksService.findBookOrThrowForUpdate(1L));
    }

    @Test
    void findBookOrThrowForUpdateWhenNotFound() {
        when(booksRepository.findByIdForUpdate(1L)).thenReturn(Optional.empty());
        assertThrows(BookNotFoundException.class, () -> booksService.findBookOrThrowForUpdate(1L));
    }
}