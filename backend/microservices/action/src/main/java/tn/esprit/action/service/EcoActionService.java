package tn.esprit.action.service;

import tn.esprit.action.dto.EcoActionRequest;
import tn.esprit.action.dto.EcoActionResponse;
import tn.esprit.action.entities.ActionCategory;

import java.util.List;

public interface EcoActionService {
    EcoActionResponse create(EcoActionRequest request);
    List<EcoActionResponse> getAll();
    EcoActionResponse getById(Long id);
    EcoActionResponse update(Long id, EcoActionRequest request);
    void delete(Long id);
    List<EcoActionResponse> getByClassroomId(Long classroomId);
    List<EcoActionResponse> getByCategory(ActionCategory category);
}