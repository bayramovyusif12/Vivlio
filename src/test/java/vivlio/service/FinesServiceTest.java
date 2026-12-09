package vivlio.service;

import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.ArgumentCaptor;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;
import vivlio.exception.customs.fine.FineAlreadyPaidException;
import vivlio.exception.customs.fine.FineNotFoundException;
import vivlio.exception.customs.member.MemberNotFoundException;
import vivlio.model.entities.FinesEntity;
import vivlio.model.entities.LoansEntity;
import vivlio.model.entities.MembersEntity;
import vivlio.model.entities.MembershipsEntity;
import vivlio.model.enums.FineStatus;
import vivlio.model.responses.FineResponse;
import vivlio.repository.FinesRepository;

import java.math.BigDecimal;
import java.util.List;
import java.util.Optional;

import static org.junit.jupiter.api.Assertions.*;
import static org.mockito.ArgumentMatchers.any;
import static org.mockito.Mockito.*;

@ExtendWith(MockitoExtension.class)
public class FinesServiceTest {

    @Mock
    private FinesRepository finesRepository;
    @Mock
    private MembersService membersService;

    private FinesService finesService;
    private FinesEntity fine;
    private MembersEntity member;
    private LoansEntity loan;

    @BeforeEach
    void setUp() {
        finesService = new FinesService(finesRepository, membersService);

        MembershipsEntity membership = new MembershipsEntity();
        membership.setDailyFine(new BigDecimal("1.00"));

        member = new MembersEntity();
        member.setMemberId(1L);
        member.setMembership(membership);

        loan = new LoansEntity();
        loan.setLoanId(1L);
        loan.setMember(member);

        fine = new FinesEntity();
        fine.setLoan(loan);
        fine.setMember(member);
        fine.setFineStatus(FineStatus.UNPAID);
        fine.setLateDays(5);
    }

    @Test
    void getUnpaidMemberFines() {
        when(membersService.findMemberByIdOrThrow(1L)).thenReturn(member);
        when(finesRepository.findByMember_MemberIdAndFineStatus(1L, FineStatus.UNPAID)).thenReturn(List.of(fine));

        List<FineResponse> responses = finesService.getUnpaidMemberFines(1L);

        assertEquals(1, responses.size());
        assertEquals(FineStatus.UNPAID, responses.getFirst().getFineStatus());
        assertEquals(5, responses.getFirst().getLateDays());
    }

    @Test
    void getMemberFinesWhenMemberNotFound() {
        when(membersService.findMemberByIdOrThrow(1L)).thenThrow(new MemberNotFoundException(1L));
        assertThrows(MemberNotFoundException.class, () -> finesService.getUnpaidMemberFines(1L));
    }

    @Test
    void getMemberFinesWhenMemberHasNone() {
        when(membersService.findMemberByIdOrThrow(1L)).thenReturn(member);
        when(finesRepository.findByMember_MemberIdAndFineStatus(1L, FineStatus.UNPAID)).thenReturn(List.of());
        assertTrue(finesService.getUnpaidMemberFines(1L).isEmpty());
    }

    @Test
    void payFine() {
        when(finesRepository.findByIdForUpdate(1L)).thenReturn(Optional.of(fine));
        when(finesRepository.save(fine)).thenReturn(fine);

        FineResponse response = finesService.payFine(1L);

        assertEquals(FineStatus.PAID, response.getFineStatus());
        assertNotNull(fine.getPaidAt());
    }

    @Test
    void payFineWhenFineNotFound() {
        when(finesRepository.findByIdForUpdate(1L)).thenReturn(Optional.empty());
        assertThrows(FineNotFoundException.class, () -> finesService.payFine(1L));
    }

    @Test
    void payFineWhenAlreadyPaid() {
        fine.setFineStatus(FineStatus.PAID);
        when(finesRepository.findByIdForUpdate(1L)).thenReturn(Optional.of(fine));

        assertThrows(FineAlreadyPaidException.class, () -> finesService.payFine(1L));
        verify(finesRepository, never()).save(any());
    }

    @Test
    void createFine() {
        fine.setFineStatus(FineStatus.UNPAID);
        fine.setDailyFine(new BigDecimal("1.00"));

        when(finesRepository.findByLoan_LoanId(1L)).thenReturn(Optional.of(fine));
        when(finesRepository.save(any(FinesEntity.class))).thenAnswer(invocation -> invocation.getArgument(0));

        finesService.createFine(loan, 5);

        assertEquals(5, fine.getLateDays());
        assertEquals(new BigDecimal("5.00"), fine.getAmount());
        verify(finesRepository).save(fine);
    }

    @Test
    void createFineWhenNoExistingFine() {
        when(finesRepository.findByLoan_LoanId(1L)).thenReturn(Optional.empty());
        when(finesRepository.save(any(FinesEntity.class))).thenAnswer(inv -> inv.getArgument(0));

        BigDecimal amount = finesService.createFine(loan, 3);

        ArgumentCaptor<FinesEntity> captor = ArgumentCaptor.forClass(FinesEntity.class);
        verify(finesRepository).save(captor.capture());

        FinesEntity saved = captor.getValue();

        assertEquals(new BigDecimal("3.00"), amount);
        assertSame(loan, saved.getLoan());
        assertSame(member, saved.getMember());
        assertEquals(new BigDecimal("1.00"), saved.getDailyFine());
        assertEquals(FineStatus.UNPAID, saved.getFineStatus());
        assertEquals(3, saved.getLateDays());
        assertNotNull(saved.getCreatedAt());
    }

    @Test
    void createFineWhenNoLateDays() {
        BigDecimal amount = finesService.createFine(loan, 0);
        assertEquals(new BigDecimal("0"), amount);
        verifyNoInteractions(finesRepository);
    }

    @Test
    void createFineWhenFinePaid() {
        fine.setFineStatus(FineStatus.PAID);
        fine.setLateDays(1);
        fine.setAmount(BigDecimal.ZERO);

        when(finesRepository.findByLoan_LoanId(1L)).thenReturn(Optional.of(fine));

        BigDecimal amount = finesService.createFine(loan, 1);

        assertEquals(new BigDecimal(0), amount);
        assertEquals(1, fine.getLateDays());
        assertEquals(FineStatus.PAID, fine.getFineStatus());
        verify(finesRepository, never()).save(any());
    }
}