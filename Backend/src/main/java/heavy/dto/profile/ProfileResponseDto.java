package heavy.dto.profile;

import heavy.enums.UserRole;

public record ProfileResponseDto(
        Long userId,
        String userName,
        String email,
        String phoneNumber,
        UserRole role,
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
