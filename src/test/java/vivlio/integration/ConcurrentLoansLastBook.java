package vivlio.integration;

import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.context.SpringBootTest;
import vivlio.exception.customs.book.BookNotAvailableException;
import vivlio.model.entities.BooksEntity;
import vivlio.model.entities.MembersEntity;
import vivlio.model.entities.MembershipsEntity;
import vivlio.model.enums.LoanStatus;
import vivlio.model.enums.MembershipStatus;
import vivlio.model.enums.MembershipTypes;
import vivlio.repository.BooksRepository;
import vivlio.repository.LoansRepository;
import vivlio.repository.MembersRepository;
import vivlio.service.LoansService;

import java.math.BigDecimal;
import java.time.LocalDate;
import java.util.concurrent.*;

import static org.junit.jupiter.api.Assertions.*;

@SpringBootTest
public class ConcurrentLoansLastBook {

    @Autowired
    private LoansService loansService;

    @Autowired
    private BooksRepository booksRepository;

    @Autowired
    private MembersRepository membersRepository;

    @Autowired
    private LoansRepository loansRepository;

    @Test
    void concurrentCheckoutOfLastAvailableCopy() throws Exception {
        MembershipsEntity membership = new MembershipsEntity();
        membership.setMembershipType(MembershipTypes.BRONZE);
        membership.setLoanLimit(3);
        membership.setLoanPeriodDays(14);
        membership.setDailyFine(new BigDecimal("1.00"));
        membership.setYearlyFee(new BigDecimal("20.00"));

        MembersEntity member1 = new MembersEntity();
        member1.setName("NAME");
        member1.setSurname("SURNAME");
        member1.setPhoneNumber("0123456");
        member1.setMembership(membership);
        member1.setMembershipStatus(MembershipStatus.ACTIVE);
        member1.setSubscriptionDate(LocalDate.of(2026, 11, 10));
        MembersEntity savedMember1 = membersRepository.saveAndFlush(member1);

        MembersEntity member2 = new MembersEntity();
        member2.setName("NAME");
        member2.setSurname("SURNAME");
        member2.setPhoneNumber("01234567");
        member2.setMembership(membership);
        member2.setMembershipStatus(MembershipStatus.ACTIVE);
        member2.setSubscriptionDate(LocalDate.of(2026, 11, 10));
        MembersEntity savedMember2 = membersRepository.saveAndFlush(member2);

        BooksEntity book = new BooksEntity();
        book.setTitle("TITLE");
        book.setAuthor("AUTHOR");
        book.setEdition(1);
        book.setLanguage("lang");
        book.setAvailableCopies(1);
        BooksEntity savedBook = booksRepository.saveAndFlush(book);

        CountDownLatch ready = new CountDownLatch(2);
        CountDownLatch start = new CountDownLatch(1);

        ExecutorService executor = Executors.newFixedThreadPool(2);

        Callable<Boolean> checkout1 = () -> {
            ready.countDown();
            start.await();

            try {
                loansService.checkOut(savedMember1.getMemberId(), savedBook.getBookId());
                return true;
            } catch (BookNotAvailableException e) {
                return false;
            }
        };

        Callable<Boolean> checkout2 = () -> {
            ready.countDown();
            start.await();

            try {
                loansService.checkOut(savedMember2.getMemberId(), savedBook.getBookId());
                return true;
            } catch (BookNotAvailableException e) {
                return false;
            }
        };

        try {
            Future<Boolean> result1 = executor.submit(checkout1);
            Future<Boolean> result2 = executor.submit(checkout2);

            assertTrue(ready.await(5, TimeUnit.SECONDS));
            start.countDown();

            boolean first = result1.get(10, TimeUnit.SECONDS);
            boolean second = result2.get(10, TimeUnit.SECONDS);

            assertNotEquals(first, second);

            long activeLoans = loansRepository.countByBook_BookIdAndLoanStatus(book.getBookId(), LoanStatus.ACTIVE);

            assertEquals(1, activeLoans);

            BooksEntity updatedBook = booksRepository.findById(book.getBookId()).orElseThrow();

            assertEquals(0, updatedBook.getAvailableCopies());
        } finally {
            executor.shutdownNow();
        }
    }
}