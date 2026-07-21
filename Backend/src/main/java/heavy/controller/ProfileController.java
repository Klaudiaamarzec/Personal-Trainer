package heavy.controller;

import heavy.dto.profile.AuthResponseDto;
import heavy.dto.profile.ChangePasswordRequestDto;
import heavy.dto.profile.LoginRequestDto;
import heavy.dto.profile.ProfileResponseDto;
import heavy.dto.profile.RegisterRequestDto;
import heavy.dto.profile.UpdateProfileRequestDto;
import heavy.service.ProfileService;
import jakarta.validation.Valid;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;

@RestController
@RequestMapping("/api/profile")
public class ProfileController {

    private final ProfileService profileService;

    public ProfileController(ProfileService profileService) {
        this.profileService = profileService;
    }

    @PostMapping("/register")
    public ResponseEntity<AuthResponseDto> register(@Valid @RequestBody RegisterRequestDto request) {
        var response = profileService.register(new ProfileService.RegisterRequest(
                request.userName(),
                request.email(),
                request.password(),
                request.phoneNumber(),
                request.role(),
                request.firstName(),
                request.lastName(),
                request.city(),
                request.country(),
                request.bio(),
                request.experience(),
                request.hasCertificate(),
                request.facilityName(),
                request.facilityDescription(),
                request.facilityWebsite()
        ));

        return ResponseEntity.status(HttpStatus.CREATED).body(toAuthResponseDto(response));
    }

    @PostMapping("/login")
    public AuthResponseDto login(@Valid @RequestBody LoginRequestDto request) {
        var response = profileService.login(new ProfileService.LoginRequest(
                request.login(),
                request.password()
        ));
        return toAuthResponseDto(response);
    }

    @GetMapping("/{userId}")
    public ProfileResponseDto getProfileByUserId(@PathVariable Long userId) {
        return toProfileResponseDto(profileService.getProfileByUserId(userId));
    }

    @GetMapping("/by-login")
    public ProfileResponseDto getProfileByLogin(@RequestParam String login) {
        return toProfileResponseDto(profileService.getProfileByLogin(login));
    }

    @PatchMapping("/{userId}")
    public ProfileResponseDto updateProfile(
            @PathVariable Long userId,
            @Valid @RequestBody UpdateProfileRequestDto request
    ) {
        var response = profileService.updateProfile(new ProfileService.UpdateProfileRequest(
                userId,
                request.email(),
                request.phoneNumber(),
                request.firstName(),
                request.lastName(),
                request.city(),
                request.country(),
                request.bio(),
                request.experience(),
                request.hasCertificate(),
                request.facilityName(),
                request.facilityDescription(),
                request.facilityWebsite()
        ));
        return toProfileResponseDto(response);
    }

    @PatchMapping("/{userId}/password")
    @ResponseStatus(HttpStatus.NO_CONTENT)
    public void changePassword(
            @PathVariable Long userId,
            @Valid @RequestBody ChangePasswordRequestDto request
    ) {
        profileService.changePassword(new ProfileService.ChangePasswordRequest(
                userId,
                request.currentPassword(),
                request.newPassword()
        ));
    }

    private AuthResponseDto toAuthResponseDto(ProfileService.AuthResponse source) {
        return new AuthResponseDto(
                source.sessionToken(),
                toProfileResponseDto(source.profile())
        );
    }

    private ProfileResponseDto toProfileResponseDto(ProfileService.ProfileResponse source) {
        return new ProfileResponseDto(
                source.userId(),
                source.userName(),
                source.email(),
                source.phoneNumber(),
                source.role(),
                source.firstName(),
                source.lastName(),
                source.city(),
                source.country(),
                source.bio(),
                source.experience(),
                source.hasCertificate(),
                source.facilityName(),
                source.facilityDescription(),
                source.facilityWebsite()
        );
    }
}
