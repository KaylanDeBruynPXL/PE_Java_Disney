package be.pxl.activity.service.impl;
import be.pxl.activity.api.dto.AppearanceDTO;
import be.pxl.activity.api.dto.AppearanceRequest;
import be.pxl.activity.api.dto.DisneyApiResponse;
import be.pxl.activity.api.dto.FigureAppearancesDTO;
import be.pxl.activity.domain.Appearance;
import be.pxl.activity.domain.User;
import be.pxl.activity.exception.ForbiddenActionException;
import be.pxl.activity.exception.InvalidInputException;
import be.pxl.activity.exception.ResourceNotFoundException;
import be.pxl.activity.repository.AppearanceRepository;
import be.pxl.activity.repository.UserRepository;
import be.pxl.activity.service.AppearanceService;
import be.pxl.activity.service.DisneyApiService;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;
import java.time.LocalDateTime;
import java.time.format.DateTimeParseException;
import java.util.List;
import java.util.Map;
import java.util.stream.Collectors;
@Service
public class AppearanceServiceImpl implements AppearanceService {
    private final AppearanceRepository appearanceRepository;
    private final UserRepository userRepository;
    private final DisneyApiService disneyApiService;
    public AppearanceServiceImpl(AppearanceRepository appearanceRepository,
                                 UserRepository userRepository,
                                 DisneyApiService disneyApiService) {
        this.appearanceRepository = appearanceRepository;
        this.userRepository = userRepository;
        this.disneyApiService = disneyApiService;
    }
    @Override
    @Transactional
    public AppearanceDTO registerAppearance(AppearanceRequest request, String
            authenticatedEmail) {
        User user = userRepository.findByEmail(authenticatedEmail)
                .orElseThrow(() -> new ResourceNotFoundException("User", "email", authenticatedEmail));
        LocalDateTime parsedDateTime = parseOrDefaultDateTime(request.getDateTime());
        String notes = (request.getNotes() == null) ? "" : request.getNotes();
        DisneyApiResponse.DisneyCharacterData characterData =
                disneyApiService.findExactCharacterByName(request.getFigure());
        Appearance appearance = new Appearance(
                characterData.getName(),
                characterData.getId(),
                characterData.getParkAttractions(),
                request.getLatitude(),
                request.getLongitude(),
                parsedDateTime,
                notes
        );
        appearance.setUser(user);

        Appearance savedAppearance = appearanceRepository.save(appearance);
        return new AppearanceDTO(savedAppearance);
    }

    @Override
    @Transactional(readOnly = true)
    public List<FigureAppearancesDTO> getAllAppearancesGroupedByFigure() {
        List<Appearance> appearances = appearanceRepository.findAll();

        Map<Long, List<Appearance>> groupedByDisneyId = appearances.stream()
                .collect(Collectors.groupingBy(Appearance::getDisneyId));

        return groupedByDisneyId.entrySet().stream()
                .map(entry -> {
                    List<Appearance> group = entry.getValue();
                    String figureName = group.get(0).getFigure();
                    List<AppearanceDTO> appearanceDTOs = group.stream()
                            .map(appearance -> new AppearanceDTO(appearance, true))
                            .toList();
                    return new FigureAppearancesDTO(figureName, entry.getKey(), appearanceDTOs);
                })
                .toList();
    }

    @Override
    @Transactional
    public void deleteAppearance(Long appearanceId, String authenticatedEmail) {
        Appearance appearance = appearanceRepository.findById(appearanceId)
                .orElseThrow(() -> new ResourceNotFoundException("Appearance", "id", appearanceId));

        User loggedInUser = userRepository.findByEmail(authenticatedEmail)
                .orElseThrow(() -> new ResourceNotFoundException("User", "email", authenticatedEmail));

        if (!appearance.getUser().getId().equals(loggedInUser.getId())) {
            throw new ForbiddenActionException("You are not allowed to delete another user's appearance");
        }

        appearanceRepository.delete(appearance);
    }

    private LocalDateTime parseOrDefaultDateTime(String dateTime) {
        if (dateTime == null || dateTime.isBlank()) {
            return LocalDateTime.now();
        }
        try {
            return LocalDateTime.parse(dateTime);
        } catch (DateTimeParseException e) {
            throw new InvalidInputException("Invalid dateTime format: " + dateTime);
        }
    }
}