package vivlio.service;

import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.PageImpl;
import org.springframework.data.domain.PageRequest;
import org.springframework.data.domain.Pageable;
import vivlio.exception.customs.book.BookNotAvailableException;
import vivlio.exception.customs.loan.DuplicateLoanException;
import vivlio.exception.customs.loan.LoanLimitReachedException;
import vivlio.exception.customs.loan.OpenLoanNotFoundException;
import vivlio.exception.customs.member.MemberNotFoundException;
import vivlio.exception.customs.membership.MembershipNotActiveException;
import vivlio.model.entities.BooksEntity;
import vivlio.model.entities.LoansEntity;
import vivlio.model.entities.MembersEntity;
import vivlio.model.entities.MembershipsEntity;
import vivlio.model.enums.LoanStatus;
import vivlio.model.enums.MembershipStatus;
import vivlio.model.enums.MembershipTypes;
import vivlio.model.responses.LoanResponse;
import vivlio.repository.ClosedDaysRepository;
import vivlio.repository.LoansRepository;

import java.math.BigDecimal;
import java.time.Clock;
import java.time.Instant;
import java.time.LocalDate;
import java.time.ZoneId;
import java.util.List;
import java.util.Optional;

import static org.junit.jupiter.api.Assertions.*;
import static org.mockito.ArgumentMatchers.any;
import static org.mockito.Mockito.never;
import static org.mockito.Mockito.verify;
import static org.mockito.Mockito.when;

@ExtendWith(MockitoExtension.class)
class LoansServiceTest {

    @Mock
    private LoansRepository loansRepository;
    @Mock
    private MembersService membersService;
    @Mock
    private BooksService booksService;
    @Mock
    private FinesService finesService;
    @Mock
    private ClosedDaysRepository closedDaysRepository;

    private LoansService loansService;
    private MembersEntity member;
    private BooksEntity book;
    private LoansEntity loan;

    private static final List<LoanStatus> OPEN_STATUSES = List.of(LoanStatus.ACTIVE, LoanStatus.DELAYED);
    private static final Clock CLOCK = Clock.fixed(Instant.parse("2026-10-26T10:00:00Z"), ZoneId.of("Asia/Baku"));

    @BeforeEach
    void setUp() {
        MembershipsEntity membership = new MembershipsEntity();
        membership.setMembershipType(MembershipTypes.BRONZE);
        membership.setLoanLimit(3);
        membership.setLoanPeriodDays(14);
        membership.setDailyFine(new BigDecimal("1.00"));
        membership.setYearlyFee(new BigDecimal("20.00"));

        member = new MembersEntity();
        member.setMemberId(1L);
        member.setName("NAME");
        member.setMembership(membership);
        member.setMembershipStatus(MembershipStatus.ACTIVE);

        book = new BooksEntity();
        book.setBookId(1L);
        book.setTitle("TITLE");
        book.setAuthor("AUTHOR");
        book.setEdition(1);
        book.setAvailableCopies(2);

        loan = new LoansEntity();
        loan.setLoanId(1L);
        loan.setMember(member);
        loan.setBook(book);
        loan.setLoanStatus(LoanStatus.ACTIVE);
        loan.setCheckOutDate(Instant.parse("2026-10-26T10:00:00Z"));

        loansService = new LoansService(loansRepository, closedDaysRepository, membersService, booksService, finesService, CLOCK);
    }

    private void bringBookAndMember() {
        when(booksService.findBookOrThrowForUpdate(1L)).thenReturn(book);
        when(membersService.findMemberByIdOrThrowForUpdate(1L)).thenReturn(member);
    }

    @Test
    void checkOut() {
        bringBookAndMember();
        when(loansRepository.findByMember_MemberIdAndBook_BookIdAndLoanStatusIn(1L, 1L, OPEN_STATUSES))
                .thenReturn(null);
        when(loansRepository.save(any(LoansEntity.class))).thenReturn(loan);

        LoanResponse response = loansService.checkOut(1L, 1L);

        assertEquals(1L, response.getMemberId());
        assertEquals(1L, response.getBookId());
        assertNotNull(response.getCheckOutDate());
        assertEquals(1, book.getAvailableCopies());
        verify(loansRepository).save(any(LoansEntity.class));
    }

    @Test
    void checkOutWhenNoCopy() {
        book.setAvailableCopies(0);
        when(booksService.findBookOrThrowForUpdate(1L)).thenReturn(book);
        assertThrows(BookNotAvailableException.class, () -> loansService.checkOut(1L, 1L));
        verify(loansRepository, never()).save(any());
    }

    @Test
    void checkOutWhenLoanLimitReached() {
        bringBookAndMember();
        when(loansRepository.countByMember_MemberIdAndLoanStatusIn(1L, OPEN_STATUSES)).thenReturn(3);

        assertThrows(LoanLimitReachedException.class, () -> loansService.checkOut(1L, 1L));
        verify(loansRepository, never()).save(any());
    }

    @Test
    void checkOutWhenDuplicateLoan() {
        bringBookAndMember();
        when(loansRepository.findByMember_MemberIdAndBook_BookIdAndLoanStatusIn(1L, 1L, OPEN_STATUSES))
                .thenReturn(loan);

        assertThrows(DuplicateLoanException.class, () -> loansService.checkOut(1L, 1L));
        verify(loansRepository, never()).save(any());
    }

