package vivlio.model.requests;

import jakarta.validation.constraints.DecimalMin;
import jakarta.validation.constraints.Min;
import lombok.AllArgsConstructor;
import lombok.Getter;
import lombok.NoArgsConstructor;
import lombok.Setter;

import java.math.BigDecimal;

@Getter
@Setter
@AllArgsConstructor
@NoArgsConstructor
public class MembershipPatchRequest {

    @Min(value = 1, message = "{validation.membership.loan-limit.size}")
    private Integer loanLimit;

    @Min(value = 1, message = "{validation.membership.loan-period.size}")
    private Integer loanPeriodDays;

    @DecimalMin(value = "0.00", message = "{validation.membership.daily-fine.size}")
    private BigDecimal dailyFine;

    @DecimalMin(value = "0.00", message = "{validation.membership.yearly-fee.size}")
    private BigDecimal yearlyFee;
}