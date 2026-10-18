package org.gatuninhas.api.dto;

import java.time.LocalDate;
import java.util.UUID;

import org.springframework.web.multipart.MultipartFile;

import jakarta.validation.constraints.NotNull;

public record CreateMedicalTestRequest(
        @NotNull UUID historyId,
        @NotNull UUID testTypeId,
        @NotNull LocalDate testDate,
        MultipartFile attachment) {
}
