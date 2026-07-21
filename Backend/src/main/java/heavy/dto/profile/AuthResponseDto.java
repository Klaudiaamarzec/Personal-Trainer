package heavy.dto.profile;

public record AuthResponseDto(
        String sessionToken,
        ProfileResponseDto profile
) {
}
