package ao.ucan.sdp2.consumernode.api;

import ao.ucan.sdp2.consumernode.domain.Device;
import ao.ucan.sdp2.consumernode.domain.DeviceType;
import ao.ucan.sdp2.consumernode.service.DeviceService;
import org.springframework.http.HttpStatus;
import org.springframework.web.bind.annotation.*;

import java.util.List;

@RestController
@RequestMapping("/api/devices")
public class DeviceController {

    private final DeviceService service;

    public DeviceController(DeviceService service) {
        this.service = service;
    }

    @GetMapping
    public List<Device> list(@RequestParam(required = false) DeviceType type) {
        return service.list(type);
    }

    @GetMapping("/{id}")
    public Device get(@PathVariable String id) {
        return service.get(id);
    }

    @PostMapping
    @ResponseStatus(HttpStatus.CREATED)
    public Device create(@RequestBody DeviceRequest request) {
        return service.create(request);
    }

    @PutMapping("/{id}")
    public Device update(@PathVariable String id, @RequestBody DeviceRequest request) {
        return service.update(id, request);
    }

    @PatchMapping("/{id}/activate")
    public Device activate(@PathVariable String id) {
        return service.setActive(id, true);
    }

    @PatchMapping("/{id}/deactivate")
    public Device deactivate(@PathVariable String id) {
        return service.setActive(id, false);
    }

    @DeleteMapping("/{id}")
    @ResponseStatus(HttpStatus.NO_CONTENT)
    public void delete(@PathVariable String id) {
        service.delete(id);
    }
}