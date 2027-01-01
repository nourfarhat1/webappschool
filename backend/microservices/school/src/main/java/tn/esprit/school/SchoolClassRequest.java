package tn.esprit.school;

import io.swagger.v3.oas.annotations.media.Schema;
import jakarta.validation.constraints.*;

public record SchoolClassRequest(
        @Schema(example = "Lycee Pilote") @NotBlank @Size(max = 100) String schoolName,
        @Schema(example = "Tunis") @NotBlank @Size(max = 50) String governorate,
        @Schema(example = "4eme A") @NotBlank @Size(max = 50) String className,
        @Schema(example = "28") @NotNull @Min(1) @Max(50) Integer studentCount) {
}