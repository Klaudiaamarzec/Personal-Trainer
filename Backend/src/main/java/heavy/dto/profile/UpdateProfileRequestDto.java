package heavy.dto.profile;

import jakarta.validation.constraints.Email;

public record UpdateProfileRequestDto(
        @Email String email,
        String phoneNumber,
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
