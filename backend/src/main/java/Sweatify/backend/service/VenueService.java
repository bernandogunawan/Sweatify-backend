package Sweatify.backend.service;

import java.util.List;
import org.bson.types.ObjectId;
import org.springframework.http.HttpStatus;
import org.springframework.stereotype.Service;
import org.springframework.web.server.ResponseStatusException;
import Sweatify.backend.model.Venue;
import Sweatify.backend.repository.VenueRepository;

@Service
public class VenueService {

    private final VenueRepository venueRepository;

    public VenueService(VenueRepository venueRepository) {
        this.venueRepository = venueRepository;
    }

    public List<Venue> findAll() {
        return venueRepository.findAll();
    }

    public Venue findById(ObjectId id) {
        return venueRepository.findById(id)
                .orElseThrow(() -> new ResponseStatusException(HttpStatus.NOT_FOUND, "Venue not found: " + id));
    }

    public List<Venue> findByCity(String city) {
        return venueRepository.findByCityIgnoreCase(city);
    }

    public List<Venue> searchByName(String name) {
        return venueRepository.findByNameContainingIgnoreCase(name);
    }

    /** Filters venues by city and/or part of the name. Both parameters are optional. */
    public List<Venue> search(String city, String name) {
        boolean hasCity = city != null && !city.isBlank();
        boolean hasName = name != null && !name.isBlank();

        if (hasCity && hasName) {
            String nameLower = name.toLowerCase();
            return findByCity(city).stream()
                    .filter(v -> v.getName() != null && v.getName().toLowerCase().contains(nameLower))
                    .toList();
        }
        if (hasCity) {
            return findByCity(city);
        }
        if (hasName) {
            return searchByName(name);
        }
        return findAll();
    }

    public Venue create(Venue venue) {
        if (venue.getName() == null || venue.getName().isBlank()) {
            throw new ResponseStatusException(HttpStatus.BAD_REQUEST, "Venue name is required");
        }
        venue.setId(null);
        venue.setCreatedAt(null);
        venue.setUpdatedAt(null);
        return venueRepository.save(venue);
    }

    public Venue update(ObjectId id, Venue changes) {
        Venue existing = findById(id);
        if (changes.getName() == null || changes.getName().isBlank()) {
            throw new ResponseStatusException(HttpStatus.BAD_REQUEST, "Venue name is required");
        }
        existing.setName(changes.getName());
        existing.setAddress(changes.getAddress());
        existing.setCity(changes.getCity());
        existing.setDescription(changes.getDescription());
        existing.setContactPhone(changes.getContactPhone());
        return venueRepository.save(existing);
    }

    public void delete(ObjectId id) {
        Venue existing = findById(id);
        venueRepository.delete(existing);
    }
}
