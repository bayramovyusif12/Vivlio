package vivlio.controller;

import jakarta.validation.constraints.Positive;
import lombok.RequiredArgsConstructor;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;
import org.springframework.data.web.PageableDefault;
import org.springframework.http.ResponseEntity;
import org.springframework.validation.annotation.Validated;
import org.springframework.web.bind.annotation.*;
import vivlio.model.responses.LoanResponse;
import vivlio.service.LoansService;

import java.util.List;

@RestController
@RequestMapping("api/loans")
@RequiredArgsConstructor
@Validated
public class LoansController {

    private final LoansService loansService;

    @PostMapping("/member/{memberId}/book/{bookId}")
    public LoanResponse checkOut(@PathVariable @Positive(message = "{validation.id.positive}") Long memberId,
                                @PathVariable @Positive(message = "{validation.id.positive}") Long bookId) {
        return loansService.checkOut(memberId, bookId);
    }

    @PatchMapping("/member/{memberId}/book/{bookId}")
    public LoanResponse checkIn(@PathVariable @Positive(message = "{validation.id.positive}") Long memberId,
                                @PathVariable @Positive(message = "{validation.id.positive}") Long bookId) {
        return loansService.checkIn(memberId, bookId);
    }

    @GetMapping("/member/{id}")
    public List<LoanResponse> getActiveMemberLoans(@PathVariable @Positive(message = "{validation.id.positive}") Long id) {
        return loansService.getOpenMemberLoans(id);
    }

    @GetMapping("/book/{id}")
    public ResponseEntity<Page<LoanResponse>> getActiveBookLoans(@PathVariable @Positive(message = "{validation.id.positive}") Long id,
                                                                 @PageableDefault(size = 20) Pageable pageable) {
        Page<LoanResponse> loanResponses = loansService.getOpenBookLoans(id, pageable);
        return ResponseEntity.ok(loanResponses);
    }
}