package vivlio.repository;

import jakarta.persistence.LockModeType;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Lock;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;
import vivlio.model.entities.FinesEntity;
import vivlio.model.enums.FineStatus;

import java.util.List;
import java.util.Optional;

public interface FinesRepository extends JpaRepository<FinesEntity, Long> {

    List<FinesEntity> findByMember_MemberIdAndFineStatus(Long memberId, FineStatus fineStatus);

    @Lock(LockModeType.PESSIMISTIC_WRITE)
    Optional<FinesEntity> findByLoan_LoanId(Long loanId);

    @Lock(LockModeType.PESSIMISTIC_WRITE)
    @Query("select f from FinesEntity f where f.fineId = :id")
    Optional<FinesEntity> findByIdForUpdate(@Param("id") Long id);
}