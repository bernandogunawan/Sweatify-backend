package Sweatify.backend.service;

import java.math.BigDecimal;
import java.time.Instant;
import java.util.List;
import org.bson.types.ObjectId;
import org.springframework.http.HttpStatus;
import org.springframework.stereotype.Service;
import org.springframework.web.server.ResponseStatusException;
import Sweatify.backend.model.CommunityEvent;
import Sweatify.backend.model.enums.CommunityEventStatus;
import Sweatify.backend.repository.CommunityEventRepository;
import Sweatify.backend.repository.CommunityRepository;
import Sweatify.backend.repository.CourtRepository;
import Sweatify.backend.repository.UserRepository;

@Service
public class CommunityEventService {

    private final CommunityEventRepository communityEventRepository;
    private final CommunityRepository communityRepository;
    private final UserRepository userRepository;
    private final CourtRepository courtRepository;

    public CommunityEventService(CommunityEventRepository communityEventRepository,
                                 CommunityRepository communityRepository,
                                 UserRepository userRepository,
                                 CourtRepository courtRepository) {
        this.communityEventRepository = communityEventRepository;
        this.communityRepository = communityRepository;
        this.userRepository = userRepository;
        this.courtRepository = courtRepository;
    }

    public List<CommunityEvent> findAll() {
        return communityEventRepository.findAll();
    }

    public CommunityEvent findById(ObjectId id) {
        return communityEventRepository.findById(id)
                .orElseThrow(() -> new ResponseStatusException(HttpStatus.NOT_FOUND, "Event not found: " + id));
    }

    /** Events of a community, soonest first. If status is given, only events with that status. */
    public List<CommunityEvent> findByCommunity(ObjectId communityId, CommunityEventStatus status) {
        if (!communityRepository.existsById(communityId)) {
            throw new ResponseStatusException(HttpStatus.NOT_FOUND, "Community not found: " + communityId);
        }
        if (status != null) {
            return communityEventRepository.findByCommunityIdAndStatusOrderByStartAtAsc(communityId, status);
        }
        return communityEventRepository.findByCommunityIdOrderByStartAtAsc(communityId);
    }

    /** The next OPEN event of a community that hasn't started yet (for the join overlay). */
    public CommunityEvent findNext(ObjectId communityId) {
        Instant now = Instant.now();
        // The repository already sorts by startAt ascending, so the first future one is the next.
        return findByCommunity(communityId, CommunityEventStatus.OPEN).stream()
                .filter(e -> e.getStartAt() != null && e.getStartAt().isAfter(now))
                .findFirst()
                .orElseThrow(() -> new ResponseStatusException(HttpStatus.NOT_FOUND,
                        "No upcoming event for community: " + communityId));
    }

    public CommunityEvent create(ObjectId communityId, CommunityEvent event) {
        if (!communityRepository.existsById(communityId)) {
            throw new ResponseStatusException(HttpStatus.NOT_FOUND, "Community not found: " + communityId);
        }
        if (event.getCreatorId() == null) {
            throw new ResponseStatusException(HttpStatus.BAD_REQUEST, "creatorId is required");
        }
        if (!userRepository.existsById(event.getCreatorId())) {
            throw new ResponseStatusException(HttpStatus.NOT_FOUND, "User not found: " + event.getCreatorId());
        }
        validate(event);

        event.setCommunityId(communityId);
        event.setStatus(CommunityEventStatus.OPEN);
        event.setId(null);
        event.setCreatedAt(null);
        event.setUpdatedAt(null);
        return communityEventRepository.save(event);
    }

    public CommunityEvent update(ObjectId id, CommunityEvent changes) {
        CommunityEvent existing = findById(id);
        validate(changes);
        // communityId, creatorId and status are intentionally not changed here.
        existing.setCourtId(changes.getCourtId());
        existing.setLocationText(changes.getLocationText());
        existing.setStartAt(changes.getStartAt());
        existing.setEndAt(changes.getEndAt());
        existing.setCapacity(changes.getCapacity());
        existing.setFee(changes.getFee());
        return communityEventRepository.save(existing);
    }

    public CommunityEvent updateStatus(ObjectId id, CommunityEventStatus newStatus) {
        if (newStatus == null) {
            throw new ResponseStatusException(HttpStatus.BAD_REQUEST, "status is required");
        }
        CommunityEvent existing = findById(id);
        existing.setStatus(newStatus);
        return communityEventRepository.save(existing);
    }

    public void delete(ObjectId id) {
        CommunityEvent existing = findById(id);
        communityEventRepository.delete(existing);
    }

    private void validate(CommunityEvent event) {
        if (event.getStartAt() == null || event.getEndAt() == null) {
            throw new ResponseStatusException(HttpStatus.BAD_REQUEST, "startAt and endAt are required");
        }
        if (!event.getEndAt().isAfter(event.getStartAt())) {
            throw new ResponseStatusException(HttpStatus.BAD_REQUEST, "endAt must be after startAt");
        }
        if (event.getCapacity() != null && event.getCapacity() < 1) {
            throw new ResponseStatusException(HttpStatus.BAD_REQUEST, "capacity must be at least 1");
        }
        if (event.getFee() != null && event.getFee().compareTo(BigDecimal.ZERO) < 0) {
            throw new ResponseStatusException(HttpStatus.BAD_REQUEST, "fee cannot be negative");
        }
        if (event.getCourtId() != null && !courtRepository.existsById(event.getCourtId())) {
            throw new ResponseStatusException(HttpStatus.NOT_FOUND, "Court not found: " + event.getCourtId());
        }
    }
}
