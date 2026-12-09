package vivlio.integration;

import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.context.SpringBootTest;
import vivlio.exception.customs.loan.LoanLimitReachedException;
import vivlio.model.entities.BooksEntity;
import vivlio.model.entities.MembersEntity;
import vivlio.model.entities.MembershipsEntity;
import vivlio.model.enums.LoanStatus;
import vivlio.model.enums.MembershipStatus;
import vivlio.model.enums.MembershipTypes;
import vivlio.repository.BooksRepository;
import vivlio.repository.LoansRepository;
import vivlio.repository.MembersRepository;
import vivlio.repository.MembershipsRepository;
import vivlio.service.LoansService;

import java.time.LocalDate;
import java.util.ArrayList;
import java.util.List;
import java.util.concurrent.*;

import static org.junit.jupiter.api.Assertions.*;

@SpringBootTest
public class ConcurrentLoansLoanLimit {

    @Autowired
    private LoansService loansService;

    @Autowired
    private BooksRepository booksRepository;

    @Autowired
    private MembersRepository membersRepository;

    @Autowired
    private MembershipsRepository membershipsRepository;

    @Autowired
    private LoansRepository loansRepository;

    private MembersEntity member;
    private static final List<LoanStatus> OPEN_STATUSES = List.of(LoanStatus.ACTIVE, LoanStatus.DELAYED);

    @Test
    void concurrentCheckoutExceedingMemberLoanLimit() throws Exception {
        member = createMember();

        List<BooksEntity> books = new ArrayList<>();

        for (int i = 1; i <= 6; i++) {
            books.add(createBook("Concurrent Book " + i));
        }

        for (int i = 0; i < 2; i++) {
            loansService.checkOut(member.getMemberId(), books.get(i).getBookId());
        }

        assertEquals(2, loansRepository.countByMember_MemberIdAndLoanStatusIn(member.getMemberId(), OPEN_STATUSES));

        ExecutorService executor = Executors.newFixedThreadPool(2);

        CountDownLatch ready = new CountDownLatch(2);
        CountDownLatch start = new CountDownLatch(1);

        try {
            Callable<Boolean> firstRequest = createCheckoutTask(books.get(4).getBookId(), ready, start);
            Callable<Boolean> secondRequest = createCheckoutTask(books.get(5).getBookId(), ready, start);

            Future<Boolean> firstResult = executor.submit(firstRequest);
            Future<Boolean> secondResult = executor.submit(secondRequest);

            assertTrue(ready.await(10, TimeUnit.SECONDS));

            start.countDown();

            boolean firstSucceeded = firstResult.get(15, TimeUnit.SECONDS);
            boolean secondSucceeded = secondResult.get(15, TimeUnit.SECONDS);

            assertNotEquals(firstSucceeded, secondSucceeded);
            assertEquals(3, loansRepository.countByMember_MemberIdAndLoanStatusIn(member.getMemberId(), OPEN_STATUSES));
        } finally {
            start.countDown();
            executor.shutdownNow();
        }
    }

    private Callable<Boolean> createCheckoutTask(
            Long bookId,
            CountDownLatch ready,
            CountDownLatch start
    ) {
        return () -> {
            ready.countDown();

            if (!start.await(10, TimeUnit.SECONDS)) {
                throw new IllegalStateException("Checkout start timed out");
            }

            try {
                loansService.checkOut(member.getMemberId(), bookId);
                return true;
            } catch (LoanLimitReachedException e) {
                return false;
            }
        };
    }

    private MembersEntity createMember() {
        MembershipsEntity membership = membershipsRepository.findById(MembershipTypes.BRONZE).orElseThrow();

        MembersEntity newMember = new MembersEntity();

        newMember.setName("Concurrent");
        newMember.setSurname("Test");
        newMember.setPhoneNumber("+994501234567");
        newMember.setMembership(membership);
        newMember.setMembershipStatus(MembershipStatus.ACTIVE);
        newMember.setSubscriptionDate(LocalDate.now());
        newMember.setLateReturns(0);

        return membersRepository.saveAndFlush(newMember);
    }

    private BooksEntity createBook(String title) {
        BooksEntity book = new BooksEntity();

        book.setTitle(title);
        book.setAuthor("Test Author");
        book.setEdition(1);
        book.setAvailableCopies(1);

        return booksRepository.saveAndFlush(book);
    }
}