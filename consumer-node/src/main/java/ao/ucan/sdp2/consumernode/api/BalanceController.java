package ao.ucan.sdp2.consumernode.api;

import ao.ucan.sdp2.consumernode.domain.Balance;
import ao.ucan.sdp2.consumernode.service.NodeService;
import ao.ucan.sdp2.consumernode.service.SimulationClock;
import org.springframework.web.bind.annotation.*;

@RestController
@RequestMapping("/api")
public class BalanceController {

    private final NodeService nodeService;
    private final SimulationClock clock;

    public BalanceController(NodeService nodeService, SimulationClock clock) {
        this.nodeService = nodeService;
        this.clock = clock;
    }

    @GetMapping("/balance")
    public Balance balance() {
        return nodeService.currentBalance();
    }

    /** Demonstração: força a hora da simulação (0-23). -1 volta à hora real. */
    @PutMapping("/simulation/hour")
    public Balance setHour(@RequestParam int value) {
        clock.setOverride(value);
        nodeService.recalculateAndPublish("HOUR_CHANGED");
        return nodeService.currentBalance();
    }
}