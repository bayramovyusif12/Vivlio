package vivlio.repository;

import jakarta.persistence.LockModeType;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;
import org.springframework.data.jpa.repository.*;
import org.springframework.data.repository.query.Param;
import vivlio.model.entities.LoansEntity;
import vivlio.model.enums.LoanStatus;

import java.time.LocalDate;
import java.util.Collection;
import java.util.List;
import java.util.Optional;

public interface LoansRepository extends JpaRepository<LoansEntity, Long> {

    boolean existsByBook_BookId(Long id);

    boolean existsByMember_MemberId(Long id);

    boolean existsByMember_MemberIdAndLoanStatus(Long id, LoanStatus loanStatus);

    boolean existsByMember_MemberIdAndLoanStatusIn(Long id, Collection<LoanStatus> statuses);

    int countByMember_MemberIdAndLoanStatusIn(Long memberId, Collection<LoanStatus> statuses);

    long countByBook_BookIdAndLoanStatus(Long bookId, LoanStatus loanStatus);

    List<LoansEntity> findByMember_MemberIdAndLoanStatusIn(Long memberId, Collection<LoanStatus> statuses);

    Page<LoansEntity> findByBook_BookIdAndLoanStatusIn(Long bookId, Collection<LoanStatus> statuses, Pageable pageable);

    LoansEntity findByMember_MemberIdAndBook_BookIdAndLoanStatusIn(Long memberMemberId, Long bookBookId, Collection<LoanStatus> statuses);

    @Lock(LockModeType.PESSIMISTIC_WRITE)
    @Query("select l from LoansEntity l where l.member.memberId = :memberId and l.book.bookId = :bookId and l.loanStatus in :statuses")
    Optional<LoansEntity> findByMember_MemberIdAndBook_BookIdAndLoanStatusInForUpdate(
            @Param("memberId") Long memberId, @Param("bookId") Long bookId, @Param("statuses") Collection<LoanStatus> statuses);

    @Modifying
    @Query("update LoansEntity l set l.loanStatus = :toStatus where l.loanStatus = :fromStatus and l.dueDate < :today")
    void markDelayed(@Param("fromStatus") LoanStatus fromStatus, @Param("toStatus") LoanStatus toStatus, @Param("today") LocalDate today);
}