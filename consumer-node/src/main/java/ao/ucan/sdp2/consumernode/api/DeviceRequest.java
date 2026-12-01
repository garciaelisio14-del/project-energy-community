package ao.ucan.sdp2.consumernode.api;

import ao.ucan.sdp2.consumernode.domain.DeviceState;
import ao.ucan.sdp2.consumernode.domain.DeviceType;
import ao.ucan.sdp2.consumernode.domain.UsageProfile;
import ao.ucan.sdp2.contracts.Priority;

/** Corpo dos pedidos POST/PUT. Todos os campos são opcionais; o serviço valida conforme o tipo. */
public record DeviceRequest(
        String id,
        String name,
        DeviceType type,
        DeviceState state,
        Double powerKw,
        Priority priority,
        UsageProfile profile,
        Double currentProductionKw,
        Double capacityKwh,
        Double storedKwh,
        Double minReserveKwh,
        Double chargeLimitKw,
        Double dischargeLimitKw) {
}