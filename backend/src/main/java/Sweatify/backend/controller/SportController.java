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
import Sweatify.backend.model.Sport;
import Sweatify.backend.service.SportService;

@RestController
@RequestMapping("/api/sports")
public class SportController {

    private final SportService sportService;

    public SportController(SportService sportService) {
        this.sportService = sportService;
    }

    // GET /api/sports
    @GetMapping
    public List<Sport> getAll() {
        return sportService.findAll();
    }

    // GET /api/sports/{id}
    @GetMapping("/{id}")
    public Sport getById(@PathVariable("id") ObjectId id) {
        return sportService.findById(id);
    }

    // GET /api/sports/by-name?name=badminton
    @GetMapping("/by-name")
    public Sport getByName(@RequestParam("name") String name) {
        return sportService.findByName(name);
    }

    // POST /api/sports
    @PostMapping
    @ResponseStatus(HttpStatus.CREATED)
    public Sport create(@RequestBody Sport sport) {
        return sportService.create(sport);
    }

    // PUT /api/sports/{id}
    @PutMapping("/{id}")
    public Sport update(@PathVariable("id") ObjectId id, @RequestBody Sport sport) {
        return sportService.update(id, sport);
    }

    // DELETE /api/sports/{id}
    @DeleteMapping("/{id}")
    @ResponseStatus(HttpStatus.NO_CONTENT)
    public void delete(@PathVariable("id") ObjectId id) {
        sportService.delete(id);
    }
}
