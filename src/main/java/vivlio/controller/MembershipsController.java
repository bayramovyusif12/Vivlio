package vivlio.controller;

import jakarta.validation.Valid;
import lombok.RequiredArgsConstructor;
import org.springframework.validation.annotation.Validated;
import org.springframework.web.bind.annotation.*;
import vivlio.model.enums.MembershipTypes;
import vivlio.model.requests.MembershipPatchRequest;
import vivlio.model.responses.MembershipResponse;
import vivlio.service.MembershipsService;

import java.util.List;

@RestController
@RequestMapping("api/memberships")
@RequiredArgsConstructor
@Validated
public class MembershipsController {

    private final MembershipsService membershipsService;

    @GetMapping
    public List<MembershipResponse> getMemberships() {
        return membershipsService.getMemberships();
    }

    @PatchMapping("/{type}")
    public MembershipResponse patchMembership(@PathVariable MembershipTypes type, @Valid @RequestBody MembershipPatchRequest request) {
        return membershipsService.patchMembership(type, request);
    }
}