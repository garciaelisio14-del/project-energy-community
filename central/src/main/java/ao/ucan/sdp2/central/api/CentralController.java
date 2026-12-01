package ao.ucan.sdp2.central.api;

import ao.ucan.sdp2.central.domain.EnergyState;
import org.springframework.http.HttpStatus;
import org.springframework.web.bind.annotation.*;
import org.springframework.web.server.ResponseStatusException;

@RestController
@RequestMapping("/api/central")
public class CentralController {

    private final EnergyState state;

    public CentralController(EnergyState state) {
        this.state = state;
    }

    @GetMapping("/status")
    public EnergyState.Snapshot status() {
        return state.snapshot();
    }

    /** Demonstração: reduz ou aumenta a produção (0 = sem produção, 1 = máximo). */
    @PutMapping("/production-factor")
    public EnergyState.Snapshot setProductionFactor(@RequestParam double value) {
        try {
            state.setProductionFactor(value);
        } catch (IllegalArgumentException e) {
            throw new ResponseStatusException(HttpStatus.BAD_REQUEST, e.getMessage());
        }
        return state.snapshot();
    }
}