package com.aiips.controller;

import com.aiips.dto.response.ApiResponse;
import com.aiips.exception.ValidationException;
import com.aiips.security.CurrentUser;
import com.aiips.service.StorageService;
import io.swagger.v3.oas.annotations.Operation;
import io.swagger.v3.oas.annotations.tags.Tag;
import lombok.RequiredArgsConstructor;
import org.springframework.http.HttpStatus;
import org.springframework.http.MediaType;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;
import org.springframework.web.multipart.MultipartFile;

import java.io.IOException;
import java.util.Map;

/**
 * REST endpoints for uploading and accessing interview audio recordings in Firebase Storage.
 */
@RestController
@RequestMapping("/api/storage")
@RequiredArgsConstructor
@Tag(name = "Storage", description = "Upload and access interview audio recordings")
public class StorageController {

    private final StorageService storageService;

    @PostMapping(value = "/upload", consumes = MediaType.MULTIPART_FORM_DATA_VALUE)
    @Operation(summary = "Upload an interview audio recording")
    public ResponseEntity<ApiResponse<Map<String, String>>> uploadAudio(
            @RequestParam("file") MultipartFile file,
            @RequestParam("sessionId") String sessionId) {
        if (file == null || file.isEmpty()) {
            throw new ValidationException("Audio file must not be empty");
        }
        String uid = CurrentUser.getCurrentUid();
        try {
            Map<String, String> result = storageService.uploadAudio(
                    uid,
                    sessionId,
                    file.getOriginalFilename(),
                    file.getBytes(),
                    file.getContentType()
            );
            return ResponseEntity.status(HttpStatus.CREATED)
                    .body(ApiResponse.success("Audio uploaded successfully", result));
        } catch (IOException ex) {
            throw new ValidationException("Failed to read uploaded audio file: " + ex.getMessage());
        }
    }

    @GetMapping("/url")
    @Operation(summary = "Get a signed download URL for an audio recording")
    public ResponseEntity<ApiResponse<Map<String, String>>> getAudioUrl(@RequestParam("path") String path) {
        String signedUrl = storageService.getAudioUrl(
                path, CurrentUser.getCurrentUid(), CurrentUser.isAdmin());
        return ResponseEntity.ok(ApiResponse.success(Map.of("url", signedUrl)));
    }
}
