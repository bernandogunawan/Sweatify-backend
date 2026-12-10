package Sweatify.backend.controller;

import java.util.List;
import java.util.Map;
import org.bson.types.ObjectId;
import org.springframework.http.HttpStatus;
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
import Sweatify.backend.model.Community;
import Sweatify.backend.service.CommunityService;
import org.springframework.security.core.annotation.AuthenticationPrincipal;
import org.springframework.security.oauth2.jwt.Jwt;
import Sweatify.backend.dto.CommunityResponse;

@RestController
@RequestMapping("/api/communities")
public class CommunityController {

    private final CommunityService communityService;

    public CommunityController(CommunityService communityService) {
        this.communityService = communityService;
    }

    // GET /api/communities                       (all)
    // GET /api/communities?sport=Badminton         (sport name or sport id)
    // GET /api/communities?sport=Badminton&city=Jakarta
    @GetMapping
    public List<CommunityResponse> search(
            @RequestParam(name = "sport", required = false) String sport,
            @RequestParam(name = "city", required = false) String city,
            @AuthenticationPrincipal Jwt jwt) {

        return communityService.searchWithDetails(
                sport,
                city,
                currentUserId(jwt)
        );
    }

    @GetMapping("/stats")
    public Map<String, Long> stats() {
        return communityService.stats();
    }

    // GET /api/communities/{id}
    @GetMapping("/{id}")
    public CommunityResponse getById(
            @PathVariable("id") ObjectId id,
            @AuthenticationPrincipal Jwt jwt) {

        return communityService.findWithDetails(
                id,
                currentUserId(jwt)
        );
    }

    // POST /api/communities
    @PostMapping
    @ResponseStatus(HttpStatus.CREATED)
    public Community create(@RequestBody Community community) {
        return communityService.create(community);
    }

    // PUT /api/communities/{id}
    @PutMapping("/{id}")
    public Community update(@PathVariable("id") ObjectId id, @RequestBody Community community) {
        return communityService.update(id, community);
    }

    // DELETE /api/communities/{id}
    @DeleteMapping("/{id}")
    @ResponseStatus(HttpStatus.NO_CONTENT)
    public void delete(@PathVariable("id") ObjectId id) {
        communityService.delete(id);
    }


    private ObjectId currentUserId(Jwt jwt) {
        if (jwt == null ||
                jwt.getSubject() == null ||
                !ObjectId.isValid(jwt.getSubject())) {
            return null;
        }

        return new ObjectId(jwt.getSubject());
    }
}
