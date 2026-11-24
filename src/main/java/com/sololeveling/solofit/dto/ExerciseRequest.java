package com.sololeveling.solofit.dto;

import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.Size;

/** Request body for POST /api/exercises. Only name is required. */
public record ExerciseRequest(
    @NotBlank @Size(max = 50) String name,
    @Size(max = 1000) String description,
    @Size(max = 255) String image,
    @Size(max = 255) String video,
    @Size(max = 20) String bodyPart,
    @Size(max = 20) String primaryMuscle,
    @Size(max = 20) String secondaryMuscle) {}