package vivlio.repository;

import org.springframework.data.jpa.repository.JpaRepository;
import vivlio.model.entities.ClosedDaysEntity;

import java.time.LocalDate;

public interface ClosedDaysRepository extends JpaRepository<ClosedDaysEntity, LocalDate> {

    long countByDayBetween(LocalDate from, LocalDate to);
}