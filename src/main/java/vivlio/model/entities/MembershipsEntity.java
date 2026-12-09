package vivlio.model.entities;

import jakarta.persistence.*;
import lombok.AllArgsConstructor;
import lombok.Getter;
import lombok.NoArgsConstructor;
import lombok.Setter;
import vivlio.model.enums.MembershipTypes;

import java.math.BigDecimal;

@Entity
@Table(name = "memberships")
@Getter
@Setter
@NoArgsConstructor
@AllArgsConstructor
public class MembershipsEntity {

    @Id
    @Enumerated(EnumType.STRING)
    private MembershipTypes membershipType;

    private Integer loanLimit;
    private Integer loanPeriodDays;
    private BigDecimal dailyFine;
    private BigDecimal yearlyFee;
}