    @Test
    void checkOutWhenMembershipNotActive() {
        bringBookAndMember();
        member.setMembershipStatus(MembershipStatus.EXPIRED);

        assertThrows(MembershipNotActiveException.class, () -> loansService.checkOut(1L, 1L));
        assertEquals(2, book.getAvailableCopies());
        verify(loansRepository, never()).save(any());
    }

    @Test
    void checkOutWhenDueOnClosedDay() {
        bringBookAndMember();
        when(closedDaysRepository.existsById(LocalDate.of(2026, 11, 9))).thenReturn(true);
        when(loansRepository.save(any(LoansEntity.class))).thenAnswer(invocation -> invocation.getArgument(0));

        LoanResponse response = loansService.checkOut(1L, 1L);
        assertEquals(LocalDate.of(2026, 11, 10), response.getDueDate());
    }

    @Test
    void checkIn() {
        bringBookAndMember();
        when(loansRepository.findByMember_MemberIdAndBook_BookIdAndLoanStatusInForUpdate(1L, 1L, OPEN_STATUSES))
                .thenReturn(Optional.of(loan));

        LoanResponse response = loansService.checkIn(1L, 1L);

        assertEquals(1L, response.getLoanId());
        assertEquals(3, book.getAvailableCopies());
        assertEquals(LoanStatus.RETURNED, loan.getLoanStatus());
    }

    @Test
    void checkInWhenNoOpenLoan() {
        bringBookAndMember();
        when(loansRepository.findByMember_MemberIdAndBook_BookIdAndLoanStatusInForUpdate(1L, 1L, OPEN_STATUSES))
                .thenReturn(Optional.empty());

        assertThrows(OpenLoanNotFoundException.class, () -> loansService.checkIn(1L, 1L));
    }

    @Test
    void checkInWhenThirdLate() {
        bringBookAndMember();
        member.setLateReturns(2);

        loan.setMember(member);
        loan.setBook(book);
        loan.setLoanStatus(LoanStatus.ACTIVE);
        loan.setDueDate(LocalDate.of(2026, 10, 23));

        when(loansRepository.findByMember_MemberIdAndBook_BookIdAndLoanStatusInForUpdate(1L, 1L, OPEN_STATUSES))
                .thenReturn(Optional.of(loan));
        when(finesService.createFine(loan, 3)).thenReturn(new BigDecimal("3.00"));

        loansService.checkIn(1L, 1L);

        assertEquals(3, member.getLateReturns());
        assertEquals(MembershipStatus.SUSPENDED, member.getMembershipStatus());
    }

    @Test
    void getOpenMemberLoans() {
        when(membersService.findMemberByIdOrThrow(1L)).thenReturn(member);
        when(loansRepository.findByMember_MemberIdAndLoanStatusIn(1L, OPEN_STATUSES)).thenReturn(List.of(loan));

        List<LoanResponse> responses = loansService.getOpenMemberLoans(1L);

        assertEquals(1, responses.size());
        assertEquals(1L, responses.getFirst().getLoanId());
        assertEquals(1L, responses.getFirst().getMemberId());
        assertEquals(1L, responses.getFirst().getBookId());
        assertEquals(LoanStatus.ACTIVE, responses.getFirst().getLoanStatus());
    }

    @Test
    void getOpenMemberLoansWhenMemberNotFound() {
        when(membersService.findMemberByIdOrThrow(1L)).thenThrow(new MemberNotFoundException(1L));
        assertThrows(MemberNotFoundException.class, () -> loansService.getOpenMemberLoans(1L));
    }

    @Test
    void getOpenMemberLoansWhenNoOpenLoans() {
        when(membersService.findMemberByIdOrThrow(1L)).thenReturn(member);
        when(loansRepository.findByMember_MemberIdAndLoanStatusIn(1L, OPEN_STATUSES)).thenReturn(List.of());
        assertTrue(loansService.getOpenMemberLoans(1L).isEmpty());
    }

    @Test
    void getOpenBookLoans() {
        Pageable pageable = PageRequest.of(0, 10);
        Page<LoansEntity> page = new PageImpl<>(List.of(loan), pageable, 1);
        when(loansRepository.findByBook_BookIdAndLoanStatusIn(1L, OPEN_STATUSES, pageable)).thenReturn(page);

        Page<LoanResponse> result = loansService.getOpenBookLoans(1L, pageable);

        assertEquals(1, result.getTotalElements());
        assertEquals(1, result.getContent().size());
        assertEquals(1L, result.getContent().getFirst().getLoanId());
        assertEquals(1L, result.getContent().getFirst().getMemberId());
        assertEquals(1L, result.getContent().getFirst().getBookId());
    }

    @Test
    void getOpenBookLoansWhenNoOpenLoans() {
        Pageable pageable = PageRequest.of(0, 10);
        when(booksService.findBookOrThrow(1L)).thenReturn(book);
        when(loansRepository.findByBook_BookIdAndLoanStatusIn(1L, OPEN_STATUSES, pageable)).thenReturn(Page.empty(pageable));

        Page<LoanResponse> result = loansService.getOpenBookLoans(1L, pageable);

        assertTrue(result.isEmpty());
    }

    @Test
    void markDelayedLoansUpdatesActiveLoansPastTheirDueDate() {
        loansService.markDelayedLoans(LocalDate.now());
        verify(loansRepository).markDelayed(LoanStatus.ACTIVE, LoanStatus.DELAYED, LocalDate.now());
    }
}