package heavy.service;

import heavy.entity.Customer;
import heavy.entity.SportsFacility;
import heavy.entity.Trainer;
import heavy.entity.User;
import heavy.enums.UserRole;
import heavy.repository.CustomerRepository;
import heavy.repository.SportsFacilityRepository;
import heavy.repository.TrainerRepository;
import heavy.repository.UserRepository;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;
import org.springframework.security.crypto.bcrypt.BCryptPasswordEncoder;
import org.springframework.security.crypto.password.PasswordEncoder;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;
import org.springframework.util.StringUtils;

import java.util.Optional;
import java.util.UUID;

@Service
@Transactional(readOnly = true)
public class ProfileService {

    private final UserRepository userRepository;
    private final CustomerRepository customerRepository;
    private final TrainerRepository trainerRepository;
    private final SportsFacilityRepository sportsFacilityRepository;
    private final PasswordEncoder passwordEncoder = new BCryptPasswordEncoder();

    public ProfileService(
            UserRepository userRepository,
            CustomerRepository customerRepository,
            TrainerRepository trainerRepository,
            SportsFacilityRepository sportsFacilityRepository
    ) {
        this.userRepository = userRepository;
        this.customerRepository = customerRepository;
        this.trainerRepository = trainerRepository;
        this.sportsFacilityRepository = sportsFacilityRepository;
    }

    @Transactional
    public AuthResponse register(RegisterRequest request) {
        validateRegisterRequest(request);

        if (userRepository.findByUserName(request.userName()).isPresent()) {
            throw new IllegalArgumentException("Username already exists.");
        }
        if (userRepository.findByEmail(request.email()).isPresent()) {
            throw new IllegalArgumentException("Email already exists.");
        }

        User user = new User();
        user.setUserName(request.userName().trim());
        user.setEmail(request.email().trim().toLowerCase());
        user.setPassword(passwordEncoder.encode(request.password()));
        user.setPhoneNumber(normalizeOptional(request.phoneNumber()));
        user.setRole(request.role());
        User savedUser = userRepository.save(user);

        switch (savedUser.getRole()) {
            case CUSTOMER -> createCustomerProfile(savedUser, request);
            case TRAINER -> createTrainerProfile(savedUser, request);
            case SPORTS_FACILITY -> createSportsFacilityProfile(savedUser, request);
        }

        return new AuthResponse(
                UUID.randomUUID().toString(),
                mapToProfile(savedUser)
        );
    }

    public AuthResponse login(LoginRequest request) {
        if (request == null || !StringUtils.hasText(request.login()) || !StringUtils.hasText(request.password())) {
            throw new IllegalArgumentException("Login and password are required.");
        }

        User user = findByLogin(request.login())
                .orElseThrow(() -> new IllegalArgumentException("Invalid credentials."));

        if (!passwordEncoder.matches(request.password(), user.getPassword())) {
            throw new IllegalArgumentException("Invalid credentials.");
        }

        return new AuthResponse(
                UUID.randomUUID().toString(),
                mapToProfile(user)
        );
    }

    public ProfileResponse getProfileByUserId(Long userId) {
        if (userId == null) {
            throw new IllegalArgumentException("User id is required.");
        }
        User user = userRepository.findById(userId)
                .orElseThrow(() -> new IllegalArgumentException("User not found."));
        return mapToProfile(user);
    }

    public ProfileResponse getProfileByLogin(String login) {
        if (!StringUtils.hasText(login)) {
            throw new IllegalArgumentException("Login is required.");
        }
        User user = findByLogin(login)
                .orElseThrow(() -> new IllegalArgumentException("User not found."));
        return mapToProfile(user);
    }

    public Page<ProfileResponse> searchAdvanced(AdvancedSearchRequest request, Pageable pageable) {
        validateAdvancedSearchRequest(request, pageable);

        return userRepository.searchAdvanced(
                normalizeOptional(request.search()),
                request.role() != null ? request.role().name() : null,
                normalizeOptional(request.country()),
                normalizeOptional(request.city()),
                request.hasCertificate(),
                request.minExperience(),
                request.maxExperience(),
                request.minRating(),
                normalizeOptional(request.facilityName()),
                pageable
        ).map(this::mapToProfile);
    }

