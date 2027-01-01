package tn.esprit.school;

import io.swagger.v3.oas.annotations.Operation;
import io.swagger.v3.oas.annotations.responses.ApiResponse;
import jakarta.validation.Valid;
import org.springframework.http.HttpStatus;
import org.springframework.web.bind.annotation.*;
import java.util.List;

@RestController
@RequestMapping("/api/classes")
@ApiResponse(responseCode = "401", description = "Missing or invalid token")
@ApiResponse(responseCode = "403", description = "Role not allowed")
public class SchoolClassController {

    private final SchoolClassService service;

    public SchoolClassController(SchoolClassService service) {
        this.service = service;
    }

    @PostMapping
    @ResponseStatus(HttpStatus.CREATED)
    @Operation(summary = "Create a class (SCHOOL_ADMIN)")
    @ApiResponse(responseCode = "201", description = "Created")
    @ApiResponse(responseCode = "400", description = "Invalid data")
    @ApiResponse(responseCode = "409", description = "Class already exists")
    public SchoolClassResponse create(@Valid @RequestBody SchoolClassRequest body) {
        return service.create(body);
    }

    @GetMapping
    @Operation(summary = "List classes")
    @ApiResponse(responseCode = "200", description = "OK")
    public List<SchoolClassResponse> findAll() {
        return service.findAll();
    }

    @GetMapping("/{id}")
    @Operation(summary = "Get one class")
    @ApiResponse(responseCode = "200", description = "OK")
    @ApiResponse(responseCode = "404", description = "Not found")
    public SchoolClassResponse findOne(@PathVariable("id") Long id) {
        return service.findOne(id);
    }

    @PutMapping("/{id}")
    @Operation(summary = "Update a class (SCHOOL_ADMIN)")
    @ApiResponse(responseCode = "200", description = "Updated")
    @ApiResponse(responseCode = "400", description = "Invalid data")
    @ApiResponse(responseCode = "404", description = "Not found")
    @ApiResponse(responseCode = "409", description = "Class already exists")
    public SchoolClassResponse update(@PathVariable("id") Long id,
                                      @Valid @RequestBody SchoolClassRequest body) {
        return service.update(id, body);
    }

    @DeleteMapping("/{id}")
    @ResponseStatus(HttpStatus.NO_CONTENT)
    @Operation(summary = "Delete a class (SCHOOL_ADMIN)")
    @ApiResponse(responseCode = "204", description = "Deleted")
    @ApiResponse(responseCode = "404", description = "Not found")
    public void delete(@PathVariable("id") Long id) {
        service.delete(id);
    }
}