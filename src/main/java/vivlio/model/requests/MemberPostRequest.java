package vivlio.model.requests;

import jakarta.validation.constraints.*;
import lombok.AllArgsConstructor;
import lombok.Getter;
import lombok.NoArgsConstructor;
import lombok.Setter;
import vivlio.model.enums.MembershipTypes;

@Getter
@Setter
@AllArgsConstructor
@NoArgsConstructor
public class MemberPostRequest {

    @NotBlank(message = "{validation.member.name.not-blank}")
    @Pattern(regexp = "^\\p{L}+$", message = "{validation.member.name.invalid}")
    @Size(max = 50, message = "{validation.member.name.size}")
    private String name;

    @NotBlank(message = "{validation.member.surname.not-blank}")
    @Pattern(regexp = "^\\p{L}+$", message = "{validation.member.surname.invalid}")
    @Size(max = 50, message = "{validation.member.surname.size}")
    private String surname;

    @NotBlank(message = "{validation.member.phone.not-blank}")
    @Pattern(regexp = "^\\+[1-9][0-9]{8,15}$", message = "{validation.member.phone.invalid}")
    @Size(min = 8, max = 15, message = "{validation.member.phone.size}")
    private String phoneNumber;

    @Pattern(regexp = "^[a-z0-9]+@[a-z]+\\.[a-z]+$", message = "{validation.member.email.invalid}")
    @Size(max = 65, message = "{validation.member.email.size}")
    private String emailAddress;

    @NotNull(message = "{validation.membership.type.not-null}")
    private MembershipTypes membershipType;
}