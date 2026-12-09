package vivlio.model.responses;

import lombok.AllArgsConstructor;
import lombok.Getter;
import lombok.NoArgsConstructor;
import lombok.Setter;
import vivlio.model.enums.MembershipTypes;

import java.math.BigDecimal;

@Getter
@Setter
@AllArgsConstructor
@NoArgsConstructor
public class MembershipResponse {

    private MembershipTypes membershipType;
    private Integer loanLimit;
    private Integer loanPeriodDays;
    private BigDecimal dailyFine;
    private BigDecimal yearlyFee;
}