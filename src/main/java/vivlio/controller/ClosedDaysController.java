package vivlio.controller;

import jakarta.validation.Valid;
import lombok.RequiredArgsConstructor;
import org.springframework.format.annotation.DateTimeFormat;
import org.springframework.validation.annotation.Validated;
import org.springframework.web.bind.annotation.*;
import vivlio.model.requests.ClosedDaysPostRequest;
import vivlio.model.responses.ClosedDaysResponse;
import vivlio.service.ClosedDaysService;

import java.time.LocalDate;

@RestController
@RequestMapping("api/closed-days")
@RequiredArgsConstructor
@Validated
public class ClosedDaysController {

    private final ClosedDaysService service;

    @PostMapping
    public ClosedDaysResponse postDay(@Valid @RequestBody ClosedDaysPostRequest request) {
        return service.postDay(request);
    }

    @DeleteMapping("/{day}")
    public void deleteDay(@PathVariable @DateTimeFormat(iso = DateTimeFormat.ISO.DATE) LocalDate day) {
        service.deleteDay(day);
    }
}