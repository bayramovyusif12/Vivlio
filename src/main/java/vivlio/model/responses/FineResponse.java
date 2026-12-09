package vivlio.model.responses;

import lombok.AllArgsConstructor;
import lombok.Getter;
import lombok.NoArgsConstructor;
import lombok.Setter;
import vivlio.model.enums.FineStatus;

import java.math.BigDecimal;
import java.time.Instant;

@Getter
@Setter
@NoArgsConstructor
@AllArgsConstructor
public class FineResponse {

    private Long fineId;
    private Long loanId;
    private Long memberId;
    private Integer lateDays;
    private BigDecimal amount;
    private FineStatus fineStatus;
    private BigDecimal dailyFine;
    private Instant createdAt;
    private Instant paidAt;
}