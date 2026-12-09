package vivlio.service;

import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;
import vivlio.exception.customs.membership.MembershipNotFoundException;
import vivlio.model.entities.MembershipsEntity;
import vivlio.model.enums.MembershipTypes;
import vivlio.model.requests.MembershipPatchRequest;
import vivlio.model.responses.MembershipResponse;
import vivlio.repository.MembersRepository;
import vivlio.repository.MembershipsRepository;

import java.util.List;

@Service
@RequiredArgsConstructor
public class MembershipsService {

    private final MembershipsRepository membershipsRepository;
    private final MembersRepository membersRepository;

    @Transactional(readOnly = true)
    public List<MembershipResponse> getMemberships() {
        return membershipsRepository.findAll().stream().map(this::toResponse).toList();
    }

    @Transactional
    public MembershipResponse patchMembership(MembershipTypes type, MembershipPatchRequest request) {
        MembershipsEntity membership = findMembershipOrThrow(type);

        if (request.getLoanLimit() != null) {
            membership.setLoanLimit(request.getLoanLimit());
        }
        if (request.getLoanPeriodDays() != null) {
            membership.setLoanPeriodDays(request.getLoanPeriodDays());
        }
        if (request.getDailyFine() != null) {
            membership.setDailyFine(request.getDailyFine());
        }
        if (request.getYearlyFee() != null) {
            membership.setYearlyFee(request.getYearlyFee());
        }
        return toResponse(membership);
    }

    MembershipsEntity findMembershipOrThrow(MembershipTypes type) {
        return membershipsRepository.findById(type).orElseThrow(() -> new MembershipNotFoundException(type));
    }

    private MembershipResponse toResponse(MembershipsEntity membership) {
        return new MembershipResponse(membership.getMembershipType(), membership.getLoanLimit(),
                membership.getLoanPeriodDays(), membership.getDailyFine(), membership.getYearlyFee());
    }
}