    @Transactional
    public ProfileResponse updateProfile(UpdateProfileRequest request) {
        if (request == null || request.userId() == null) {
            throw new IllegalArgumentException("User id is required.");
        }

        User user = userRepository.findById(request.userId())
                .orElseThrow(() -> new IllegalArgumentException("User not found."));

        if (StringUtils.hasText(request.email())) {
            String normalizedEmail = request.email().trim().toLowerCase();
            userRepository.findByEmail(normalizedEmail)
                    .filter(existing -> !existing.getId().equals(user.getId()))
                    .ifPresent(existing -> {
                        throw new IllegalArgumentException("Email already exists.");
                    });
            user.setEmail(normalizedEmail);
        }

        if (StringUtils.hasText(request.phoneNumber())) {
            user.setPhoneNumber(request.phoneNumber().trim());
        }

        userRepository.save(user);

        switch (user.getRole()) {
            case CUSTOMER -> updateCustomerProfile(user, request);
            case TRAINER -> updateTrainerProfile(user, request);
            case SPORTS_FACILITY -> updateSportsFacilityProfile(user, request);
        }

        return mapToProfile(user);
    }

    @Transactional
    public void changePassword(ChangePasswordRequest request) {
        if (request == null || request.userId() == null) {
            throw new IllegalArgumentException("User id is required.");
        }
        if (!StringUtils.hasText(request.currentPassword()) || !StringUtils.hasText(request.newPassword())) {
            throw new IllegalArgumentException("Current and new password are required.");
        }
        if (request.newPassword().length() < 8) {
            throw new IllegalArgumentException("New password must have at least 8 characters.");
        }

        User user = userRepository.findById(request.userId())
                .orElseThrow(() -> new IllegalArgumentException("User not found."));

        if (!passwordEncoder.matches(request.currentPassword(), user.getPassword())) {
            throw new IllegalArgumentException("Current password is invalid.");
        }

        user.setPassword(passwordEncoder.encode(request.newPassword()));
        userRepository.save(user);
    }

    private Optional<User> findByLogin(String login) {
        String normalized = login.trim();
        return normalized.contains("@")
                ? userRepository.findByEmail(normalized.toLowerCase())
                : userRepository.findByUserName(normalized);
    }

    private void validateRegisterRequest(RegisterRequest request) {
        if (request == null) {
            throw new IllegalArgumentException("Request is required.");
        }
        if (!StringUtils.hasText(request.userName())) {
            throw new IllegalArgumentException("Username is required.");
        }
        if (!StringUtils.hasText(request.email())) {
            throw new IllegalArgumentException("Email is required.");
        }
        if (!StringUtils.hasText(request.password()) || request.password().length() < 8) {
            throw new IllegalArgumentException("Password must have at least 8 characters.");
        }
        if (request.role() == null) {
            throw new IllegalArgumentException("Role is required.");
        }
        if (request.role() == UserRole.SPORTS_FACILITY && !StringUtils.hasText(request.facilityName())) {
            throw new IllegalArgumentException("Facility name is required for SPORTS_FACILITY role.");
        }
    }

    private void validateAdvancedSearchRequest(AdvancedSearchRequest request, Pageable pageable) {
        if (request == null) {
            throw new IllegalArgumentException("Search request is required.");
        }
        if (pageable == null) {
            throw new IllegalArgumentException("Page settings are required.");
        }
        if (request.minExperience() != null && request.maxExperience() != null
                && request.minExperience() > request.maxExperience()) {
            throw new IllegalArgumentException("minExperience cannot be greater than maxExperience.");
        }
        if (request.minRating() != null && (request.minRating() < 0f || request.minRating() > 5f)) {
            throw new IllegalArgumentException("minRating must be between 0 and 5.");
        }
    }

    private void createCustomerProfile(User user, RegisterRequest request) {
        Customer customer = new Customer();
        customer.setUser(user);
        customer.setFirstName(normalizeOptional(request.firstName()));
        customer.setLastName(normalizeOptional(request.lastName()));
        customerRepository.save(customer);
    }

    private void createTrainerProfile(User user, RegisterRequest request) {
        Trainer trainer = new Trainer();
        trainer.setUser(user);
        trainer.setFirstName(normalizeOptional(request.firstName()));
        trainer.setLastName(normalizeOptional(request.lastName()));
        trainer.setCity(normalizeOptional(request.city()));
        trainer.setCountry(normalizeOptional(request.country()));
        trainer.setBio(normalizeOptional(request.bio()));
        trainer.setExperience(request.experience());
        trainer.setHasCertificate(Boolean.TRUE.equals(request.hasCertificate()));
        trainerRepository.save(trainer);
    }

    private void createSportsFacilityProfile(User user, RegisterRequest request) {
        SportsFacility facility = new SportsFacility();
        facility.setUser(user);
        facility.setName(request.facilityName().trim());
        facility.setDescription(normalizeOptional(request.facilityDescription()));
        facility.setWebsite(normalizeOptional(request.facilityWebsite()));
        sportsFacilityRepository.save(facility);
    }

