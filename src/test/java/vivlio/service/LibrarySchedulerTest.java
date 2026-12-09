package vivlio.service;

import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.InOrder;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;
import vivlio.scheduler.LibraryScheduler;

import java.time.Clock;
import java.time.Instant;
import java.time.LocalDate;
import java.time.ZoneId;

import static org.mockito.Mockito.*;

@ExtendWith(MockitoExtension.class)
class LibrarySchedulerTest {

    @Mock
    private LoansService loansService;
    @Mock
    private MembersService membersService;

    private LibraryScheduler scheduler;

    private static final Clock CLOCK = Clock.fixed(Instant.parse("2026-11-12T08:00:00Z"), ZoneId.of("Asia/Baku"));
    private static final LocalDate TODAY = LocalDate.of(2026, 11, 12);

    @BeforeEach
    void setUp() {
        scheduler = new LibraryScheduler(loansService, membersService, CLOCK);
    }

    @Test
    void dailyCheck() {
        scheduler.dailyCheck();
        InOrder order = inOrder(loansService, membersService);
        order.verify(loansService).markDelayedLoans(TODAY);
        order.verify(membersService).expireSubscriptions(TODAY);
    }
}