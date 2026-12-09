package vivlio.model.requests;

import jakarta.validation.constraints.Min;
import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.NotNull;
import jakarta.validation.constraints.Size;
import lombok.*;

@Getter
@Setter
@AllArgsConstructor
@NoArgsConstructor
public class BookPostRequest {

    @NotBlank(message = "{validation.book.title.not-blank}")
    @Size(min = 1, max = 100, message = "{validation.book.title.size}")
    private String title;

    @NotBlank(message = "{validation.book.author.not-blank}")
    @Size(min = 2, max = 100, message = "{validation.book.author.size}")
    private String author;

    @NotNull(message = "{validation.book.edition.not-null}")
    @Min(value = 1, message = "{validation.book.edition.min}")
    private Integer edition;

    @NotBlank(message = "{validation.book.lang.not-blank}")
    @Size(min = 2, max = 50, message = "{validation.book.lang.size}")
    private String language;

    @NotNull(message = "{validation.book.available-copies.not-null}")
    @Min(value = 0, message = "{validation.book.available-copies.min}")
    private Integer availableCopies;
}