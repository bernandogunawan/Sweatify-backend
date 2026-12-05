package Sweatify.backend.service;

import java.math.BigDecimal;
import java.util.List;
import java.util.Optional;
import org.bson.types.ObjectId;
import org.springframework.dao.DuplicateKeyException;
import org.springframework.http.HttpStatus;
import org.springframework.stereotype.Service;
import org.springframework.web.server.ResponseStatusException;
import Sweatify.backend.model.Court;
import Sweatify.backend.model.Sport;
import Sweatify.backend.model.enums.CourtAvailability;
import Sweatify.backend.repository.CourtRepository;
import Sweatify.backend.repository.SportRepository;
import Sweatify.backend.repository.VenueRepository;

@Service
public class CourtService {

    private final CourtRepository courtRepository;
    private final VenueRepository venueRepository;
    private final SportRepository sportRepository;

    public CourtService(CourtRepository courtRepository,
                        VenueRepository venueRepository,
                        SportRepository sportRepository) {
        this.courtRepository = courtRepository;
        this.venueRepository = venueRepository;
        this.sportRepository = sportRepository;
    }

    public List<Court> findAll() {
        return courtRepository.findAll();
    }

    public Court findById(ObjectId id) {
        return courtRepository.findById(id)
                .orElseThrow(() -> new ResponseStatusException(HttpStatus.NOT_FOUND, "Court not found: " + id));
    }

    /**
     * Filters courts by venue, sport and/or availability. Every parameter is optional.
     * "sport" can be a sport id or a sport name such as "Badminton" (case-insensitive).
     * An unknown sport name gives an empty list.
     */
    public List<Court> search(ObjectId venueId, String sport, CourtAvailability availability) {
        if (sport == null || sport.isBlank()) {
            return search(venueId, (ObjectId) null, availability);
        }
        Optional<ObjectId> sportId = resolveSportId(sport);
        if (sportId.isEmpty()) {
            return List.of();
        }
        return search(venueId, sportId.get(), availability);
    }

    /** Courts whose name contains the given text (case-insensitive). */
    public List<Court> searchByName(String name) {
        if (name == null || name.isBlank()) {
            return findAll();
        }
        // CourtRepository has no name query, so filter in memory.
        String nameLower = name.toLowerCase();
        return courtRepository.findAll().stream()
                .filter(c -> c.getName() != null && c.getName().toLowerCase().contains(nameLower))
                .toList();
    }

    private Optional<ObjectId> resolveSportId(String sport) {
        if (ObjectId.isValid(sport)) {
            return Optional.of(new ObjectId(sport));
        }
        return sportRepository.findByNameIgnoreCase(sport).map(Sport::getId);
    }

    /**
     * Uses the most specific repository query available, then filters the rest in memory.
     */
    private List<Court> search(ObjectId venueId, ObjectId sportId, CourtAvailability availability) {
        if (venueId != null && sportId != null && availability != null) {
            return courtRepository.findByVenueIdAndSportIdAndAvailability(venueId, sportId, availability);
        }
        if (venueId == null && sportId != null && availability != null) {
            return courtRepository.findBySportIdAndAvailability(sportId, availability);
        }

        List<Court> courts;
        if (venueId != null) {
            courts = courtRepository.findByVenueId(venueId);
        } else if (sportId != null) {
            courts = courtRepository.findBySportId(sportId);
        } else {
            courts = courtRepository.findAll();
        }
        return courts.stream()
                .filter(c -> sportId == null || sportId.equals(c.getSportId()))
                .filter(c -> availability == null || availability == c.getAvailability())
                .toList();
    }

    public Court create(Court court) {
        validate(court);
        court.setId(null);
        court.setCreatedAt(null);
        court.setUpdatedAt(null);
        return save(court);
    }

    public Court update(ObjectId id, Court changes) {
        Court existing = findById(id);
        validate(changes);
        existing.setVenueId(changes.getVenueId());
        existing.setSportId(changes.getSportId());
        existing.setName(changes.getName());
        existing.setDescription(changes.getDescription());
        existing.setHourlyRate(changes.getHourlyRate());
        existing.setAvailability(changes.getAvailability());
        return save(existing);
    }

    public void delete(ObjectId id) {
        Court existing = findById(id);
        courtRepository.delete(existing);
    }

    private void validate(Court court) {
        if (court.getVenueId() == null || court.getSportId() == null) {
            throw new ResponseStatusException(HttpStatus.BAD_REQUEST, "venueId and sportId are required");
        }
        if (court.getName() == null || court.getName().isBlank()) {
            throw new ResponseStatusException(HttpStatus.BAD_REQUEST, "Court name is required");
        }
        if (court.getHourlyRate() == null || court.getHourlyRate().compareTo(BigDecimal.ZERO) < 0) {
            throw new ResponseStatusException(HttpStatus.BAD_REQUEST, "hourlyRate is required and cannot be negative");
        }
        if (court.getAvailability() == null) {
            throw new ResponseStatusException(HttpStatus.BAD_REQUEST, "availability is required");
        }
        if (!venueRepository.existsById(court.getVenueId())) {
            throw new ResponseStatusException(HttpStatus.NOT_FOUND, "Venue not found: " + court.getVenueId());
        }
        if (!sportRepository.existsById(court.getSportId())) {
            throw new ResponseStatusException(HttpStatus.NOT_FOUND, "Sport not found: " + court.getSportId());
        }
    }

    private Court save(Court court) {
        try {
            return courtRepository.save(court);
        } catch (DuplicateKeyException e) {
            // Unique index uq_court_venue_name: court names must be unique within a venue.
            throw new ResponseStatusException(HttpStatus.CONFLICT,
                    "A court with this name already exists in this venue: " + court.getName());
        }
    }
}
