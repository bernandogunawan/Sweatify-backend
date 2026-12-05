package Sweatify.backend.controller;

import java.util.List;
import org.bson.types.ObjectId;
import org.springframework.http.HttpStatus;
import org.springframework.web.bind.annotation.DeleteMapping;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PatchMapping;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.PutMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RequestParam;
import org.springframework.web.bind.annotation.ResponseStatus;
import org.springframework.web.bind.annotation.RestController;
import Sweatify.backend.model.CommunityEvent;
import Sweatify.backend.model.enums.CommunityEventStatus;
import Sweatify.backend.service.CommunityEventService;

@RestController
@RequestMapping("/api")
public class CommunityEventController {

    private final CommunityEventService communityEventService;

    public CommunityEventController(CommunityEventService communityEventService) {
        this.communityEventService = communityEventService;
    }

    // GET /api/events
    @GetMapping("/events")
    public List<CommunityEvent> getAll() {
        return communityEventService.findAll();
    }

    // GET /api/events/{id}
    @GetMapping("/events/{id}")
    public CommunityEvent getById(@PathVariable("id") ObjectId id) {
        return communityEventService.findById(id);
    }

    // GET /api/communities/{communityId}/events
    // GET /api/communities/{communityId}/events?status=OPEN
    @GetMapping("/communities/{communityId}/events")
    public List<CommunityEvent> getByCommunity(@PathVariable("communityId") ObjectId communityId,
                                               @RequestParam(name = "status", required = false)
                                               CommunityEventStatus status) {
        return communityEventService.findByCommunity(communityId, status);
    }

    // GET /api/communities/{communityId}/events/next   (404 if there is no upcoming event)
    @GetMapping("/communities/{communityId}/events/next")
    public CommunityEvent getNext(@PathVariable("communityId") ObjectId communityId) {
        return communityEventService.findNext(communityId);
    }

    // POST /api/communities/{communityId}/events
    @PostMapping("/communities/{communityId}/events")
    @ResponseStatus(HttpStatus.CREATED)
    public CommunityEvent create(@PathVariable("communityId") ObjectId communityId,
                                 @RequestBody CommunityEvent event) {
        return communityEventService.create(communityId, event);
    }

    // PUT /api/events/{id}
    @PutMapping("/events/{id}")
    public CommunityEvent update(@PathVariable("id") ObjectId id, @RequestBody CommunityEvent event) {
        return communityEventService.update(id, event);
    }

    // PATCH /api/events/{id}/status?status=CANCELLED
    @PatchMapping("/events/{id}/status")
    public CommunityEvent updateStatus(@PathVariable("id") ObjectId id,
                                       @RequestParam("status") CommunityEventStatus status) {
        return communityEventService.updateStatus(id, status);
    }

    // DELETE /api/events/{id}
    @DeleteMapping("/events/{id}")
    @ResponseStatus(HttpStatus.NO_CONTENT)
    public void delete(@PathVariable("id") ObjectId id) {
        communityEventService.delete(id);
    }
}
