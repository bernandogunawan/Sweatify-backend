package Sweatify.backend.controller;

import java.util.List;
import org.bson.types.ObjectId;
import org.springframework.http.HttpStatus;
import org.springframework.web.bind.annotation.DeleteMapping;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.ResponseStatus;
import org.springframework.web.bind.annotation.RestController;
import Sweatify.backend.model.UserFavoriteSport;
import Sweatify.backend.service.UserFavoriteSportService;

@RestController
@RequestMapping("/api")
public class UserFavoriteSportController {

    private final UserFavoriteSportService userFavoriteSportService;

    public UserFavoriteSportController(UserFavoriteSportService userFavoriteSportService) {
        this.userFavoriteSportService = userFavoriteSportService;
    }

    // GET /api/users/{userId}/favorite-sports
    @GetMapping("/users/{userId}/favorite-sports")
    public List<UserFavoriteSport> getByUser(@PathVariable("userId") ObjectId userId) {
        return userFavoriteSportService.findByUserId(userId);
    }

    // GET /api/sports/{sportId}/favorited-by
    @GetMapping("/sports/{sportId}/favorited-by")
    public List<UserFavoriteSport> getBySport(@PathVariable("sportId") ObjectId sportId) {
        return userFavoriteSportService.findBySportId(sportId);
    }

    // POST /api/users/{userId}/favorite-sports/{sportId}
    @PostMapping("/users/{userId}/favorite-sports/{sportId}")
    @ResponseStatus(HttpStatus.CREATED)
    public UserFavoriteSport add(@PathVariable("userId") ObjectId userId,
                                 @PathVariable("sportId") ObjectId sportId) {
        return userFavoriteSportService.add(userId, sportId);
    }

    // DELETE /api/users/{userId}/favorite-sports/{sportId}
    @DeleteMapping("/users/{userId}/favorite-sports/{sportId}")
    @ResponseStatus(HttpStatus.NO_CONTENT)
    public void remove(@PathVariable("userId") ObjectId userId,
                       @PathVariable("sportId") ObjectId sportId) {
        userFavoriteSportService.remove(userId, sportId);
    }
}
