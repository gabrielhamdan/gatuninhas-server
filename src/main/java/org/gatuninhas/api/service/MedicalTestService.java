package org.gatuninhas.api.service;

import java.io.IOException;
import java.io.InputStream;
import java.io.UncheckedIOException;
import java.util.Set;
import java.util.UUID;

import org.apache.tika.Tika;
import org.gatuninhas.api.dto.CreateMedicalTestRequest;
import org.gatuninhas.api.dto.MedicalTestDetailRequest;
import org.gatuninhas.api.dto.MedicalTestDetailResponse;
import org.gatuninhas.api.dto.StoredFile;
import org.gatuninhas.api.model.MedicalTest;
import org.gatuninhas.api.repository.KittyClinicalHistoryRepository;
import org.gatuninhas.api.repository.KittyRepository;
import org.gatuninhas.api.repository.MedicalTestRepository;
import org.gatuninhas.api.repository.TestTypeRepository;
import org.gatuninhas.api.storage.FileStorage;
import org.springframework.core.io.Resource;
import org.springframework.http.MediaType;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;
import org.springframework.web.multipart.MultipartFile;

import jakarta.persistence.EntityNotFoundException;
import lombok.RequiredArgsConstructor;

@Service
@RequiredArgsConstructor
public class MedicalTestService {

    private static final String DOCUMENTS_FOLDER = "medical-test-documents";
    private static final Set<String> DOCUMENT_TYPES = Set.of("application/pdf", "image/jpeg", "image/png");
    private static final Tika TIKA = new Tika();

    private final KittyClinicalHistoryRepository kittyClinicalHistoryRepository;
    
    private final MedicalTestRepository medicalTestRepository;
    
    private final TestTypeRepository testTypeRepository;
    
    private final FileStorage fileStorage;
    
    private final KittyRepository kittyRepository;

    @Transactional
    public MedicalTestDetailResponse create(CreateMedicalTestRequest request) {
        var history = kittyClinicalHistoryRepository.findById(request.historyId()).orElseThrow(EntityNotFoundException::new);
        var testType = testTypeRepository.findById(request.testTypeId()).orElseThrow(EntityNotFoundException::new);

        var test = MedicalTest.builder()
                .clinicalHistory(history)
                .testType(testType)
                .testDate(request.testDate())
                .build();

        test = medicalTestRepository.save(test);

        if (request.attachment() != null && !request.attachment().isEmpty())
            attachDocument(test, request.attachment());
        
        kittyRepository.touch(history.getKitty().getId());
        return MedicalTestDetailResponse.of(test);
    }

    @Transactional
    public MedicalTestDetailResponse update(MedicalTestDetailRequest request) {
        var test = medicalTestRepository.findById(request.id()).orElseThrow(EntityNotFoundException::new);
        var testType = testTypeRepository.findById(request.testTypeId()).orElseThrow(EntityNotFoundException::new);

        test.setTestType(testType);
        test.setTestDate(request.testDate());

        kittyRepository.touch(test.getClinicalHistory().getKitty().getId());
        return MedicalTestDetailResponse.of(medicalTestRepository.save(test));
    }

    @Transactional
    public void delete(UUID id) {
        var test = medicalTestRepository.findById(id).orElseThrow(EntityNotFoundException::new);
        String key = test.getAttachment();

        kittyRepository.touch(test.getClinicalHistory().getKitty().getId());
        medicalTestRepository.delete(test);

        if (key != null)
            fileStorage.delete(DOCUMENTS_FOLDER, key);
    }

    @Transactional
    public void saveDocument(UUID id, MultipartFile file) {
        var test = medicalTestRepository.findById(id).orElseThrow(EntityNotFoundException::new);

        kittyRepository.touch(test.getClinicalHistory().getKitty().getId());
        attachDocument(test, file);
    }

    @Transactional
    public void deleteDocument(UUID id) {
        var test = medicalTestRepository.findById(id).orElseThrow(EntityNotFoundException::new);

        if (test.getAttachment() == null)
            return;

        String key = test.getAttachment();
        test.setAttachment(null);
        medicalTestRepository.save(test);

        kittyRepository.touch(test.getClinicalHistory().getKitty().getId());
        fileStorage.delete(DOCUMENTS_FOLDER, key);
    }

    @Transactional(readOnly = true)
    public StoredFile loadDocument(UUID id) {
        var test = medicalTestRepository.findById(id).orElseThrow(EntityNotFoundException::new);

        if (test.getAttachment() == null)
            throw new EntityNotFoundException();

        Resource resource = fileStorage.load(DOCUMENTS_FOLDER, test.getAttachment());

        try (InputStream in = resource.getInputStream()) {
            return new StoredFile(resource, MediaType.parseMediaType(TIKA.detect(in)));
        } catch (IOException e) {
            throw new UncheckedIOException(e);
        }
    }

    private void attachDocument(MedicalTest test, MultipartFile file) {
        String oldKey = test.getAttachment();

        test.setAttachment(fileStorage.save(DOCUMENTS_FOLDER, file, DOCUMENT_TYPES));
        medicalTestRepository.save(test);

        if (oldKey != null)
            fileStorage.delete(DOCUMENTS_FOLDER, oldKey);
    }
}