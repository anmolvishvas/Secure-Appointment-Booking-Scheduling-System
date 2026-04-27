package com.project.controller;

import com.project.dto.response.UserResponse;
import com.project.mongo.UserProfileImageDocument;
import com.project.service.UserService;
import io.swagger.v3.oas.annotations.Operation;
import lombok.RequiredArgsConstructor;
import org.springframework.http.HttpHeaders;
import org.springframework.http.MediaType;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;
import org.springframework.web.multipart.MultipartFile;

import java.io.IOException;

@RestController
@RequestMapping("/api/users")
@RequiredArgsConstructor
public class UserController {

    private final UserService userService;

    @GetMapping("/me")
    @Operation(summary = "Current user profile (PostgreSQL; image flag reflects MongoDB)")
    public UserResponse me() {
        return userService.getCurrentProfile();
    }

    @PostMapping(value = "/me/profile-image", consumes = MediaType.MULTIPART_FORM_DATA_VALUE)
    @Operation(summary = "Upload profile image (stored in MongoDB)")
    public ResponseEntity<Void> uploadImage(MultipartFile file) throws IOException {
        userService.saveProfileImage(file);
        return ResponseEntity.accepted().build();
    }

    @GetMapping("/me/profile-image")
    @Operation(summary = "Download profile image from MongoDB")
    public ResponseEntity<byte[]> downloadImage() {
        UserProfileImageDocument doc = userService.getProfileImageForCurrentUser();
        return ResponseEntity.ok()
                .header(HttpHeaders.CONTENT_TYPE, doc.getContentType())
                .body(doc.getData());
    }
}
