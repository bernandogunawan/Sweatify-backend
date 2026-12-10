package Sweatify.backend.controller;

import java.util.List;
import java.util.Map;
import org.bson.types.ObjectId;
import org.springframework.http.HttpStatus;
import org.springframework.security.core.annotation.AuthenticationPrincipal;
import org.springframework.security.oauth2.jwt.Jwt;
import org.springframework.web.bind.annotation.DeleteMapping;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PatchMapping;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RequestParam;
import org.springframework.web.bind.annotation.ResponseStatus;
import org.springframework.web.bind.annotation.RestController;
import org.springframework.web.server.ResponseStatusException;
import Sweatify.backend.model.Community;
import Sweatify.backend.model.CommunityMember;
import Sweatify.backend.model.enums.MemberRole;
import Sweatify.backend.service.CommunityMemberService;
import Sweatify.backend.dto.CommunityResponse;

@RestController
@RequestMapping("/api")
public class CommunityMemberController {

    private final CommunityMemberService communityMemberService;

    public CommunityMemberController(CommunityMemberService communityMemberService) {
        this.communityMemberService = communityMemberService;
    }

    // GET /api/communities/{communityId}/members
    @GetMapping("/communities/{communityId}/members")
    public List<CommunityMember> getMembers(@PathVariable("communityId") ObjectId communityId) {
        return communityMemberService.findByCommunityId(communityId);
    }

    // GET /api/users/{userId}/memberships   (membership records: role, joinedAt, ...)
    @GetMapping("/users/{userId}/memberships")
    public List<CommunityMember> getMemberships(@PathVariable("userId") ObjectId userId) {
        return communityMemberService.findByUserId(userId);
    }

    // GET /api/users/{userId}/communities   (the communities themselves, for profile cards)
    // Stand-in for GET /users/me/communities until login exists.
    @GetMapping("/users/{userId}/communities")
    public List<CommunityResponse> getCommunitiesOfUser(
            @PathVariable("userId") ObjectId userId) {

        return communityMemberService.findCommunitiesOfUser(userId);
    }

    @GetMapping("/users/me/communities")
    public List<CommunityResponse> getMyCommunities(
            @AuthenticationPrincipal Jwt jwt) {

        return communityMemberService.findCommunitiesOfUser(
                new ObjectId(jwt.getSubject())
        );
    }

    // POST /api/communities/{communityId}/members?userId=...
    // or POST /api/communities/{communityId}/members with JSON body {"userId": "..."}
    @PostMapping("/communities/{communityId}/members")
    @ResponseStatus(HttpStatus.CREATED)
    public CommunityMember join(@PathVariable("communityId") ObjectId communityId,
                                @RequestParam(name = "userId", required = false) ObjectId userId,
                                @RequestBody(required = false) Map<String, String> body) {
        if (userId == null) {
            userId = userIdFromBody(body);
        }
        return communityMemberService.join(communityId, userId);
    }

    // PATCH /api/communities/{communityId}/members/{userId}/role?role=ORGANIZER
    @PatchMapping("/communities/{communityId}/members/{userId}/role")
    public CommunityMember updateRole(@PathVariable("communityId") ObjectId communityId,
                                      @PathVariable("userId") ObjectId userId,
                                      @RequestParam("role") MemberRole role) {
        return communityMemberService.updateRole(communityId, userId, role);
    }

    // DELETE /api/communities/{communityId}/members/{userId}   (leave)
    @DeleteMapping("/communities/{communityId}/members/{userId}")
    @ResponseStatus(HttpStatus.NO_CONTENT)
    public void leave(@PathVariable("communityId") ObjectId communityId,
                      @PathVariable("userId") ObjectId userId) {
        communityMemberService.leave(communityId, userId);
    }

    @DeleteMapping("/communities/{communityId}/members/me")
    @ResponseStatus(HttpStatus.NO_CONTENT)
    public void leaveCurrentUser(@PathVariable("communityId") ObjectId communityId,
                                 @AuthenticationPrincipal Jwt jwt) {
        communityMemberService.leave(communityId, new ObjectId(jwt.getSubject()));
    }

    private ObjectId userIdFromBody(Map<String, String> body) {
        String value = body == null ? null : body.get("userId");
        if (value == null || !ObjectId.isValid(value)) {
            throw new ResponseStatusException(HttpStatus.BAD_REQUEST, "A valid userId is required");
        }
        return new ObjectId(value);
    }
}
