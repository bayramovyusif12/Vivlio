package vivlio.repository;

import org.springframework.data.jpa.repository.JpaRepository;
import vivlio.model.entities.MembershipsEntity;
import vivlio.model.enums.MembershipTypes;

public interface MembershipsRepository extends JpaRepository<MembershipsEntity, MembershipTypes> {
}
