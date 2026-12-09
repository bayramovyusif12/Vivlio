package vivlio.model.requests;

import jakarta.validation.constraints.Min;
import jakarta.validation.constraints.Pattern;
import jakarta.validation.constraints.Size;
import lombok.AllArgsConstructor;
import lombok.Getter;
import lombok.NoArgsConstructor;
import lombok.Setter;

@Getter
@Setter
@AllArgsConstructor
@NoArgsConstructor
public class BookPatchRequest {

    @Pattern(regexp = ".*\\S.*", message = "{validation.book.title.not-blank}")
    @Size(min = 1, max = 100, message = "{validation.book.title.size}")
    private String title;

    @Pattern(regexp = ".*\\S.*", message = "{validation.book.author.not-blank}")
    @Size(min = 2, max = 100, message = "{validation.book.author.size}")
    private String author;

    @Min(value = 1, message = "{validation.book.edition.min}")
    private Integer edition;

    @Pattern(regexp = ".*\\S.*", message = "{validation.book.lang.not-blank}")
    @Size(min = 2, max = 50, message = "{validation.book.lang.size}")
    private String language;
}