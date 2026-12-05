package Sweatify.backend.controller;

import java.util.List;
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
import Sweatify.backend.model.Venue;
import Sweatify.backend.service.VenueService;

@RestController
@RequestMapping("/api/venues")
public class VenueController {

    private final VenueService venueService;

    public VenueController(VenueService venueService) {
        this.venueService = venueService;
    }

    // GET /api/venues            (all)
    // GET /api/venues?city=Jakarta
    // GET /api/venues?name=senayan
    @GetMapping
    public List<Venue> search(@RequestParam(name = "city", required = false) String city,
                              @RequestParam(name = "name", required = false) String name) {
        return venueService.search(city, name);
    }

    // GET /api/venues/{id}
    @GetMapping("/{id}")
    public Venue getById(@PathVariable("id") ObjectId id) {
        return venueService.findById(id);
    }

    // POST /api/venues
    @PostMapping
    @ResponseStatus(HttpStatus.CREATED)
    public Venue create(@RequestBody Venue venue) {
        return venueService.create(venue);
    }

    // PUT /api/venues/{id}
    @PutMapping("/{id}")
    public Venue update(@PathVariable("id") ObjectId id, @RequestBody Venue venue) {
        return venueService.update(id, venue);
    }

    // DELETE /api/venues/{id}
    @DeleteMapping("/{id}")
    @ResponseStatus(HttpStatus.NO_CONTENT)
    public void delete(@PathVariable("id") ObjectId id) {
        venueService.delete(id);
    }
}
