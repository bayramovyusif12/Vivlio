package vivlio.model.entities;

import jakarta.persistence.Entity;
import jakarta.persistence.Id;
import jakarta.persistence.Table;
import lombok.AllArgsConstructor;
import lombok.Getter;
import lombok.NoArgsConstructor;
import lombok.Setter;

import java.time.LocalDate;

@Entity
@Table(name = "closed_days")
@Getter
@Setter
@AllArgsConstructor
@NoArgsConstructor
public class ClosedDaysEntity {

    @Id
    private LocalDate day;

    private String name;
}