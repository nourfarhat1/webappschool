package tn.esprit.school;

import jakarta.validation.Valid;
import org.springframework.http.HttpStatus;
import org.springframework.web.bind.annotation.*;
import org.springframework.web.server.ResponseStatusException;
import java.util.List;

@RestController
@RequestMapping("/api/classes")
public class SchoolClassController {

    private final SchoolClassRepository repo;

    public SchoolClassController(SchoolClassRepository repo) {
        this.repo = repo;
    }

    @PostMapping
    @ResponseStatus(HttpStatus.CREATED)
    public SchoolClass create(@Valid @RequestBody SchoolClass body) {
        return repo.save(body);
    }

    @GetMapping
    public List<SchoolClass> findAll() {
        return repo.findAll();
    }

    @GetMapping("/{id}")
    public SchoolClass findOne(@PathVariable("id") Long id) {
        return repo.findById(id)
                .orElseThrow(() -> new ResponseStatusException(HttpStatus.NOT_FOUND));
    }

    @PutMapping("/{id}")
    public SchoolClass update(@PathVariable("id") Long id,
                              @Valid @RequestBody SchoolClass body) {
        SchoolClass existing = findOne(id);
        existing.setSchoolName(body.getSchoolName());
        existing.setGovernorate(body.getGovernorate());
        existing.setClassName(body.getClassName());
        existing.setStudentCount(body.getStudentCount());
        return repo.save(existing);
    }

    @DeleteMapping("/{id}")
    @ResponseStatus(HttpStatus.NO_CONTENT)
    public void delete(@PathVariable("id") Long id) {
        repo.delete(findOne(id));
    }
}
