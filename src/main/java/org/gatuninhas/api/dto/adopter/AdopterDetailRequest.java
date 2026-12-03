package org.gatuninhas.api.dto.adopter;

import java.time.LocalDate;
import java.util.UUID;

import org.hibernate.validator.constraints.br.CPF;

import jakarta.validation.constraints.Email;
import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.NotNull;
import jakarta.validation.constraints.Past;

public record AdopterDetailRequest(
        @NotNull UUID id,
        @NotBlank String name,
        @Past LocalDate birthDate,
        @NotBlank String phone,
        @NotBlank String address,
        String instagram,
        @NotBlank @CPF String cpf,
        @NotBlank @Email String email,
        String profession) {
}
