package be.pxl.activity.service.impl;
import be.pxl.activity.api.dto.UserDTO;
import be.pxl.activity.api.dto.UserRequest;
import be.pxl.activity.api.dto.UserStatsDTO;
import be.pxl.activity.api.dto.UserUpdateRequest;
import be.pxl.activity.domain.Appearance;
import be.pxl.activity.domain.User;
import be.pxl.activity.exception.ForbiddenActionException;
import be.pxl.activity.exception.InvalidInputException;
import be.pxl.activity.exception.ResourceNotFoundException;
import be.pxl.activity.repository.AppearanceRepository;
import be.pxl.activity.repository.UserRepository;
import be.pxl.activity.service.AppearanceStatisticsCalculator;
import be.pxl.activity.service.UserService;
import org.springframework.security.crypto.password.PasswordEncoder;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;
import java.util.List;
@Service
public class UserServiceImpl implements UserService {
    private final UserRepository userRepository;
    private final AppearanceRepository appearanceRepository;
    private final PasswordEncoder passwordEncoder;
    private final AppearanceStatisticsCalculator statisticsCalculator;
    public UserServiceImpl(UserRepository userRepository,
                           AppearanceRepository appearanceRepository,
                           PasswordEncoder passwordEncoder,
                           AppearanceStatisticsCalculator statisticsCalculator) {
        this.userRepository = userRepository;
        this.appearanceRepository = appearanceRepository;
        this.passwordEncoder = passwordEncoder;
        this.statisticsCalculator = statisticsCalculator;
    }
    @Override
    @Transactional
    public UserDTO registerUser(UserRequest request) {
        if (userRepository.existsByEmail(request.getEmail())) {
            throw new InvalidInputException("Email is already in use: " +
                    request.getEmail());
        }
        User user = new User(
                request.getUsername(),
                request.getEmail(),
                passwordEncoder.encode(request.getPassword())
        );
        User savedUser = userRepository.save(user);
        return new UserDTO(savedUser);
    }
    @Override
    @Transactional
    public UserDTO updateUser(Long id, UserUpdateRequest request, String authenticatedEmail) {
        User loggedInUser = userRepository.findByEmail(authenticatedEmail)
                .orElseThrow(() -> new ResourceNotFoundException("User", "email", authenticatedEmail));

        if (!loggedInUser.getId().equals(id)) {
            throw new ForbiddenActionException("You are not allowed to update another user's profile");
        }

        boolean hasEmail = request.getEmail() != null;
        boolean hasPassword = request.getPassword() != null;

        if (!hasEmail && !hasPassword) {
            throw new InvalidInputException("At least one field (email or password) must be provided");
        }

        if (hasEmail) {
            if (request.getEmail().isBlank()) {
                throw new InvalidInputException("Email cannot be blank");
            }
            if (!request.getEmail().equals(loggedInUser.getEmail())
                    && userRepository.existsByEmail(request.getEmail())) {
                throw new InvalidInputException("Email is already in use: " + request.getEmail());
            }
            loggedInUser.setEmail(request.getEmail());
        }

        if (hasPassword) {
            if (request.getPassword().isBlank()) {
                throw new InvalidInputException("Password cannot be blank");
            }
            loggedInUser.setPassword(passwordEncoder.encode(request.getPassword()));
        }

        User updatedUser = userRepository.save(loggedInUser);
        return new UserDTO(updatedUser);
    }

    @Override
    @Transactional(readOnly = true)
    public UserStatsDTO getUserStatistics(String authenticatedEmail) {
        User user = userRepository.findByEmail(authenticatedEmail)
                .orElseThrow(() -> new ResourceNotFoundException("User", "email", authenticatedEmail));

        List<Appearance> appearances = appearanceRepository.findByUserId(user.getId());
        return statisticsCalculator.calculateStats(appearances);
    }
}