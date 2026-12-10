package Sweatify.backend.service;

import java.time.Instant;
import java.util.List;
import java.util.LinkedHashMap;
import java.util.Map;
import java.util.Optional;
import org.bson.types.ObjectId;
import org.springframework.http.HttpStatus;
import org.springframework.stereotype.Service;
import org.springframework.web.server.ResponseStatusException;
import Sweatify.backend.model.Community;
import Sweatify.backend.model.CommunityMember;
import Sweatify.backend.model.Sport;
import Sweatify.backend.model.enums.MemberRole;
import Sweatify.backend.repository.CommunityMemberRepository;
import Sweatify.backend.repository.CommunityRepository;
import Sweatify.backend.repository.SportRepository;
import Sweatify.backend.repository.UserRepository;
import Sweatify.backend.dto.CommunityResponse;

@Service
public class CommunityService {

    private final CommunityRepository communityRepository;
    private final CommunityMemberRepository communityMemberRepository;
    private final SportRepository sportRepository;
    private final UserRepository userRepository;

    public CommunityService(CommunityRepository communityRepository,
                            CommunityMemberRepository communityMemberRepository,
                            SportRepository sportRepository,
                            UserRepository userRepository) {
        this.communityRepository = communityRepository;
        this.communityMemberRepository = communityMemberRepository;
        this.sportRepository = sportRepository;
        this.userRepository = userRepository;
    }

    public List<Community> findAll() {
        return communityRepository.findAll();
    }

    public Map<String, Long> stats() {
        Map<String, Long> result = new LinkedHashMap<>();
        result.put("totalCommunities", communityRepository.count());
        result.put("totalMembers", communityMemberRepository.count());
        result.put("totalOrganizers", communityMemberRepository.countByRole(MemberRole.ORGANIZER));
        return result;
    }

    public Community findById(ObjectId id) {
        return communityRepository.findById(id)
                .orElseThrow(() -> new ResponseStatusException(HttpStatus.NOT_FOUND, "Community not found: " + id));
    }

    /**
     * Filters communities by sport and/or city. Both parameters are optional.
     * "sport" can be a sport id or a sport name such as "Futsal" (case-insensitive).
     * An unknown sport name gives an empty list.
     */
    public List<Community> search(String sport, String city) {
        ObjectId sportId = null;
        if (sport != null && !sport.isBlank()) {
            if (ObjectId.isValid(sport)) {
                sportId = new ObjectId(sport);
            } else {
                Optional<Sport> found = sportRepository.findByNameIgnoreCase(sport);
                if (found.isEmpty()) {
                    return List.of();
                }
                sportId = found.get().getId();
            }
        }

        boolean hasCity = city != null && !city.isBlank();
        if (sportId != null && hasCity) {
            return communityRepository.findBySportIdAndCityIgnoreCase(sportId, city);
        }
        if (sportId != null) {
            return communityRepository.findBySportId(sportId);
        }
        if (hasCity) {
            return communityRepository.findByCityIgnoreCase(city);
        }
        return findAll();
    }

    /** Creates the community and adds its creator as the first member with the ORGANIZER role. */
    public Community create(Community community) {
        if (community.getSportId() == null || community.getCreatorId() == null) {
            throw new ResponseStatusException(HttpStatus.BAD_REQUEST, "sportId and creatorId are required");
        }
        if (community.getName() == null || community.getName().isBlank()) {
            throw new ResponseStatusException(HttpStatus.BAD_REQUEST, "Community name is required");
        }
        if (!sportRepository.existsById(community.getSportId())) {
            throw new ResponseStatusException(HttpStatus.NOT_FOUND, "Sport not found: " + community.getSportId());
        }
        if (!userRepository.existsById(community.getCreatorId())) {
            throw new ResponseStatusException(HttpStatus.NOT_FOUND, "User not found: " + community.getCreatorId());
        }

        community.setId(null);
        community.setCreatedAt(null);
        community.setUpdatedAt(null);
        Community saved = communityRepository.save(community);

        CommunityMember organizer = new CommunityMember();
        organizer.setCommunityId(saved.getId());
        organizer.setUserId(saved.getCreatorId());
        organizer.setRole(MemberRole.ORGANIZER);
        organizer.setAgreementAt(Instant.now());
        communityMemberRepository.save(organizer);

        return saved;
    }

    public Community update(ObjectId id, Community changes) {
        Community existing = findById(id);
        if (changes.getSportId() == null) {
            throw new ResponseStatusException(HttpStatus.BAD_REQUEST, "sportId is required");
        }
        if (changes.getName() == null || changes.getName().isBlank()) {
            throw new ResponseStatusException(HttpStatus.BAD_REQUEST, "Community name is required");
        }
        if (!sportRepository.existsById(changes.getSportId())) {
            throw new ResponseStatusException(HttpStatus.NOT_FOUND, "Sport not found: " + changes.getSportId());
        }
        // creatorId is intentionally not changed.
        existing.setSportId(changes.getSportId());
        existing.setName(changes.getName());
        existing.setCity(changes.getCity());
        existing.setSkillLevel(changes.getSkillLevel());
        existing.setScheduleTag(changes.getScheduleTag());
        existing.setDescription(changes.getDescription());
        existing.setIconUrl(changes.getIconUrl());
        return communityRepository.save(existing);
    }

    public void delete(ObjectId id) {
        Community existing = findById(id);
        communityRepository.delete(existing);
    }


    // Get all communities with their membership information.
    public List<CommunityResponse> findAllWithDetails(ObjectId currentUserId) {
        return findAll().stream()
                .map(community -> toCommunityResponse(community, currentUserId))
                .toList();
    }

    // Search communities with their membership information.
    public List<CommunityResponse> searchWithDetails(
            String sport,
            String city,
            ObjectId currentUserId
    ) {
        return search(sport, city).stream()
                .map(community -> toCommunityResponse(community, currentUserId))
                .toList();
    }

    // Get one community with its membership information.
    public CommunityResponse findWithDetails(
            ObjectId communityId,
            ObjectId currentUserId
    ) {
        Community community = findById(communityId);

        return toCommunityResponse(community, currentUserId);
    }

    // Convert a Community entity into a response containing membership data.
    private CommunityResponse toCommunityResponse(
            Community community,
            ObjectId currentUserId
    ) {

        long memberCount =
                communityMemberRepository.countByCommunityId(community.getId());

        boolean isMember =
                currentUserId != null &&
                communityMemberRepository.existsByCommunityIdAndUserId(
                        community.getId(),
                        currentUserId
                );

        return new CommunityResponse(
                community.getId(),
                community.getSportId(),
                community.getCreatorId(),
                community.getName(),
                community.getCity(),
                community.getSkillLevel(),
                community.getScheduleTag(),
                community.getDescription(),
                community.getIconUrl(),
                memberCount,
                isMember,
                community.getCreatedAt(),
                community.getUpdatedAt()
        );
    }

}
