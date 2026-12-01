package ao.ucan.sdp2.consumernode.domain;

import ao.ucan.sdp2.contracts.Priority;

/** Balanço energético do nó no intervalo atual (kW = potência, kWh = energia). */
public record Balance(
        int hour,
        int intervalMinutes,
        double productionKw,
        double producedKwh,
        double consumptionKw,
        double consumedKwh,
        double exportedKwh,
        double importedKwh,
        double chargedKwh,
        double netKwh,
        double surplusKwh,
        double deficitKwh,
        Priority deficitPriority,
        double dischargeableKwh,
        double chargeableKwh,
        double storageCapacityKwh,
        double storedKwh,
        double minReserveKwh,
        double chargeLimitKw,
        double dischargeLimitKw) {
}