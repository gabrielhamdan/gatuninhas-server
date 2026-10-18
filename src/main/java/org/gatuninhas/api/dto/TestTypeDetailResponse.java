package org.gatuninhas.api.dto;

import java.util.UUID;

import org.gatuninhas.api.model.TestType;

public record TestTypeDetailResponse(UUID id, String name) {

    public TestTypeDetailResponse(TestType testType) {
        this(testType.getId(), testType.getName());
    }

    public static TestTypeDetailResponse of(TestType testType) {
        return new TestTypeDetailResponse(testType);
    }

}