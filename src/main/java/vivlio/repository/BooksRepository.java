package vivlio.repository;

import jakarta.persistence.LockModeType;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Lock;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;
import vivlio.model.entities.BooksEntity;

import java.util.Optional;

public interface BooksRepository extends JpaRepository<BooksEntity, Long> {

    boolean existsByTitleIgnoreCaseAndAuthorIgnoreCaseAndEdition(String title, String author, Integer edition);

    boolean existsByTitleIgnoreCaseAndAuthorIgnoreCaseAndEditionAndBookIdNot(String title, String author, Integer edition, Long bookId);

    Page<BooksEntity> findByTitleContainingIgnoreCaseAndAuthorContainingIgnoreCase(String title, String author, Pageable pageable);

    @Lock(LockModeType.PESSIMISTIC_WRITE)
    @Query("select b from BooksEntity b where b.bookId =:id")
    Optional<BooksEntity> findByIdForUpdate(@Param("id") Long id);
}