    private void updateCustomerProfile(User user, UpdateProfileRequest request) {
        customerRepository.findById(user.getId()).ifPresent(customer -> {
            if (request.firstName() != null) {
                customer.setFirstName(normalizeOptional(request.firstName()));
            }
            if (request.lastName() != null) {
                customer.setLastName(normalizeOptional(request.lastName()));
            }
            customerRepository.save(customer);
        });
    }

    private void updateTrainerProfile(User user, UpdateProfileRequest request) {
        trainerRepository.findById(user.getId()).ifPresent(trainer -> {
            if (request.firstName() != null) {
                trainer.setFirstName(normalizeOptional(request.firstName()));
            }
            if (request.lastName() != null) {
                trainer.setLastName(normalizeOptional(request.lastName()));
            }
            if (request.city() != null) {
                trainer.setCity(normalizeOptional(request.city()));
            }
            if (request.country() != null) {
                trainer.setCountry(normalizeOptional(request.country()));
            }
            if (request.bio() != null) {
                trainer.setBio(normalizeOptional(request.bio()));
            }
            if (request.experience() != null) {
                trainer.setExperience(request.experience());
            }
            if (request.hasCertificate() != null) {
                trainer.setHasCertificate(request.hasCertificate());
            }
            trainerRepository.save(trainer);
        });
    }

    private void updateSportsFacilityProfile(User user, UpdateProfileRequest request) {
        sportsFacilityRepository.findById(user.getId()).ifPresent(facility -> {
            if (request.facilityName() != null) {
                if (!StringUtils.hasText(request.facilityName())) {
                    throw new IllegalArgumentException("Facility name cannot be blank.");
                }
                facility.setName(request.facilityName().trim());
            }
            if (request.facilityDescription() != null) {
                facility.setDescription(normalizeOptional(request.facilityDescription()));
            }
            if (request.facilityWebsite() != null) {
                facility.setWebsite(normalizeOptional(request.facilityWebsite()));
            }
            sportsFacilityRepository.save(facility);
        });
    }

    private ProfileResponse mapToProfile(User user) {
        String firstName = null;
        String lastName = null;
        String city = null;
        String country = null;
        String bio = null;
        Integer experience = null;
        Boolean hasCertificate = null;
        String facilityName = null;
        String facilityDescription = null;
        String facilityWebsite = null;

        if (user.getRole() == UserRole.CUSTOMER) {
            Customer customer = customerRepository.findById(user.getId()).orElse(null);
            if (customer != null) {
                firstName = customer.getFirstName();
                lastName = customer.getLastName();
            }
        } else if (user.getRole() == UserRole.TRAINER) {
            Trainer trainer = trainerRepository.findById(user.getId()).orElse(null);
            if (trainer != null) {
                firstName = trainer.getFirstName();
                lastName = trainer.getLastName();
                city = trainer.getCity();
                country = trainer.getCountry();
                bio = trainer.getBio();
                experience = trainer.getExperience();
                hasCertificate = trainer.getHasCertificate();
            }
        } else if (user.getRole() == UserRole.SPORTS_FACILITY) {
            SportsFacility facility = sportsFacilityRepository.findById(user.getId()).orElse(null);
            if (facility != null) {
                facilityName = facility.getName();
                facilityDescription = facility.getDescription();
                facilityWebsite = facility.getWebsite();
            }
        }

        return new ProfileResponse(
                user.getId(),
                user.getUserName(),
                user.getEmail(),
                user.getPhoneNumber(),
                user.getRole(),
                firstName,
                lastName,
                city,
                country,
                bio,
                experience,
                hasCertificate,
                facilityName,
                facilityDescription,
                facilityWebsite
        );
    }

    private String normalizeOptional(String value) {
        return StringUtils.hasText(value) ? value.trim() : null;
    }

    public record RegisterRequest(
            String userName,
            String email,
            String password,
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

    public record LoginRequest(
            String login,
            String password
    ) {
    }

    public record UpdateProfileRequest(
            Long userId,
            String email,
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

    public record ChangePasswordRequest(
            Long userId,
            String currentPassword,
            String newPassword
    ) {
    }

    public record AdvancedSearchRequest(
            String search,
            UserRole role,
            String country,
            String city,
            Boolean hasCertificate,
            Integer minExperience,
            Integer maxExperience,
            Float minRating,
            String facilityName
    ) {
    }

    public record AuthResponse(
            String sessionToken,
            ProfileResponse profile
    ) {
    }

    public record ProfileResponse(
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
}
