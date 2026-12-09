package vivlio.service;

import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.InjectMocks;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;
import vivlio.exception.customs.member.*;
import vivlio.exception.customs.membership.MembershipNotFoundException;
import vivlio.model.entities.MembersEntity;
import vivlio.model.entities.MembershipsEntity;
import vivlio.model.enums.LoanStatus;
import vivlio.model.enums.MembershipStatus;
import vivlio.model.enums.MembershipTypes;
import vivlio.model.requests.MemberPatchRequest;
import vivlio.model.requests.MemberPostRequest;
import vivlio.model.responses.MemberResponse;
import vivlio.repository.LoansRepository;
import vivlio.repository.MembersRepository;
import vivlio.repository.MembershipsRepository;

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
class MembersServiceTest {

    @Mock
    private MembersRepository membersRepository;
    @Mock
    private LoansRepository loansRepository;
    @Mock
    private MembershipsRepository membershipsRepository;

    @InjectMocks
    private MembersService membersService;

    private MembersEntity existingMember;
    private MembershipsEntity membership;
    private MemberPostRequest memberPostRequest;
    private MemberPatchRequest memberPatchRequest;

    @BeforeEach
    void setUp() {
        Clock clock = Clock.fixed(Instant.parse("2026-01-01T08:00:00Z"), ZoneId.of("Asia/Baku"));

        membersService = new MembersService(membersRepository, loansRepository, membershipsRepository, clock);

        membership = new MembershipsEntity();
        membership.setMembershipType(MembershipTypes.BRONZE);

        existingMember = new MembersEntity();
        existingMember.setMemberId(1L);
        existingMember.setName("NAME");
        existingMember.setSurname("SURNAME");
        existingMember.setPhoneNumber("0123456");
        existingMember.setEmailAddress("email@email.com");
        existingMember.setMembership(membership);
        existingMember.setMembershipStatus(MembershipStatus.ACTIVE);
        existingMember.setSubscriptionDate(LocalDate.of(2026, 1, 1));
        existingMember.setLateReturns(0);

        memberPostRequest = new MemberPostRequest("NAME", "SURNAME",
                "0123456", "email@email.com", MembershipTypes.BRONZE);

        memberPatchRequest = new MemberPatchRequest("NAME", "SURNAME", "0123456", "email@email.com");
    }

    @Test
    void getMemberById() {
        when(membersRepository.findById(1L)).thenReturn(Optional.of(existingMember));
        MemberResponse response = membersService.getMemberById(1L);
        assertEquals(1L, response.getMemberId());
    }

    @Test
    void getMemberByPhone() {
        when(membersRepository.findByPhoneNumber("0123456")).thenReturn(Optional.of(existingMember));
        MemberResponse response = membersService.getMemberByPhone("0123456");
        assertEquals("0123456", response.getPhoneNumber());
    }

    @Test
    void postMember() {
        when(membershipsRepository.findById(MembershipTypes.BRONZE)).thenReturn(Optional.of(membership));
        when(membersRepository.existsByPhoneNumber("0123456")).thenReturn(false);
        when(membersRepository.existsByEmailAddress("email@email.com")).thenReturn(false);
        when(membersRepository.save(any(MembersEntity.class))).thenReturn(existingMember);

        MemberResponse response = membersService.postMember(memberPostRequest);

        assertEquals("NAME", response.getName());
        assertEquals("SURNAME", response.getSurname());
        assertEquals("0123456", response.getPhoneNumber());
        assertEquals("email@email.com", response.getEmailAddress());
        assertEquals(MembershipTypes.BRONZE, response.getMembershipType());

        verify(membersRepository).save(any(MembersEntity.class));
    }

    @Test
    void postMemberWhenPhoneAlreadyExists() {
        when(membersRepository.existsByPhoneNumber("0123456")).thenReturn(true);
        assertThrows(PhoneNumberAlreadyExistsException.class, () -> membersService.postMember(memberPostRequest));
        verify(membersRepository, never()).save(any());
    }

    @Test
    void postMemberWhenEmailAlreadyExists() {
        when(membersRepository.existsByEmailAddress("email@email.com")).thenReturn(true);
        assertThrows(EmailAlreadyExistsException.class, () -> membersService.postMember(memberPostRequest));
        verify(membersRepository, never()).save(any());
    }

    @Test
    void postMemberWhenMembershipNotFound() {
        when(membershipsRepository.findById(MembershipTypes.BRONZE)).thenReturn(Optional.empty());
        assertThrows(MembershipNotFoundException.class, () -> membersService.postMember(memberPostRequest));
        verify(membersRepository, never()).save(any());
    }

    @Test
    void patchMember() {
        when(membersRepository.findById(1L)).thenReturn(Optional.of(existingMember));
        when(membersRepository.existsByPhoneNumberAndMemberIdNot("0123456", 1L)).thenReturn(false);
        when(membersRepository.existsByEmailAddressAndMemberIdNot("email@email.com", 1L)).thenReturn(false);

        MemberResponse response = membersService.patchMember(1L, memberPatchRequest);

        assertEquals("NAME", response.getName());
        assertEquals("SURNAME", response.getSurname());
        assertEquals("0123456", response.getPhoneNumber());
        assertEquals("email@email.com", response.getEmailAddress());
    }

    @Test
    void patchMemberWhenPhoneAlreadyExists() {
        when(membersRepository.findById(1L)).thenReturn(Optional.of(existingMember));
        when(membersRepository.existsByPhoneNumberAndMemberIdNot("0123456", 1L)).thenReturn(true);
        assertThrows(PhoneNumberAlreadyExistsException.class, () -> membersService.patchMember(1L, memberPatchRequest));
    }

