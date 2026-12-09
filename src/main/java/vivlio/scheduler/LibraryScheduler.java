package vivlio.scheduler;

import lombok.RequiredArgsConstructor;
import net.javacrumbs.shedlock.spring.annotation.SchedulerLock;
import org.springframework.scheduling.annotation.Scheduled;
import org.springframework.stereotype.Component;
import vivlio.service.LoansService;
import vivlio.service.MembersService;

import java.time.Clock;
import java.time.LocalDate;

@Component
@RequiredArgsConstructor
public class LibraryScheduler {

    private final LoansService loansService;
    private final MembersService membersService;
    private final Clock clock;

    @Scheduled(cron = "${scheduler.check-cron}", zone = "Asia/Baku")
    @SchedulerLock(name = "dailyCheck", lockAtMostFor = "PT10M", lockAtLeastFor = "PT5S")
    public void dailyCheck() {
        LocalDate today = LocalDate.now(clock);
        loansService.markDelayedLoans(today);
        membersService.expireSubscriptions(today);
    }
}