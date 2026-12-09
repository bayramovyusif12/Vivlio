package vivlio.controller;

import jakarta.validation.Valid;
import jakarta.validation.constraints.Positive;
import jakarta.validation.constraints.Size;
import lombok.RequiredArgsConstructor;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;
import org.springframework.data.web.PageableDefault;
import org.springframework.validation.annotation.Validated;
import org.springframework.web.bind.annotation.*;
import vivlio.model.requests.BookPatchRequest;
import vivlio.model.requests.BookPostRequest;
import vivlio.model.responses.BookResponse;
import vivlio.service.BooksService;

@RestController
@RequestMapping("api/books")
@RequiredArgsConstructor
@Validated
public class BooksController {

    private final BooksService booksService;

    @GetMapping("/{id}")
    public BookResponse getBookById(@PathVariable @Positive(message = "{validation.id.positive}") Long id) {
        return booksService.getBookById(id);
    }

    @GetMapping
    public Page<BookResponse> getBookByTitleOrAuthor(
            @RequestParam(required = false) @Size(max = 100, message = "{validation.book.title.size}") String title,
            @RequestParam(required = false) @Size(max = 100, message = "{validation.book.author.size}") String author,
            @PageableDefault(size = 20) Pageable pageable) {
        return booksService.getBookByTitleOrAuthor(title, author, pageable);
    }

    @PostMapping()
    public BookResponse postBook(@Valid @RequestBody BookPostRequest request) {
        return booksService.postBook(request);
    }

    @PatchMapping("/{id}")
    public BookResponse patchBook(@PathVariable @Positive(message = "{validation.id.positive}") Long id, @Valid @RequestBody BookPatchRequest request) {
        return booksService.patchBook(id, request);
    }

    @DeleteMapping("/{id}")
    public void deleteBook(@PathVariable @Positive(message = "{validation.id.positive}") Long id) {
        booksService.deleteBook(id);
    }
}