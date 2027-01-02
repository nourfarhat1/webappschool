package tn.esprit.tip;

import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.NotNull;
import jakarta.validation.constraints.Size;

public record TipRequest(
        @NotBlank @Size(max = 100) String title,
        @NotBlank @Size(max = 1000) String content,
        @NotNull TipCategory category) {
}
