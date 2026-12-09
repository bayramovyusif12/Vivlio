package vivlio.service;

import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;
import vivlio.exception.customs.membership.MembershipNotFoundException;
import vivlio.model.entities.MembershipsEntity;
import vivlio.model.enums.MembershipTypes;
import vivlio.model.requests.MembershipPatchRequest;
import vivlio.model.responses.MembershipResponse;
import vivlio.repository.MembersRepository;
import vivlio.repository.MembershipsRepository;

import java.math.BigDecimal;
import java.util.List;
import java.util.Optional;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertThrows;
import static org.mockito.Mockito.*;

@ExtendWith(MockitoExtension.class)
public class MembershipsServiceTest {

    @Mock
    private MembershipsRepository membershipsRepository;
    @Mock
    private MembersRepository membersRepository;

    private MembershipsService membershipsService;
    private MembershipsEntity bronze;

    @BeforeEach
    void setUp() {
        membershipsService = new MembershipsService(membershipsRepository, membersRepository);

        bronze = new MembershipsEntity();
        bronze.setMembershipType(MembershipTypes.BRONZE);
        bronze.setLoanLimit(3);
        bronze.setLoanPeriodDays(14);
        bronze.setDailyFine(new BigDecimal("1.00"));
        bronze.setYearlyFee(new BigDecimal("20.00"));
    }

    @Test
    void getAllMemberships() {
        when(membershipsRepository.findAll()).thenReturn(List.of(bronze));
        List<MembershipResponse> responses = membershipsService.getMemberships();
        assertEquals(MembershipTypes.BRONZE, responses.getFirst().getMembershipType());
    }

    @Test
    void patchMembership() {
        MembershipPatchRequest request = new MembershipPatchRequest();
        request.setLoanLimit(4);
        request.setDailyFine(new BigDecimal("0.75"));
        when(membershipsRepository.findById(MembershipTypes.BRONZE)).thenReturn(Optional.of(bronze));

        MembershipResponse response = membershipsService.patchMembership(MembershipTypes.BRONZE, request);

        assertEquals(4, response.getLoanLimit());
        assertEquals(new BigDecimal("0.75"), response.getDailyFine());
        assertEquals(14, response.getLoanPeriodDays());
        assertEquals(new BigDecimal("20.00"), response.getYearlyFee());
    }

    @Test
    void patchMembershipWhenNotFound() {
        when(membershipsRepository.findById(MembershipTypes.GOLD)).thenReturn(Optional.empty());
        assertThrows(MembershipNotFoundException.class,
                () -> membershipsService.patchMembership(MembershipTypes.GOLD, new MembershipPatchRequest()));
    }
}