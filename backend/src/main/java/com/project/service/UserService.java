package com.project.service;

import com.project.dto.request.AdminCreateUserRequest;
import com.project.dto.request.UserStatusUpdateRequest;
import com.project.dto.response.UserResponse;
import com.project.entity.Provider;
import com.project.entity.Role;
import com.project.entity.User;
import com.project.exception.BusinessRuleException;
import com.project.exception.ResourceNotFoundException;
import com.project.exception.UnauthorizedOperationException;
import com.project.mongo.UserProfileImageDocument;
import com.project.mongo.UserProfileImageRepository;
import com.project.repository.ProviderRepository;
import com.project.repository.UserRepository;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.security.core.Authentication;
import org.springframework.security.core.context.SecurityContextHolder;
import org.springframework.security.crypto.password.PasswordEncoder;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;
import org.springframework.web.multipart.MultipartFile;

import java.io.IOException;
import java.time.Instant;
import java.util.List;
import java.util.stream.Collectors;

@Service
@RequiredArgsConstructor
@Slf4j
public class UserService {

    private final UserRepository userRepository;
    private final ProviderRepository providerRepository;
    private final UserProfileImageRepository profileImageRepository;
    private final PasswordEncoder passwordEncoder;

    @Transactional(readOnly = true)
    public UserResponse getCurrentProfile() {
        User user = currentUser();
        return toResponse(user);
    }

    @Transactional
    public UserResponse createUserByAdmin(AdminCreateUserRequest request) {
        if (userRepository.existsByEmail(request.getEmail().trim().toLowerCase())) {
            throw new BusinessRuleException("Email already exists");
        }
        Instant now = Instant.now();
        User user = User.builder()
                .email(request.getEmail().trim().toLowerCase())
                .passwordHash(passwordEncoder.encode(request.getPassword()))
                .role(request.getRole())
                .active(true)
                .fullName(request.getFullName().trim())
                .createdAt(now)
                .updatedAt(now)
                .build();
        user = userRepository.save(user);
        if (request.getRole() == Role.PROVIDER) {
            providerRepository.save(Provider.builder()
                    .user(user)
                    .bio("")
                    .specialty("General")
                    .createdAt(now)
                    .build());
            log.info("Created provider profile for user id={}", user.getId());
        }
        log.info("Admin created user id={} role={}", user.getId(), user.getRole());
        return toResponse(user);
    }

    @Transactional
    public UserResponse updateStatus(Long userId, UserStatusUpdateRequest request) {
        User user = userRepository.findById(userId)
                .orElseThrow(() -> new ResourceNotFoundException("User not found"));
        user.setActive(Boolean.TRUE.equals(request.getActive()));
        user.setUpdatedAt(Instant.now());
        userRepository.save(user);
        log.info("User id={} active={}", userId, user.isActive());
        return toResponse(user);
    }

    @Transactional(readOnly = true)
    public List<UserResponse> listUsers() {
        return userRepository.findAll().stream().map(this::toResponse).collect(Collectors.toList());
    }

    @Transactional
    public void saveProfileImage(MultipartFile file) throws IOException {
        if (file.isEmpty()) {
            throw new BusinessRuleException("File is required");
        }
        User user = currentUser();
        String uid = String.valueOf(user.getId());
        UserProfileImageDocument doc = profileImageRepository.findByUserId(uid).orElse(
                UserProfileImageDocument.builder().userId(uid).build());
        doc.setData(file.getBytes());
        doc.setContentType(file.getContentType() != null ? file.getContentType() : "application/octet-stream");
        profileImageRepository.save(doc);
        log.info("Stored profile image in MongoDB for user id={}", user.getId());
    }

    @Transactional(readOnly = true)
    public UserProfileImageDocument getProfileImageForCurrentUser() {
        User user = currentUser();
        return profileImageRepository.findByUserId(String.valueOf(user.getId()))
                .orElseThrow(() -> new ResourceNotFoundException("No profile image"));
    }

    private UserResponse toResponse(User user) {
        boolean hasImg = profileImageRepository.findByUserId(String.valueOf(user.getId())).isPresent();
        return UserResponse.builder()
                .id(user.getId())
                .email(user.getEmail())
                .fullName(user.getFullName())
                .role(user.getRole())
                .active(user.isActive())
                .hasProfileImage(hasImg)
                .build();
    }

    private User currentUser() {
        Authentication auth = SecurityContextHolder.getContext().getAuthentication();
        if (auth == null || !auth.isAuthenticated()) {
            throw new UnauthorizedOperationException("Not authenticated");
        }
        String email = auth.getName();
        return userRepository.findByEmail(email)
                .orElseThrow(() -> new ResourceNotFoundException("User not found"));
    }
}
