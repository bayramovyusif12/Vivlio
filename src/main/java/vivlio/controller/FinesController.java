package vivlio.controller;

import jakarta.validation.constraints.Positive;
import lombok.RequiredArgsConstructor;
import org.springframework.validation.annotation.Validated;
import org.springframework.web.bind.annotation.*;
import vivlio.model.responses.FineResponse;
import vivlio.service.FinesService;

import java.util.List;

@RestController
@RequestMapping("api/fines")
@RequiredArgsConstructor
@Validated
public class FinesController {

    private final FinesService finesService;

    @GetMapping("/member/{memberId}")
    public List<FineResponse> getUnpaidMemberFines(@PathVariable @Positive(message = "{validation.id.positive}") Long memberId){
        return finesService.getUnpaidMemberFines(memberId);
    }

    @PatchMapping("/pay/{fineId}")
    public FineResponse payFine(@PathVariable @Positive(message = "{validation.id.positive}") Long fineId){
        return finesService.payFine(fineId);
    }
}