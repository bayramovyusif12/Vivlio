package vivlio.model.requests;

import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.NotNull;
import jakarta.validation.constraints.Size;
import lombok.AllArgsConstructor;
import lombok.Getter;
import lombok.NoArgsConstructor;
import lombok.Setter;

import java.time.LocalDate;

@Getter
@Setter
@NoArgsConstructor
@AllArgsConstructor
public class ClosedDaysPostRequest {

    @NotNull(message = "{validation.closed-days.day.not-null}")
    private LocalDate day;

    @NotBlank(message = "{validation.closed-days.name.not-blank}")
    @Size(max = 50, message = "{validation.closed-days.name.size}")
    private String name;
}