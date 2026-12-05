package Sweatify.backend.service;

import java.util.List;
import org.bson.types.ObjectId;
import org.springframework.dao.DuplicateKeyException;
import org.springframework.http.HttpStatus;
import org.springframework.stereotype.Service;
import org.springframework.web.server.ResponseStatusException;
import Sweatify.backend.model.Sport;
import Sweatify.backend.repository.SportRepository;

@Service
public class SportService {

    private final SportRepository sportRepository;

    public SportService(SportRepository sportRepository) {
        this.sportRepository = sportRepository;
    }

    public List<Sport> findAll() {
        return sportRepository.findAll();
    }

    public Sport findById(ObjectId id) {
        return sportRepository.findById(id)
                .orElseThrow(() -> new ResponseStatusException(HttpStatus.NOT_FOUND, "Sport not found: " + id));
    }

    public Sport findByName(String name) {
        return sportRepository.findByNameIgnoreCase(name)
                .orElseThrow(() -> new ResponseStatusException(HttpStatus.NOT_FOUND,
                        "Sport not found with name: " + name));
    }

    public Sport create(Sport sport) {
        if (sport.getName() == null || sport.getName().isBlank()) {
            throw new ResponseStatusException(HttpStatus.BAD_REQUEST, "Sport name is required");
        }
        if (sportRepository.findByNameIgnoreCase(sport.getName()).isPresent()) {
            throw new ResponseStatusException(HttpStatus.CONFLICT, "Sport already exists: " + sport.getName());
        }
        sport.setId(null);
        sport.setCreatedAt(null);
        sport.setUpdatedAt(null);
        return save(sport);
    }

    public Sport update(ObjectId id, Sport changes) {
        Sport existing = findById(id);

        String newName = changes.getName();
        if (newName == null || newName.isBlank()) {
            throw new ResponseStatusException(HttpStatus.BAD_REQUEST, "Sport name is required");
        }
        sportRepository.findByNameIgnoreCase(newName)
                .filter(other -> !other.getId().equals(existing.getId()))
                .ifPresent(other -> {
                    throw new ResponseStatusException(HttpStatus.CONFLICT, "Sport already exists: " + newName);
                });

        existing.setName(newName);
        existing.setDescription(changes.getDescription());
        existing.setIconUrl(changes.getIconUrl());
        existing.setActive(changes.getActive());
        return save(existing);
    }

    public void delete(ObjectId id) {
        Sport existing = findById(id);
        sportRepository.delete(existing);
    }

    private Sport save(Sport sport) {
        try {
            return sportRepository.save(sport);
        } catch (DuplicateKeyException e) {
            throw new ResponseStatusException(HttpStatus.CONFLICT, "Sport already exists: " + sport.getName());
        }
    }
}
