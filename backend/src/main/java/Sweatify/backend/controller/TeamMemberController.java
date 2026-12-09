package Sweatify.backend.controller;

import java.util.List;
import org.bson.types.ObjectId;
import org.springframework.http.HttpStatus;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;
import org.springframework.web.server.ResponseStatusException;
import Sweatify.backend.model.Community;
import Sweatify.backend.model.CommunityMember;
import Sweatify.backend.model.User;
import Sweatify.backend.model.enums.MemberRole;
import Sweatify.backend.repository.CommunityMemberRepository;
import Sweatify.backend.repository.CommunityRepository;
import Sweatify.backend.repository.UserRepository;

@RestController
@RequestMapping("/api/team-members")
public class TeamMemberController {

    private final CommunityMemberRepository communityMemberRepository;
    private final CommunityRepository communityRepository;
    private final UserRepository userRepository;

    public TeamMemberController(CommunityMemberRepository communityMemberRepository,
                                CommunityRepository communityRepository,
                                UserRepository userRepository) {
        this.communityMemberRepository = communityMemberRepository;
        this.communityRepository = communityRepository;
        this.userRepository = userRepository;
    }

    @GetMapping
    public List<TeamMember> getTeamMembers() {
        return communityMemberRepository.findByRole(MemberRole.ORGANIZER).stream()
                .map(this::toTeamMember)
                .toList();
    }

    private TeamMember toTeamMember(CommunityMember member) {
        User user = userRepository.findById(member.getUserId())
                .orElseThrow(() -> new ResponseStatusException(HttpStatus.NOT_FOUND,
                        "Organizer user not found: " + member.getUserId()));
        Community community = communityRepository.findById(member.getCommunityId())
                .orElseThrow(() -> new ResponseStatusException(HttpStatus.NOT_FOUND,
                        "Organizer community not found: " + member.getCommunityId()));
        return new TeamMember(member.getUserId(), member.getCommunityId(), community.getName(),
                user.getFirstName(), user.getLastName(), user.getEmail(), member.getRole());
    }

    public record TeamMember(ObjectId userId, ObjectId communityId, String communityName,
                             String firstName, String lastName, String email, MemberRole role) {}
}
