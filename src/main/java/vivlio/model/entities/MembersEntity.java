package vivlio.model.entities;

import jakarta.persistence.*;
import lombok.AllArgsConstructor;
import lombok.Getter;
import lombok.NoArgsConstructor;
import lombok.Setter;
import vivlio.model.enums.MembershipStatus;

import java.time.LocalDate;

@Entity
@Table(name = "members")
@Getter
@Setter
@AllArgsConstructor
@NoArgsConstructor
public class MembersEntity {
    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long memberId;

    private String name;
    private String surname;
    private String phoneNumber;
    private String emailAddress;
    private LocalDate subscriptionDate;
    private Integer lateReturns = 0;

    @Enumerated(EnumType.STRING)
    private MembershipStatus membershipStatus;

    @ManyToOne(fetch = FetchType.LAZY)
    @JoinColumn(name = "membership_type")
    private MembershipsEntity membership;
}