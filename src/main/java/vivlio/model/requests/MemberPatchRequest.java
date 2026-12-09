package vivlio.model.requests;

import jakarta.validation.constraints.*;
import lombok.AllArgsConstructor;
import lombok.Getter;
import lombok.NoArgsConstructor;
import lombok.Setter;

@Getter
@Setter
@AllArgsConstructor
@NoArgsConstructor
public class MemberPatchRequest {

    @Pattern(regexp = "^\\p{L}+$", message = "{validation.member.name.invalid}")
    @Size(max = 50, message = "{validation.member.name.size}")
    private String name;

    @Pattern(regexp = "^\\p{L}+$", message = "{validation.member.surname.invalid}")
    @Size(max = 50, message = "{validation.member.surname.size}")
    private String surname;

    @Pattern(regexp = "^\\+?[0-9]{7,15}$", message = "{validation.member.phone.invalid}")
    @Size(max = 15, message = "{validation.member.phone.size}")
    private String phoneNumber;

    @Pattern(regexp = "^[a-z0-9]+@[a-z]+\\.[a-z]+$", message = "{validation.member.email.invalid}")
    @Size(max = 65, message = "{validation.member.email.size}")
    private String emailAddress;
}