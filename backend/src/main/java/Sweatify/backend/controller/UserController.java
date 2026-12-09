package Sweatify.backend.controller;

import java.util.List;
import java.util.Map;
import org.bson.types.ObjectId;
import org.springframework.http.HttpStatus;
import org.springframework.security.core.annotation.AuthenticationPrincipal;
import org.springframework.security.oauth2.jwt.Jwt;
import org.springframework.web.bind.annotation.DeleteMapping;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.PutMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RequestParam;
import org.springframework.web.bind.annotation.ResponseStatus;
import org.springframework.web.bind.annotation.RestController;
import Sweatify.backend.model.User;
import Sweatify.backend.service.AuthService;
import Sweatify.backend.service.BookingService;
import Sweatify.backend.model.Booking;
import Sweatify.backend.model.enums.BookingStatus;
import Sweatify.backend.service.UserService;

@RestController
@RequestMapping("/api/users")
public class UserController {

    private final UserService userService;
    private final AuthService authService;
    private final BookingService bookingService;

    public UserController(UserService userService, AuthService authService, BookingService bookingService) {
        this.userService = userService;
        this.authService = authService;
        this.bookingService = bookingService;
    }

    // GET /api/users
    @GetMapping
    public List<User> getAll() {
        return userService.findAll();
    }

    // GET /api/users/{id}
    @GetMapping("/{id}")
    public User getById(@PathVariable("id") ObjectId id) {
        return userService.findById(id);
    }

    @GetMapping("/me")
    public User getMe(@AuthenticationPrincipal Jwt jwt) {
        return userService.findById(userId(jwt));
    }

    @PutMapping("/me")
    public User updateMe(@AuthenticationPrincipal Jwt jwt, @RequestBody User user) {
        return userService.update(userId(jwt), user);
    }

    @GetMapping("/me/bookings")
    public List<Booking> getMyBookings(@AuthenticationPrincipal Jwt jwt,
                                       @RequestParam(name = "status", required = false) BookingStatus status) {
        return bookingService.findByUser(userId(jwt), status);
    }

    @PutMapping("/me/password")
    @ResponseStatus(HttpStatus.NO_CONTENT)
    public void changePassword(@AuthenticationPrincipal Jwt jwt,
                               @RequestBody AuthService.PasswordChangeRequest request) {
        authService.changePassword(userService.findById(userId(jwt)), request);
    }

    // GET /api/users/{id}/summary   (profile member overview: totalBookings, totalCommunities)
    // Stand-in for GET /users/me/summary until login exists.
    @GetMapping("/{id}/summary")
    public Map<String, Object> getSummary(@PathVariable("id") ObjectId id) {
        return userService.summary(id);
    }

    @GetMapping("/me/summary")
    public Map<String, Object> getMySummary(@AuthenticationPrincipal Jwt jwt) {
        return userService.summary(userId(jwt));
    }

    // GET /api/users/by-email?email=alya@example.com
    @GetMapping("/by-email")
    public User getByEmail(@RequestParam("email") String email) {
        return userService.findByEmail(email);
    }

    // GET /api/users/by-player-code/SWF-0001
    @GetMapping("/by-player-code/{playerCode}")
    public User getByPlayerCode(@PathVariable("playerCode") String playerCode) {
        return userService.findByPlayerCode(playerCode);
    }

    // POST /api/users
    @PostMapping
    @ResponseStatus(HttpStatus.CREATED)
    public User create(@RequestBody User user) {
        return userService.create(user);
    }

    // PUT /api/users/{id}
    @PutMapping("/{id}")
    public User update(@PathVariable("id") ObjectId id, @RequestBody User user) {
        return userService.update(id, user);
    }

    // DELETE /api/users/{id}
    @DeleteMapping("/{id}")
    @ResponseStatus(HttpStatus.NO_CONTENT)
    public void delete(@PathVariable("id") ObjectId id) {
        userService.delete(id);
    }

    private ObjectId userId(Jwt jwt) {
        return new ObjectId(jwt.getSubject());
    }
}
