package vivlio.service;

import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;
import vivlio.exception.customs.member.*;
import vivlio.exception.customs.member.*;
import vivlio.exception.customs.membership.MembershipNotFoundException;
import vivlio.model.entities.MembersEntity;
import vivlio.model.entities.MembershipsEntity;
import vivlio.model.enums.LoanStatus;
import vivlio.model.enums.MembershipStatus;
import vivlio.model.enums.MembershipTypes;
import vivlio.model.requests.MemberPostRequest;
import vivlio.model.requests.MemberPatchRequest;
import vivlio.model.responses.MemberResponse;
import vivlio.repository.LoansRepository;
import vivlio.repository.MembersRepository;
import vivlio.repository.MembershipsRepository;

import java.time.Clock;
import java.time.LocalDate;
import java.util.List;
import java.util.Optional;

@Service
@RequiredArgsConstructor
public class MembersService {

    private final MembersRepository membersRepository;
    private final LoansRepository loansRepository;
    private final MembershipsRepository membershipsRepository;
    private final Clock clock;

    private static final List<LoanStatus> OPEN_STATUSES = List.of(LoanStatus.ACTIVE, LoanStatus.DELAYED);

    @Transactional(readOnly = true)
    public MemberResponse getMemberById(Long id) {
        MembersEntity member = findMemberByIdOrThrow(id);
        return toResponse(member);
    }

    @Transactional(readOnly = true)
    public MemberResponse getMemberByPhone(String phoneNumber) {
        MembersEntity member = findMemberByPhoneOrThrow(phoneNumber);
        return toResponse(member);
    }

    @Transactional
    public MemberResponse postMember(MemberPostRequest request) {
        checkPhoneIsUnique(request.getPhoneNumber());

        if (request.getEmailAddress() != null) {
            checkEmailIsUnique(request.getEmailAddress().toLowerCase());
        }

        MembersEntity member = new MembersEntity();
        MembershipsEntity membership = membershipsRepository.findById(request.getMembershipType())
                .orElseThrow(() -> new MembershipNotFoundException(request.getMembershipType()));

        member.setName(request.getName().toUpperCase());
        member.setSurname(request.getSurname().toUpperCase());
        member.setPhoneNumber(request.getPhoneNumber());
        member.setEmailAddress(request.getEmailAddress().toLowerCase());
        member.setMembership(membership);
        member.setMembershipStatus(MembershipStatus.ACTIVE);
        member.setSubscriptionDate(LocalDate.now(clock));

        return toResponse(membersRepository.save(member));
    }

    @Transactional
    public MemberResponse patchMember(Long id, MemberPatchRequest request) {
        MembersEntity member = findMemberByIdOrThrow(id);

        if (request.getName() != null) {
            member.setName(request.getName().toUpperCase());
        }

        if (request.getSurname() != null) {
            member.setSurname(request.getSurname().toUpperCase());
        }

        if (request.getPhoneNumber() != null) {
            checkPhoneIsUniqueWithId(request.getPhoneNumber(), id);
            member.setPhoneNumber(request.getPhoneNumber());
        }

        if (request.getEmailAddress() != null) {
            checkEmailIsUniqueWithId(request.getEmailAddress(), id);
            member.setEmailAddress(request.getEmailAddress());
        }
        return toResponse(member);
    }

    @Transactional
    public MemberResponse renewSubscription(Long id, MembershipTypes membershipType) {
        MembersEntity member = findMemberByIdOrThrowForUpdate(id);

        if (member.getMembershipStatus() == MembershipStatus.SUSPENDED) {
            throw new MemberSuspendedException(id);
        }

        MembershipsEntity membership = membershipsRepository.findById(membershipType)
                .orElseThrow(() -> new MembershipNotFoundException(membershipType));

        if (loansRepository.existsByMember_MemberIdAndLoanStatusIn(id, OPEN_STATUSES)) {
            throw new MemberHasOpenLoansException();
        }

        member.setMembership(membership);
        member.setSubscriptionDate(LocalDate.now(clock));
        member.setMembershipStatus(MembershipStatus.ACTIVE);
        member.setLateReturns(0);
        return toResponse(member);
    }

    @Transactional
    public void expireSubscriptions(LocalDate today) {
        LocalDate endDate = today.minusYears(1);
        membersRepository.expireSubscriptions(List.of(MembershipStatus.ACTIVE, MembershipStatus.SUSPENDED), MembershipStatus.EXPIRED, endDate);
    }

    @Transactional
    public void deleteMember(Long id) {
        MembersEntity member = findMemberByIdOrThrowForUpdate(id);
        if (loansRepository.existsByMember_MemberId(id)) {
            throw new MemberHasLoanHistoryException();
        }
        membersRepository.delete(member);
    }

    public MembersEntity findMemberByIdOrThrow(Long id) {
        Optional<MembersEntity> optionalMember = membersRepository.findById(id);

        if (optionalMember.isEmpty()) {
            throw new MemberNotFoundException(id);
        }
        return optionalMember.get();
    }

    public MembersEntity findMemberByIdOrThrowForUpdate(Long id) {
        Optional<MembersEntity> optionalMembers = membersRepository.findByIdForUpdate(id);

        if (optionalMembers.isEmpty()) {
            throw new MemberNotFoundException(id);
        }
        return optionalMembers.get();
    }

    public MembersEntity findMemberByPhoneOrThrow(String phoneNumber) {
        Optional<MembersEntity> optionalMember = membersRepository.findByPhoneNumber(phoneNumber);

        if (optionalMember.isEmpty()) {
            throw new MemberNotFoundByPhoneException(phoneNumber);
        }
        return optionalMember.get();
    }

    private void checkEmailIsUnique(String emailAddress) {
        if (membersRepository.existsByEmailAddress(emailAddress)) {
            throw new EmailAlreadyExistsException();
        }
    }

    private void checkPhoneIsUnique(String phoneNumber) {
        if (membersRepository.existsByPhoneNumber(phoneNumber)) {
            throw new PhoneNumberAlreadyExistsException();
        }
    }

    private void checkEmailIsUniqueWithId(String emailAddress, Long memberId) {
        if (membersRepository.existsByEmailAddressAndMemberIdNot(emailAddress, memberId)) {
            throw new EmailAlreadyExistsException();
        }
    }

    private void checkPhoneIsUniqueWithId(String phoneNumber, Long memberId) {
        if (membersRepository.existsByPhoneNumberAndMemberIdNot(phoneNumber, memberId)) {
            throw new PhoneNumberAlreadyExistsException();
        }
    }

    private MemberResponse toResponse(MembersEntity member) {
        return new MemberResponse(
                member.getMemberId(),
                member.getName(),
                member.getSurname(),
                member.getPhoneNumber(),
                member.getEmailAddress(),
                member.getMembership().getMembershipType(),
                member.getMembershipStatus(),
                member.getSubscriptionDate(),
                member.getLateReturns(),
                loansRepository.countByMember_MemberIdAndLoanStatusIn(member.getMemberId(), OPEN_STATUSES));
    }
}