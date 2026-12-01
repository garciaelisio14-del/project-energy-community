package ao.ucan.sdp2.consumernode.domain;

import ao.ucan.sdp2.contracts.Priority;
import org.junit.jupiter.api.Test;

import java.util.List;

import static org.junit.jupiter.api.Assertions.assertEquals;

class BalanceCalculatorTest {

    private static Device load(String id, double kw, DeviceState state, UsageProfile profile) {
        return new Device(id, id, DeviceType.CONSUMPTION, state, kw, Priority.MEDIUM, profile,
                null, null, null, null, null, null);
    }

    private static Device solar(double kw, DeviceState state) {
        return new Device("solar", "solar", DeviceType.PRODUCTION, state, kw, null, null,
                kw, null, null, null, null, null);
    }

    private static Device battery(double stored, double min) {
        return new Device("bat", "bat", DeviceType.STORAGE, DeviceState.ACTIVE, null, null, null,
                null, 5.0, stored, min, 2.0, 2.0);
    }

    @Test
    void enunciadoExampleShouldProduceSurplus() {
        // frigorífico 0.2 + televisor 0.1 + painel 2 kW => excedente 1.7 kWh numa hora
        var devices = List.of(
                load("fridge", 0.2, DeviceState.ON, UsageProfile.always()),
                load("tv", 0.1, DeviceState.ON, UsageProfile.always()),
                solar(2.0, DeviceState.ACTIVE),
                battery(3.0, 1.0));
        Balance b = BalanceCalculator.compute(devices, 12, 60, Ledger.EMPTY);
        assertEquals(1.7, b.surplusKwh(), 0.001);
        assertEquals(0.0, b.deficitKwh(), 0.001);
    }

    @Test
    void usageProfileShouldBeRespected() {
        var tv = load("tv", 1.0, DeviceState.ON, new UsageProfile(18, 23, 1.0));
        assertEquals(0.0, BalanceCalculator.compute(List.of(tv), 12, 60, Ledger.EMPTY).consumedKwh(), 0.001);
        assertEquals(1.0, BalanceCalculator.compute(List.of(tv), 19, 60, Ledger.EMPTY).consumedKwh(), 0.001);
    }

    @Test
    void batteryShouldCoverDeficitOnlyAboveMinimumReserve() {
        // consumo 1.5, sem produção; bateria com 1.2 e reserva mínima 1.0 => só 0.2 utilizável
        var devices = List.of(
                load("ac", 1.5, DeviceState.ACTIVE, UsageProfile.always()),
                battery(1.2, 1.0));
        Balance b = BalanceCalculator.compute(devices, 12, 60, Ledger.EMPTY);
        assertEquals(1.3, b.deficitKwh(), 0.001);
    }
}