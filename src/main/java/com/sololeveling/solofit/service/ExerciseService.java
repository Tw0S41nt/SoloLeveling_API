package com.sololeveling.solofit.service;

import java.util.List;

import org.springframework.stereotype.Service;

import com.sololeveling.solofit.dto.ExerciseDto;
import com.sololeveling.solofit.mapper.ExerciseMapper;
import com.sololeveling.solofit.repository.ExerciseRepository;
import org.springframework.transaction.annotation.Transactional;
import com.sololeveling.solofit.dto.ExerciseRequest;
import com.sololeveling.solofit.model.Exercise;
import com.sololeveling.solofit.model.Template;

@Service
public class ExerciseService {

  private final ExerciseRepository repository;
  private final ExerciseMapper mapper;

  public ExerciseService(ExerciseRepository repository, ExerciseMapper mapper) {
    this.repository = repository;
    this.mapper = mapper;
  }

  public List<ExerciseDto> findAll() {
    return repository.findAll().stream().map(mapper::toDto).toList();
  }

  public ExerciseDto findById(Integer id) {
    return repository
        .findById(id)
        .map(mapper::toDto)
        .orElseThrow(() -> new org.springframework.web.server.ResponseStatusException(
            org.springframework.http.HttpStatus.NOT_FOUND, "Exercise not found"));
  }

  public List<ExerciseDto> findByName(String name) {
    return repository.findByNameContainingIgnoreCase(name).stream()
        .map(mapper::toDto)
        .toList();
  }

  public List<ExerciseDto> getExerciseByPrimaryMuscle(String primaryMuscle){
    return repository.findByPrimaryMuscleContainingIgnoreCase(primaryMuscle).stream()
            .map((mapper::toDto))
            .toList();
  }

  public List<ExerciseDto> getExerciseBySecondaryMuscle(String secondaryMuscle){
    return repository.findBySecondaryMuscleContainingIgnoreCase(secondaryMuscle).stream()
            .map((mapper::toDto))
            .toList();
  }
  
  /** Saves a new exercise and returns it with its generated id. */
  @Transactional
  public ExerciseDto create(ExerciseRequest request) {
    Exercise exercise = new Exercise();
    exercise.setName(request.name().trim());
    exercise.setDescription(blankToNull(request.description()));
    exercise.setImage(blankToNull(request.image()));
    exercise.setVideo(blankToNull(request.video()));
    exercise.setBodyPart(blankToNull(request.bodyPart()));
    exercise.setPrimaryMuscle(blankToNull(request.primaryMuscle()));
    exercise.setSecondaryMuscle(blankToNull(request.secondaryMuscle()));
    return mapper.toDto(repository.save(exercise));
  }

    /** Deletes an exercise and removes it from any templates that use it. */
  @Transactional
  public void delete(Integer id) {
    Exercise exercise = repository
        .findById(id)
        .orElseThrow(() -> new org.springframework.web.server.ResponseStatusException(
            org.springframework.http.HttpStatus.NOT_FOUND, "Exercise not found"));
    // Template owns the template_exercises join table, so unlink from that side first
    for (Template template : exercise.getTemplates()) {
      template.getExercises().remove(exercise);
    }
    repository.delete(exercise);
  }

  /** Optional text fields: store null instead of empty strings. */
  private static String blankToNull(String value) {
    return value == null || value.isBlank() ? null : value.trim();
  }
}
