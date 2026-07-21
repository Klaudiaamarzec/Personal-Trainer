package heavy.dto.profile;

import heavy.enums.UserRole;
import jakarta.validation.constraints.Email;
import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.NotNull;
import jakarta.validation.constraints.Size;

public record RegisterRequestDto(
        @NotBlank String userName,
        @NotBlank @Email String email,
        @NotBlank @Size(min = 8) String password,
        String phoneNumber,
        @NotNull UserRole role,
        String firstName,
        String lastName,
        String city,
        String country,
        String bio,
        Integer experience,
        Boolean hasCertificate,
        String facilityName,
        String facilityDescription,
        String facilityWebsite
) {
}
