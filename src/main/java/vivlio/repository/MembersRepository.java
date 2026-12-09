package vivlio.repository;

import jakarta.persistence.LockModeType;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Lock;
import org.springframework.data.jpa.repository.Modifying;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;
import org.springframework.stereotype.Repository;
import vivlio.model.entities.MembersEntity;
import vivlio.model.enums.MembershipStatus;
import vivlio.model.enums.MembershipTypes;

import java.time.LocalDate;
import java.util.Collection;
import java.util.Optional;

@Repository
public interface MembersRepository extends JpaRepository<MembersEntity, Long> {

    boolean existsByEmailAddress(String emailAddress);

    boolean existsByPhoneNumber(String phoneNumber);

    boolean existsByPhoneNumberAndMemberIdNot(String phoneNumber, Long memberId);

    boolean existsByEmailAddressAndMemberIdNot(String emailAddress, Long memberId);

    boolean existsByMembership_MembershipType(MembershipTypes type);

    Optional<MembersEntity> findByPhoneNumber(String phoneNumber);

    @Lock(LockModeType.PESSIMISTIC_WRITE)
    @Query("select m from MembersEntity m where m.memberId =:id")
    Optional<MembersEntity> findByIdForUpdate(@Param("id") Long id);

    @Modifying
    @Query("update MembersEntity m set m.membershipStatus = :toStatus where m.membershipStatus in :fromStatuses and m.subscriptionDate <= :endDate")
    void expireSubscriptions(@Param("fromStatuses") Collection<MembershipStatus> fromStatuses,
                             @Param("toStatus") MembershipStatus toStatus, @Param("endDate") LocalDate endDate);
}