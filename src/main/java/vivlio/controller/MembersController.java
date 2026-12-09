package vivlio.controller;

import jakarta.validation.Valid;
import jakarta.validation.constraints.Pattern;
import jakarta.validation.constraints.Positive;
import lombok.RequiredArgsConstructor;
import org.springframework.validation.annotation.Validated;
import org.springframework.web.bind.annotation.*;
import vivlio.model.enums.MembershipTypes;
import vivlio.model.requests.MemberPostRequest;
import vivlio.model.requests.MemberPatchRequest;
import vivlio.model.responses.MemberResponse;
import vivlio.service.MembersService;

@RestController
@RequestMapping("api/members")
@RequiredArgsConstructor
@Validated
public class MembersController {

    private final MembersService membersService;

    @GetMapping("/{id}")
    public MemberResponse getMemberById(@PathVariable @Positive(message = "{validation.id.positive}") Long id) {
        return membersService.getMemberById(id);
    }

    @GetMapping("/phone/{phoneNumber}")
    public MemberResponse getMemberByPhone(
            @PathVariable @Pattern(regexp = "^\\+[1-9][0-9]{8,15}$", message = "{validation.member.phone.invalid}") String phoneNumber) {
        return membersService.getMemberByPhone(phoneNumber);
    }

    @PostMapping()
    public MemberResponse postMember(@Valid @RequestBody MemberPostRequest memberPostRequest) {
        return membersService.postMember(memberPostRequest);
    }

    @PatchMapping("/{id}")
    public MemberResponse patchMember(@PathVariable @Positive(message = "{validation.id.positive}") Long id, @Valid @RequestBody MemberPatchRequest patchRequest) {
        return membersService.patchMember(id, patchRequest);
    }

    @PatchMapping("/{id}/renew")
    public MemberResponse renewSubscription(@PathVariable @Positive(message = "{validation.id.positive}") Long id, @RequestParam MembershipTypes membershipType) {
        return membersService.renewSubscription(id, membershipType);
    }

    @DeleteMapping("/{id}")
    public void deleteMember(@PathVariable @Positive(message = "{validation.id.positive}") Long id) {
        membersService.deleteMember(id);
    }
}