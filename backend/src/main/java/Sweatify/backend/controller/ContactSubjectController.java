package Sweatify.backend.controller;

import java.util.List;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;

@RestController
@RequestMapping("/api/contact/subjects")
public class ContactSubjectController {

    private static final List<String> SUBJECTS =
            List.of("General inquiry", "Technical support", "Partnership", "Feedback");

    @GetMapping
    public List<String> getSubjects() {
        return SUBJECTS;
    }
}
