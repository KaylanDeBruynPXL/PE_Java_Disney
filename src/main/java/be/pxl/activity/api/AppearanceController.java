package be.pxl.activity.api;
import be.pxl.activity.api.dto.AppearanceDTO;
import be.pxl.activity.api.dto.AppearanceRequest;
import be.pxl.activity.api.dto.FigureAppearancesDTO;
import be.pxl.activity.service.AppearanceService;
import jakarta.validation.Valid;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;
import java.security.Principal;
import java.util.List;
@RestController
@RequestMapping("/disney/appearance")
public class AppearanceController {
    private final AppearanceService appearanceService;
    public AppearanceController(AppearanceService appearanceService) {
        this.appearanceService = appearanceService;
    }
    @PostMapping
    public ResponseEntity<AppearanceDTO> registerAppearance(@RequestBody @Valid AppearanceRequest request, Principal principal) {
        AppearanceDTO created = appearanceService.registerAppearance(request,
                principal.getName());
        return new ResponseEntity<>(created, HttpStatus.CREATED);
    }
    @GetMapping
    public ResponseEntity<List<FigureAppearancesDTO>> getAllAppearances() {
        return ResponseEntity.ok(appearanceService.getAllAppearancesGroupedByFigure());
    }
    @DeleteMapping("/{id}")
    public ResponseEntity<Void> deleteAppearance(@PathVariable Long id, Principal principal)
    {
        appearanceService.deleteAppearance(id, principal.getName());
        return ResponseEntity.ok().build();
    }
}