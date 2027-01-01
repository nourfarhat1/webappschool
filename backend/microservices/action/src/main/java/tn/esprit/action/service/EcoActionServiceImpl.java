package tn.esprit.action.service;

import feign.FeignException;
import org.springframework.http.HttpStatus;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;
import org.springframework.web.server.ResponseStatusException;
import tn.esprit.action.ActionEventPublisher;
import tn.esprit.action.client.SchoolClient;
import tn.esprit.action.dto.EcoActionRequest;
import tn.esprit.action.dto.EcoActionResponse;
import tn.esprit.action.entities.ActionCategory;
import tn.esprit.action.entities.EcoAction;
import tn.esprit.action.repository.EcoActionRepository;

import java.time.LocalDate;
import java.util.List;

@Service
public class EcoActionServiceImpl implements EcoActionService {

    private final EcoActionRepository repository;
    private final ActionEventPublisher publisher;
    private final SchoolClient schoolClient;

    public EcoActionServiceImpl(EcoActionRepository repository, ActionEventPublisher publisher,
                                SchoolClient schoolClient) {
        this.repository = repository;
        this.publisher = publisher;
        this.schoolClient = schoolClient;
    }

    @Override
    public EcoActionResponse create(EcoActionRequest request) {
        checkClassExists(request.classroomId());
        EcoAction action = new EcoAction();
        apply(action, request);
        EcoAction saved = repository.save(action);

        try {
            publisher.publishActionCreated(
                    "EcoAction#" + saved.getId() + " " + saved.getCategory()
                            + " classroom=" + saved.getClassroomId()
                            + " points=" + saved.getPointsEarned());
        } catch (Exception e) {
            System.out.println("[ACTION] Saved, but RabbitMQ publish failed: " + e.getMessage());
        }
        return toResponse(saved);
    }

    @Override
    public List<EcoActionResponse> getAll() {
        return repository.findAll().stream().map(this::toResponse).toList();
    }

    @Override
    public EcoActionResponse getById(Long id) {
        return toResponse(findOrThrow(id));
    }

    @Override
    @Transactional
    public EcoActionResponse update(Long id, EcoActionRequest request) {
        EcoAction existing = findOrThrow(id);
        checkClassExists(request.classroomId());
        apply(existing, request);
        return toResponse(repository.save(existing));
    }

    @Override
    public void delete(Long id) {
        repository.delete(findOrThrow(id));
    }

    @Override
    public List<EcoActionResponse> getByClassroomId(Long classroomId) {
        return repository.findByClassroomId(classroomId).stream().map(this::toResponse).toList();
    }

    @Override
    public List<EcoActionResponse> getByCategory(ActionCategory category) {
        return repository.findByCategory(category).stream().map(this::toResponse).toList();
    }

    private void checkClassExists(Long id) {
        try {
            schoolClient.findClass(id);
        } catch (FeignException.NotFound e) {
            throw new ResponseStatusException(HttpStatus.BAD_REQUEST, "Class " + id + " does not exist");
        } catch (FeignException e) {
            throw new ResponseStatusException(HttpStatus.SERVICE_UNAVAILABLE,
                    "School service is unavailable, try again later");
        }
    }

    private EcoAction findOrThrow(Long id) {
        return repository.findById(id)
                .orElseThrow(() -> new ResponseStatusException(
                        HttpStatus.NOT_FOUND, "Action not found with id: " + id));
    }

    private void apply(EcoAction action, EcoActionRequest r) {
        action.setClassroomId(r.classroomId());
        action.setLoggedById(r.loggedById());
        action.setCategory(r.category());
        action.setDescription(r.description());
        action.setPointsEarned(r.pointsEarned());
        action.setActionDate(r.actionDate() != null ? r.actionDate() : LocalDate.now());
    }

    private EcoActionResponse toResponse(EcoAction a) {
        return new EcoActionResponse(
                a.getId(), a.getClassroomId(), a.getLoggedById(), a.getCategory(),
                a.getDescription(), a.getPointsEarned(), a.getActionDate());
    }
}