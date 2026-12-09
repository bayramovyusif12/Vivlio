package vivlio.service;

import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.InjectMocks;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;
import vivlio.exception.customs.closedDays.ClosedDayAlreadyExistsException;
import vivlio.exception.customs.closedDays.ClosedDayNotFoundException;
import vivlio.model.entities.ClosedDaysEntity;
import vivlio.model.requests.ClosedDaysPostRequest;
import vivlio.model.responses.ClosedDaysResponse;
import vivlio.repository.ClosedDaysRepository;

import java.time.LocalDate;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertThrows;
import static org.mockito.ArgumentMatchers.any;
import static org.mockito.Mockito.*;

@ExtendWith(MockitoExtension.class)
public class ClosedDaysServiceTest {

    @Mock
    private ClosedDaysRepository closedDaysRepository;

    @InjectMocks
    private ClosedDaysService closedDaysService;

    private ClosedDaysEntity existingClosedDay;
    private ClosedDaysPostRequest closedDaysPostRequest;

    private final LocalDate day = LocalDate.of(2026, 1, 1);

    @BeforeEach
    void setUp() {
        existingClosedDay = new ClosedDaysEntity(day, "DayName");
        closedDaysPostRequest = new ClosedDaysPostRequest(day, "DayName");
    }

    @Test
    void postDay() {
        when(closedDaysRepository.existsById(day)).thenReturn(false);
        when(closedDaysRepository.save(any(ClosedDaysEntity.class))).thenReturn(existingClosedDay);

        ClosedDaysResponse response = closedDaysService.postDay(closedDaysPostRequest);

        assertEquals(day, response.getDay());
        assertEquals("DayName", response.getName());
        verify(closedDaysRepository).existsById(day);
        verify(closedDaysRepository).save(any(ClosedDaysEntity.class));
    }

    @Test
    void postDayWhenConflict() {
        when(closedDaysRepository.existsById(day)).thenReturn(true);
        assertThrows(ClosedDayAlreadyExistsException.class, () -> closedDaysService.postDay(closedDaysPostRequest));
    }

    @Test
    void deleteDay() {
        when(closedDaysRepository.existsById(day)).thenReturn(true);
        closedDaysService.deleteDay(day);
        verify(closedDaysRepository).deleteById(day);
    }

    @Test
    void deleteDayWhenNotFound() {
        when(closedDaysRepository.existsById(day)).thenReturn(false);
        assertThrows(ClosedDayNotFoundException.class, () -> closedDaysService.deleteDay(day));
        verify(closedDaysRepository, never()).deleteById(any());
    }
}