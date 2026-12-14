package be.pxl.activity.service;
import be.pxl.activity.api.dto.AppearanceDTO;
import be.pxl.activity.api.dto.AppearanceRequest;
import be.pxl.activity.api.dto.FigureAppearancesDTO;
import java.util.List;
public interface AppearanceService {
    AppearanceDTO registerAppearance(AppearanceRequest request, String authenticatedEmail);
    List<FigureAppearancesDTO> getAllAppearancesGroupedByFigure();
    void deleteAppearance(Long appearanceId, String authenticatedEmail);
}