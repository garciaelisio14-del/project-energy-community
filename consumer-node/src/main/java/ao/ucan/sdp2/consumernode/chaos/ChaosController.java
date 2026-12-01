package ao.ucan.sdp2.consumernode.chaos;

import ao.ucan.sdp2.consumernode.service.NodeService;
import org.springframework.web.bind.annotation.*;

@RestController
@RequestMapping("/api/chaos")
public class ChaosController {

    private final ChaosService chaos;
    private final NodeService nodeService;

    public ChaosController(ChaosService chaos, NodeService nodeService) {
        this.chaos = chaos;
        this.nodeService = nodeService;
    }

    @PostMapping
    public ChaosStatus apply(@RequestBody ChaosRequest request) {
        ChaosMode before = chaos.mode();
        ChaosStatus status = chaos.apply(request);
        if (before == ChaosMode.FAIL && status.mode() != ChaosMode.FAIL) {
            nodeService.recalculateAndPublish("RECOVERED");   // volta a anunciar o seu estado
        }
        return status;
    }

    @GetMapping
    public ChaosStatus status() {
        return chaos.status();
    }
}