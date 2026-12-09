package vivlio.service;

import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;
import vivlio.exception.customs.closedDays.ClosedDayAlreadyExistsException;
import vivlio.exception.customs.closedDays.ClosedDayNotFoundException;
import vivlio.model.entities.ClosedDaysEntity;
import vivlio.model.requests.ClosedDaysPostRequest;
import vivlio.model.responses.ClosedDaysResponse;
import vivlio.repository.ClosedDaysRepository;

import java.time.LocalDate;

@Service
@RequiredArgsConstructor
public class ClosedDaysService {

    private final ClosedDaysRepository closedDaysRepository;

    @Transactional
    public ClosedDaysResponse postDay(ClosedDaysPostRequest request) {
        if (closedDaysRepository.existsById(request.getDay())) {
            throw new ClosedDayAlreadyExistsException(request.getDay());
        }

        ClosedDaysEntity day = new ClosedDaysEntity();
        day.setDay(request.getDay());
        day.setName(request.getName());

        closedDaysRepository.save(day);
        return new ClosedDaysResponse(day.getDay(), day.getName());
    }

    @Transactional
    public void deleteDay(LocalDate day) {
        if (!closedDaysRepository.existsById(day)) {
            throw new ClosedDayNotFoundException(day);
        }
        closedDaysRepository.deleteById(day);
    }
}