package vivlio.service;

import lombok.RequiredArgsConstructor;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;
import vivlio.exception.customs.book.BookNotAvailableException;
import vivlio.exception.customs.loan.*;
import vivlio.exception.customs.loan.DuplicateLoanException;
import vivlio.exception.customs.loan.LoanLimitReachedException;
import vivlio.exception.customs.loan.MemberHasDelayedLoansException;
import vivlio.exception.customs.loan.OpenLoanNotFoundException;
import vivlio.exception.customs.membership.MembershipNotActiveException;
import vivlio.model.entities.BooksEntity;
import vivlio.model.entities.LoansEntity;
import vivlio.model.entities.MembersEntity;
import vivlio.model.enums.LoanStatus;
import vivlio.model.enums.MembershipStatus;
import vivlio.model.responses.LoanResponse;
import vivlio.repository.ClosedDaysRepository;
import vivlio.repository.LoansRepository;

import java.math.BigDecimal;
import java.time.Clock;
import java.time.Instant;
import java.time.LocalDate;
import java.time.temporal.ChronoUnit;
import java.util.ArrayList;
import java.util.List;

@Service
@RequiredArgsConstructor
public class LoansService {
    private final LoansRepository loansRepository;
    private final ClosedDaysRepository closedDaysRepository;
    private final MembersService membersService;
    private final BooksService booksService;
    private final FinesService finesService;
    private final Clock clock;

    private static final List<LoanStatus> OPEN_STATUSES = List.of(LoanStatus.ACTIVE, LoanStatus.DELAYED);
    private static final Integer MAX_LATE_RETURNS = 3;

    @Transactional
    public LoanResponse checkOut(Long memberId, Long bookId) {
        BooksEntity book = booksService.findBookOrThrowForUpdate(bookId);

        if (book.getAvailableCopies() <= 0) {
            throw new BookNotAvailableException();
        }

        MembersEntity member = membersService.findMemberByIdOrThrowForUpdate(memberId);

        if (member.getMembershipStatus() != MembershipStatus.ACTIVE) {
            throw new MembershipNotActiveException();
        }

        if (loansRepository.existsByMember_MemberIdAndLoanStatus(memberId, LoanStatus.DELAYED)) {
            throw new MemberHasDelayedLoansException();
        }

        Instant now = Instant.now(clock);
        LocalDate today = LocalDate.ofInstant(now, clock.getZone());

        int openLoanCount = loansRepository.countByMember_MemberIdAndLoanStatusIn(memberId, OPEN_STATUSES);

        if (openLoanCount >= member.getMembership().getLoanLimit()) {
            throw new LoanLimitReachedException();
        }

        LoansEntity openLoan = loansRepository.findByMember_MemberIdAndBook_BookIdAndLoanStatusIn(memberId, bookId, OPEN_STATUSES);

        if (openLoan != null) {
            throw new DuplicateLoanException();
        }

        LoansEntity loan = new LoansEntity();
        loan.setMember(member);
        loan.setBook(book);
        loan.setCheckOutDate(now);
        loan.setLoanStatus(LoanStatus.ACTIVE);
        book.setAvailableCopies(book.getAvailableCopies() - 1);
        loan.setDueDate(nextOpenDay(today.plusDays(member.getMembership().getLoanPeriodDays())));

        return toResponse(loansRepository.save(loan));
    }

    @Transactional
    public LoanResponse checkIn(Long memberId, Long bookId) {
        BooksEntity book = booksService.findBookOrThrowForUpdate(bookId);
        MembersEntity member = membersService.findMemberByIdOrThrowForUpdate(memberId);

        LoansEntity loan = loansRepository.findByMember_MemberIdAndBook_BookIdAndLoanStatusInForUpdate(
                memberId, bookId, OPEN_STATUSES).orElseThrow(OpenLoanNotFoundException::new);

        Instant now = Instant.now(clock);
        LocalDate today = LocalDate.ofInstant(now, clock.getZone());
        int lateDays = loan.getDueDate() == null ? 0 : countLateDays(loan.getDueDate(), today);

        BigDecimal fineAmount = finesService.createFine(loan, lateDays);

        loan.setLoanStatus(LoanStatus.RETURNED);
        loan.setCheckInDate(now);
        book.setAvailableCopies(book.getAvailableCopies() + 1);

        if (lateDays > 0) {
            member.setLateReturns(member.getLateReturns() + 1);
            if (member.getLateReturns() >= MAX_LATE_RETURNS && member.getMembershipStatus() == MembershipStatus.ACTIVE) {
                member.setMembershipStatus(MembershipStatus.SUSPENDED);
            }
        }
        return toResponse(loan, fineAmount);
    }

    @Transactional(readOnly = true)
    public List<LoanResponse> getOpenMemberLoans(Long id) {
        membersService.findMemberByIdOrThrow(id);
        List<LoansEntity> openLoans = loansRepository.findByMember_MemberIdAndLoanStatusIn(id, OPEN_STATUSES);
        List<LoanResponse> loanResponses = new ArrayList<>();

        for (LoansEntity loan : openLoans) {
            loanResponses.add(toResponse(loan));
        }
        return loanResponses;
    }

    @Transactional(readOnly = true)
    public Page<LoanResponse> getOpenBookLoans(Long id, Pageable pageable) {
        booksService.findBookOrThrow(id);
        Page<LoansEntity> loansEntityPage = loansRepository.findByBook_BookIdAndLoanStatusIn(id, OPEN_STATUSES, pageable);
        return loansEntityPage.map(this::toResponse);
    }

    @Transactional
    public void markDelayedLoans(LocalDate today) {
        loansRepository.markDelayed(LoanStatus.ACTIVE, LoanStatus.DELAYED, today);
    }

    private boolean isClosed(LocalDate day) {
        return closedDaysRepository.existsById(day);
    }

    private LocalDate nextOpenDay(LocalDate date) {
        LocalDate result = date;
        while (isClosed(result)) {
            result = result.plusDays(1);
        }
        return result;
    }

    private int countLateDays(LocalDate dueDate, LocalDate today) {
        LocalDate firstLateDay = dueDate.plusDays(1);
        if (firstLateDay.isAfter(today)) {
            return 0;
        }
        long calendarDays = ChronoUnit.DAYS.between(firstLateDay, today) + 1;
        long closedDays = closedDaysRepository.countByDayBetween(firstLateDay, today);
        return (int) (calendarDays - closedDays);
    }

    private LoanResponse toResponse(LoansEntity loan) {
        return new LoanResponse(loan.getLoanId(), loan.getMember().getMemberId(), loan.getBook().getBookId(),
                loan.getLoanStatus(), loan.getCheckOutDate(), loan.getCheckInDate(), loan.getDueDate());
    }

    private LoanResponse toResponse(LoansEntity loan, BigDecimal fineAmount) {
        LoanResponse response = toResponse(loan);
        response.setFineAmount(fineAmount);
        return response;
    }
}