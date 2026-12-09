package vivlio.service;

import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;
import vivlio.exception.customs.fine.FineAlreadyPaidException;
import vivlio.exception.customs.fine.FineNotFoundException;
import vivlio.model.entities.FinesEntity;
import vivlio.model.entities.LoansEntity;
import vivlio.model.enums.FineStatus;
import vivlio.model.responses.FineResponse;
import vivlio.repository.FinesRepository;

import java.math.BigDecimal;
import java.time.Instant;
import java.util.List;
import java.util.Optional;

@Service
@RequiredArgsConstructor
public class FinesService {

    private final FinesRepository finesRepository;
    private final MembersService membersService;

    @Transactional(readOnly = true)
    public List<FineResponse> getUnpaidMemberFines(Long memberId) {
        membersService.findMemberByIdOrThrow(memberId);
        return finesRepository.findByMember_MemberIdAndFineStatus(memberId, FineStatus.UNPAID).stream().map(this::toResponse).toList();
    }

    @Transactional
    public FineResponse payFine(Long fineId) {
        FinesEntity fine = findFineOrThrowForUpdate(fineId);

        if (fine.getFineStatus() == FineStatus.PAID) {
            throw new FineAlreadyPaidException(fineId);
        }
        fine.setFineStatus(FineStatus.PAID);
        fine.setPaidAt(Instant.now());
        return toResponse(finesRepository.save(fine));
    }

    @Transactional
    public BigDecimal createFine(LoansEntity loan, int lateDays) {
        if (lateDays <= 0) {
            return BigDecimal.ZERO;
        }

        FinesEntity fine = finesRepository.findByLoan_LoanId(loan.getLoanId()).orElseGet(() -> newFine(loan));

        if (fine.getFineStatus() == FineStatus.PAID) {
            return fine.getAmount();
        }

        fine.setLateDays(lateDays);
        fine.setAmount(fine.getDailyFine().multiply(BigDecimal.valueOf(lateDays)));
        finesRepository.save(fine);
        return fine.getAmount();
    }

    FinesEntity findFineOrThrowForUpdate(Long id) {
        Optional<FinesEntity> optional = finesRepository.findByIdForUpdate(id);

        if (optional.isEmpty()) {
            throw new FineNotFoundException(id);
        }
        return optional.get();
    }

    private FinesEntity newFine(LoansEntity loan) {
        FinesEntity fine = new FinesEntity();
        fine.setLoan(loan);
        fine.setMember(loan.getMember());
        fine.setDailyFine(loan.getMember().getMembership().getDailyFine());
        fine.setFineStatus(FineStatus.UNPAID);
        fine.setCreatedAt(Instant.now());
        return fine;
    }

    private FineResponse toResponse(FinesEntity finesEntity) {
        return new FineResponse(finesEntity.getFineId(), finesEntity.getLoan().getLoanId(),
                finesEntity.getMember().getMemberId(), finesEntity.getLateDays(), finesEntity.getAmount(),
                finesEntity.getFineStatus(), finesEntity.getDailyFine(), finesEntity.getCreatedAt(), finesEntity.getPaidAt());
    }
}