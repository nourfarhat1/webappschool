package tn.esprit.school;

import org.springframework.http.HttpStatus;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;
import org.springframework.web.server.ResponseStatusException;
import java.util.List;

@Service
@Transactional
public class SchoolClassService {

    private static final String DUPLICATE = "This class already exists in this school";

    private final SchoolClassRepository repo;

    public SchoolClassService(SchoolClassRepository repo) {
        this.repo = repo;
    }

    public List<SchoolClassResponse> findAll() {
        return repo.findAll().stream().map(SchoolClassResponse::from).toList();
    }

    public SchoolClassResponse findOne(Long id) {
        return SchoolClassResponse.from(get(id));
    }

    public SchoolClassResponse create(SchoolClassRequest r) {
        if (repo.existsBySchoolNameIgnoreCaseAndGovernorateIgnoreCaseAndClassNameIgnoreCase(
                r.schoolName().trim(), r.governorate().trim(), r.className().trim())) {
            throw new ResponseStatusException(HttpStatus.CONFLICT, DUPLICATE);
        }
        return save(new SchoolClass(), r);
    }

    public SchoolClassResponse update(Long id, SchoolClassRequest r) {
        SchoolClass existing = get(id);
        if (repo.existsBySchoolNameIgnoreCaseAndGovernorateIgnoreCaseAndClassNameIgnoreCaseAndIdNot(
                r.schoolName().trim(), r.governorate().trim(), r.className().trim(), id)) {
            throw new ResponseStatusException(HttpStatus.CONFLICT, DUPLICATE);
        }
        return save(existing, r);
    }

    public void delete(Long id) {
        repo.delete(get(id));
    }

    private SchoolClass get(Long id) {
        return repo.findById(id).orElseThrow(() ->
                new ResponseStatusException(HttpStatus.NOT_FOUND, "Class " + id + " not found"));
    }

    private SchoolClassResponse save(SchoolClass c, SchoolClassRequest r) {
        c.setSchoolName(r.schoolName().trim());
        c.setGovernorate(r.governorate().trim());
        c.setClassName(r.className().trim());
        c.setStudentCount(r.studentCount());
        return SchoolClassResponse.from(repo.save(c));
    }
}