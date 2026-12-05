package Sweatify.backend.service;

import java.util.List;
import org.bson.types.ObjectId;
import org.springframework.dao.DuplicateKeyException;
import org.springframework.http.HttpStatus;
import org.springframework.stereotype.Service;
import org.springframework.web.server.ResponseStatusException;
import Sweatify.backend.model.UserFavoriteSport;
import Sweatify.backend.repository.SportRepository;
import Sweatify.backend.repository.UserFavoriteSportRepository;
import Sweatify.backend.repository.UserRepository;

@Service
public class UserFavoriteSportService {

    private final UserFavoriteSportRepository userFavoriteSportRepository;
    private final UserRepository userRepository;
    private final SportRepository sportRepository;

    public UserFavoriteSportService(UserFavoriteSportRepository userFavoriteSportRepository,
                                    UserRepository userRepository,
                                    SportRepository sportRepository) {
        this.userFavoriteSportRepository = userFavoriteSportRepository;
        this.userRepository = userRepository;
        this.sportRepository = sportRepository;
    }

    public List<UserFavoriteSport> findByUserId(ObjectId userId) {
        return userFavoriteSportRepository.findByUserId(userId);
    }

    public List<UserFavoriteSport> findBySportId(ObjectId sportId) {
        return userFavoriteSportRepository.findBySportId(sportId);
    }

    public UserFavoriteSport add(ObjectId userId, ObjectId sportId) {
        if (!userRepository.existsById(userId)) {
            throw new ResponseStatusException(HttpStatus.NOT_FOUND, "User not found: " + userId);
        }
        if (!sportRepository.existsById(sportId)) {
            throw new ResponseStatusException(HttpStatus.NOT_FOUND, "Sport not found: " + sportId);
        }
        if (userFavoriteSportRepository.existsByUserIdAndSportId(userId, sportId)) {
            throw new ResponseStatusException(HttpStatus.CONFLICT, "Sport is already in this user's favorites");
        }
        UserFavoriteSport favorite = new UserFavoriteSport();
        favorite.setUserId(userId);
        favorite.setSportId(sportId);
        try {
            return userFavoriteSportRepository.save(favorite);
        } catch (DuplicateKeyException e) {
            throw new ResponseStatusException(HttpStatus.CONFLICT, "Sport is already in this user's favorites");
        }
    }

    public void remove(ObjectId userId, ObjectId sportId) {
        if (!userFavoriteSportRepository.existsByUserIdAndSportId(userId, sportId)) {
            throw new ResponseStatusException(HttpStatus.NOT_FOUND, "Sport is not in this user's favorites");
        }
        userFavoriteSportRepository.deleteByUserIdAndSportId(userId, sportId);
    }
}
