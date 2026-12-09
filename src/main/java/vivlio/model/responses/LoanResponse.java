package vivlio.model.responses;

import com.fasterxml.jackson.annotation.JsonFormat;
import lombok.AllArgsConstructor;
import lombok.Getter;
import lombok.NoArgsConstructor;
import lombok.Setter;
import vivlio.model.enums.LoanStatus;

import java.math.BigDecimal;
import java.time.Instant;
import java.time.LocalDate;

@Getter
@Setter
@AllArgsConstructor
@NoArgsConstructor
public class LoanResponse {

    private Long loanId;
    private LoanStatus loanStatus;
    private Long memberId;
    private Long bookId;

    @JsonFormat(pattern = "yyyy-MM-dd HH:mm:ss", timezone = "Asia/Baku")
    private Instant checkOutDate;

    @JsonFormat(pattern = "yyyy-MM-dd HH:mm:ss", timezone = "Asia/Baku")
    private Instant checkInDate;

    private LocalDate dueDate;
    private BigDecimal fineAmount;

    public LoanResponse(Long loanId, Long memberId, Long bookId, LoanStatus loanStatus,
                        Instant checkOutDate, Instant checkInDate, LocalDate dueDate) {
        this.loanId = loanId;
        this.memberId = memberId;
        this.bookId = bookId;
        this.loanStatus = loanStatus;
        this.checkOutDate = checkOutDate;
        this.checkInDate = checkInDate;
        this.dueDate = dueDate;
    }
}