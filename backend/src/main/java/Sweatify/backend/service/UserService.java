package Sweatify.backend.service;

import java.util.LinkedHashMap;
import java.util.List;
import java.util.Map;
import org.bson.types.ObjectId;
import org.springframework.dao.DuplicateKeyException;
import org.springframework.http.HttpStatus;
import org.springframework.stereotype.Service;
import org.springframework.web.server.ResponseStatusException;
import Sweatify.backend.model.User;
import Sweatify.backend.model.enums.UserRole;
import Sweatify.backend.repository.BookingRepository;
import Sweatify.backend.repository.CommunityMemberRepository;
import Sweatify.backend.repository.UserRepository;

@Service
public class UserService {

    private final UserRepository userRepository;
    private final BookingRepository bookingRepository;
    private final CommunityMemberRepository communityMemberRepository;

    public UserService(UserRepository userRepository,
                       BookingRepository bookingRepository,
                       CommunityMemberRepository communityMemberRepository) {
        this.userRepository = userRepository;
        this.bookingRepository = bookingRepository;
        this.communityMemberRepository = communityMemberRepository;
    }

    /** The numbers for the profile's member overview: total bookings and communities joined. */
    public Map<String, Object> summary(ObjectId id) {
        findById(id); // 404 if the user doesn't exist
        Map<String, Object> result = new LinkedHashMap<>();
        result.put("userId", id.toHexString());
        result.put("totalBookings", bookingRepository.findByUserIdOrderByBookingDateDescStartTimeDesc(id).size());
        result.put("totalCommunities", communityMemberRepository.findByUserId(id).size());
        return result;
    }

    public List<User> findAll() {
        return userRepository.findAll();
    }

    public User findById(ObjectId id) {
        return userRepository.findById(id)
                .orElseThrow(() -> new ResponseStatusException(HttpStatus.NOT_FOUND, "User not found: " + id));
    }

    public User findByEmail(String email) {
        return userRepository.findByEmailIgnoreCase(email)
                .orElseThrow(() -> new ResponseStatusException(HttpStatus.NOT_FOUND,
                        "User not found with email: " + email));
    }

    public User findByPlayerCode(String playerCode) {
        return userRepository.findByPlayerCode(playerCode)
                .orElseThrow(() -> new ResponseStatusException(HttpStatus.NOT_FOUND,
                        "User not found with player code: " + playerCode));
    }

    public User create(User user) {
        if (user.getEmail() == null || user.getEmail().isBlank()) {
            throw new ResponseStatusException(HttpStatus.BAD_REQUEST, "Email is required");
        }
        if (userRepository.existsByEmailIgnoreCase(user.getEmail())) {
            throw new ResponseStatusException(HttpStatus.CONFLICT, "Email is already registered: " + user.getEmail());
        }
        if (user.getPlayerCode() != null && userRepository.findByPlayerCode(user.getPlayerCode()).isPresent()) {
            throw new ResponseStatusException(HttpStatus.CONFLICT,
                    "Player code is already taken: " + user.getPlayerCode());
        }
        // Let MongoDB generate the id and let auditing fill in the timestamps.
        user.setId(null);
        user.setRole(UserRole.PLAYER);
        user.setCreatedAt(null);
        user.setUpdatedAt(null);
        return save(user);
    }

    public User update(ObjectId id, User changes) {
        User existing = findById(id);

        String newEmail = changes.getEmail();
        if (newEmail == null || newEmail.isBlank()) {
            throw new ResponseStatusException(HttpStatus.BAD_REQUEST, "Email is required");
        }
        if (!newEmail.equalsIgnoreCase(existing.getEmail()) && userRepository.existsByEmailIgnoreCase(newEmail)) {
            throw new ResponseStatusException(HttpStatus.CONFLICT, "Email is already registered: " + newEmail);
        }
        String newPlayerCode = changes.getPlayerCode();
        if (newPlayerCode != null && !newPlayerCode.equals(existing.getPlayerCode())
                && userRepository.findByPlayerCode(newPlayerCode).isPresent()) {
            throw new ResponseStatusException(HttpStatus.CONFLICT, "Player code is already taken: " + newPlayerCode);
        }

        // passwordHash, createdAt and updatedAt are intentionally not copied.
        existing.setPlayerCode(newPlayerCode);
        existing.setFirstName(changes.getFirstName());
        existing.setLastName(changes.getLastName());
        existing.setEmail(newEmail);
        existing.setPhone(changes.getPhone());
        existing.setHomeCity(changes.getHomeCity());
        existing.setTagline(changes.getTagline());
        existing.setAboutMe(changes.getAboutMe());
        return save(existing);
    }

    public void delete(ObjectId id) {
        User existing = findById(id);
        userRepository.delete(existing);
    }

    private User save(User user) {
        try {
            return userRepository.save(user);
        } catch (DuplicateKeyException e) {
            // Safety net for the unique indexes on email and playerCode.
            throw new ResponseStatusException(HttpStatus.CONFLICT, "Email or player code is already in use");
        }
    }
}
