package Sweatify.backend.service;

import java.time.Instant;
import java.util.List;
import org.bson.types.ObjectId;
import org.springframework.dao.DuplicateKeyException;
import org.springframework.http.HttpStatus;
import org.springframework.stereotype.Service;
import org.springframework.web.server.ResponseStatusException;
import Sweatify.backend.model.Community;
import Sweatify.backend.model.CommunityMember;
import Sweatify.backend.model.enums.MemberRole;
import Sweatify.backend.repository.CommunityMemberRepository;
import Sweatify.backend.repository.CommunityRepository;
import Sweatify.backend.repository.UserRepository;
import Sweatify.backend.dto.CommunityResponse;

@Service
public class CommunityMemberService {

    private final CommunityMemberRepository communityMemberRepository;
    private final CommunityRepository communityRepository;
    private final UserRepository userRepository;

    public CommunityMemberService(CommunityMemberRepository communityMemberRepository,
                                  CommunityRepository communityRepository,
                                  UserRepository userRepository) {
        this.communityMemberRepository = communityMemberRepository;
        this.communityRepository = communityRepository;
        this.userRepository = userRepository;
    }

    /** Members of a community, earliest joiners first. */
    public List<CommunityMember> findByCommunityId(ObjectId communityId) {
        if (!communityRepository.existsById(communityId)) {
            throw new ResponseStatusException(HttpStatus.NOT_FOUND, "Community not found: " + communityId);
        }
        return communityMemberRepository.findByCommunityIdOrderByJoinedAtAsc(communityId);
    }

    /** Every community membership of one user. */
    public List<CommunityMember> findByUserId(ObjectId userId) {
        return communityMemberRepository.findByUserId(userId);
    }

    public List<CommunityResponse> findCommunitiesOfUser(ObjectId userId) {

        List<ObjectId> communityIds = communityMemberRepository
                .findByUserId(userId)
                .stream()
                .map(CommunityMember::getCommunityId)
                .distinct()
                .toList();

        return communityRepository.findAllById(communityIds)
                .stream()
                .map(community -> new CommunityResponse(
                        community.getId(),
                        community.getSportId(),
                        community.getCreatorId(),
                        community.getName(),
                        community.getCity(),
                        community.getSkillLevel(),
                        community.getScheduleTag(),
                        community.getDescription(),
                        community.getIconUrl(),

                        // Actual number of members from MongoDB
                        communityMemberRepository.countByCommunityId(
                                community.getId()
                        ),

                        // This user is a member because these
                        // communities came from their memberships.
                        true,

                        community.getCreatedAt(),
                        community.getUpdatedAt()
                ))
                .toList();
    }

    public CommunityMember findMembership(ObjectId communityId, ObjectId userId) {
        return communityMemberRepository.findByUserId(userId).stream()
                .filter(m -> communityId.equals(m.getCommunityId()))
                .findFirst()
                .orElseThrow(() -> new ResponseStatusException(HttpStatus.NOT_FOUND,
                        "User " + userId + " is not a member of community " + communityId));
    }

    /** Adds a user to a community as a regular MEMBER. */
    public CommunityMember join(ObjectId communityId, ObjectId userId) {
        if (!communityRepository.existsById(communityId)) {
            throw new ResponseStatusException(HttpStatus.NOT_FOUND, "Community not found: " + communityId);
        }
        if (!userRepository.existsById(userId)) {
            throw new ResponseStatusException(HttpStatus.NOT_FOUND, "User not found: " + userId);
        }
        if (communityMemberRepository.existsByCommunityIdAndUserId(communityId, userId)) {
            throw new ResponseStatusException(HttpStatus.CONFLICT, "User is already a member of this community");
        }
        CommunityMember member = new CommunityMember();
        member.setCommunityId(communityId);
        member.setUserId(userId);
        member.setRole(MemberRole.MEMBER);
        member.setAgreementAt(Instant.now());
        try {
            return communityMemberRepository.save(member);
        } catch (DuplicateKeyException e) {
            throw new ResponseStatusException(HttpStatus.CONFLICT, "User is already a member of this community");
        }
    }

    public CommunityMember updateRole(ObjectId communityId, ObjectId userId, MemberRole role) {
        if (role == null) {
            throw new ResponseStatusException(HttpStatus.BAD_REQUEST, "role is required");
        }
        CommunityMember member = findMembership(communityId, userId);
        member.setRole(role);
        return communityMemberRepository.save(member);
    }

    public void leave(ObjectId communityId, ObjectId userId) {
        CommunityMember member = findMembership(communityId, userId);
        communityMemberRepository.delete(member);
    }
}
