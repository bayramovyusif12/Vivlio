package vivlio.model.responses;

import lombok.AllArgsConstructor;
import lombok.Getter;
import lombok.NoArgsConstructor;
import lombok.Setter;
import vivlio.model.enums.MembershipTypes;
import vivlio.model.enums.MembershipStatus;

import java.time.LocalDate;

@Getter
@Setter
@AllArgsConstructor
@NoArgsConstructor
public class MemberResponse {

    private Long memberId;
    private String name;
    private String surname;
    private String phoneNumber;
    private String emailAddress;
    private MembershipTypes membershipType;
    private MembershipStatus membershipStatus;
    private LocalDate subscriptionDate;
    private Integer lateReturns;
    private Integer openLoans;
}