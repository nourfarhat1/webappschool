package tn.esprit.action;

import jakarta.validation.Valid;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;
import tn.esprit.action.dto.EcoActionRequest;
import tn.esprit.action.dto.EcoActionResponse;
import tn.esprit.action.entities.ActionCategory;
import tn.esprit.action.service.EcoActionService;

import java.util.List;

@RestController
@RequestMapping("/api/actions")
public class ActionController {

    private final EcoActionService service;

    public ActionController(EcoActionService service) {
        this.service = service;
    }

    @GetMapping("/hello")
    public String hello() {
        return "Hello World from Action Microservice!";
    }

    @PostMapping
    public ResponseEntity<EcoActionResponse> create(@Valid @RequestBody EcoActionRequest request) {
        return ResponseEntity.status(HttpStatus.CREATED).body(service.create(request));
    }

    @GetMapping
    public List<EcoActionResponse> getAll() {
        return service.getAll();
    }

    @GetMapping("/{id}")
    public EcoActionResponse getById(@PathVariable Long id) {
        return service.getById(id);
    }

    @PutMapping("/{id}")
    public EcoActionResponse update(@PathVariable Long id, @Valid @RequestBody EcoActionRequest request) {
        return service.update(id, request);
    }

    @DeleteMapping("/{id}")
    public ResponseEntity<Void> delete(@PathVariable Long id) {
        service.delete(id);
        return ResponseEntity.noContent().build();
    }

    @GetMapping("/classroom/{classroomId}")
    public List<EcoActionResponse> getByClassroom(@PathVariable Long classroomId) {
        return service.getByClassroomId(classroomId);
    }

    @GetMapping("/category/{category}")
    public List<EcoActionResponse> getByCategory(@PathVariable ActionCategory category) {
        return service.getByCategory(category);
    }
}