    @Test
    void patchMemberWhenEmailAlreadyExists() {
        when(membersRepository.findById(1L)).thenReturn(Optional.of(existingMember));
        when(membersRepository.existsByEmailAddressAndMemberIdNot("email@email.com", 1L)).thenReturn(true);
        assertThrows(EmailAlreadyExistsException.class, () -> membersService.patchMember(1L, memberPatchRequest));
    }

    @Test
    void renewSubscription() {
        when(membersRepository.findByIdForUpdate(1L)).thenReturn(Optional.of(existingMember));
        when(membershipsRepository.findById(MembershipTypes.BRONZE)).thenReturn(Optional.of(membership));
        when(loansRepository.existsByMember_MemberIdAndLoanStatusIn(1L, List.of(LoanStatus.ACTIVE, LoanStatus.DELAYED))).thenReturn(false);

        MemberResponse response = membersService.renewSubscription(1L, MembershipTypes.BRONZE);

        assertNotNull(response);
        assertEquals(MembershipTypes.BRONZE, response.getMembershipType());
        assertEquals(LocalDate.of(2026, 1, 1), existingMember.getSubscriptionDate());
        assertEquals(MembershipStatus.ACTIVE, existingMember.getMembershipStatus());
        assertEquals(0, existingMember.getLateReturns());
    }

    @Test
    void renewSubscriptionWhenSuspended() {
        existingMember.setMembershipStatus(MembershipStatus.SUSPENDED);
        when(membersRepository.findByIdForUpdate(1L)).thenReturn(Optional.of(existingMember));
        assertThrows(MemberSuspendedException.class, () -> membersService.renewSubscription(1L, MembershipTypes.BRONZE));
    }

    @Test
    void renewSubscriptionWhenMembershipNotFound() {
        when(membersRepository.findByIdForUpdate(1L)).thenReturn(Optional.of(existingMember));
        when(membershipsRepository.findById(MembershipTypes.BRONZE)).thenReturn(Optional.empty());
        assertThrows(MembershipNotFoundException.class, () -> membersService.renewSubscription(1L, MembershipTypes.BRONZE));
    }

    @Test
    void renewSubscriptionWhenMemberHasOpenLoans() {
        when(membersRepository.findByIdForUpdate(1L)).thenReturn(Optional.of(existingMember));
        when(membershipsRepository.findById(MembershipTypes.BRONZE)).thenReturn(Optional.of(membership));
        when(loansRepository.existsByMember_MemberIdAndLoanStatusIn(1L, List.of(LoanStatus.ACTIVE, LoanStatus.DELAYED))).thenReturn(true);

        assertThrows(MemberHasOpenLoansException.class, () -> membersService.renewSubscription(1L, MembershipTypes.BRONZE));
        assertEquals(membership, existingMember.getMembership());
    }

    @Test
    void expireSubscription() {
        LocalDate today = LocalDate.of(2026, 1, 1);
        LocalDate endDate = today.minusYears(1);

        membersService.expireSubscriptions(today);
        verify(membersRepository).expireSubscriptions(List.of(MembershipStatus.ACTIVE, MembershipStatus.SUSPENDED), MembershipStatus.EXPIRED, endDate);
    }

    @Test
    void deleteMember() {
        when(membersRepository.findByIdForUpdate(1L)).thenReturn(Optional.of(existingMember));
        when(loansRepository.existsByMember_MemberId(1L)).thenReturn(false);

        membersService.deleteMember(1L);
        verify(membersRepository).delete(existingMember);
    }

    @Test
    void deleteMemberWhenLoansExist() {
        when(membersRepository.findByIdForUpdate(1L)).thenReturn(Optional.of(existingMember));
        when(loansRepository.existsByMember_MemberId(1L)).thenReturn(true);

        assertThrows(MemberHasLoanHistoryException.class, () -> membersService.deleteMember(1L));
        verify(membersRepository, never()).delete(any());
    }

    @Test
    void findMemberByPhoneOrThrow() {
        when(membersRepository.findByPhoneNumber("0123456")).thenReturn(Optional.empty());
        assertThrows(MemberNotFoundByPhoneException.class, () -> membersService.findMemberByPhoneOrThrow("0123456"));
    }

    @Test
    void findMemberByIdOrThrowWhenFound() {
        when(membersRepository.findById(1L)).thenReturn(Optional.of(existingMember));
        assertSame(existingMember, membersService.findMemberByIdOrThrow(1L));
    }

    @Test
    void findMemberByIdOrThrowWhenNotFound() {
        when(membersRepository.findById(1L)).thenReturn(Optional.empty());
        assertThrows(MemberNotFoundException.class, () -> membersService.findMemberByIdOrThrow(1L));
    }

    @Test
    void findMemberByIdOrThrowForUpdateWhenFound() {
        when(membersRepository.findByIdForUpdate(1L)).thenReturn(Optional.of(existingMember));
        assertSame(existingMember, membersService.findMemberByIdOrThrowForUpdate(1L));
    }

    @Test
    void findMemberByIdOrThrowForUpdateWhenNotFound() {
        when(membersRepository.findByIdForUpdate(1L)).thenReturn(Optional.empty());
        assertThrows(MemberNotFoundException.class, () -> membersService.findMemberByIdOrThrowForUpdate(1L));
    }
}