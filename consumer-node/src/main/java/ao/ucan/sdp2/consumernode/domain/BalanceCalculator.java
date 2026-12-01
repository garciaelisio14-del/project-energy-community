package ao.ucan.sdp2.consumernode.domain;

import ao.ucan.sdp2.contracts.Priority;

import java.util.List;

import static ao.ucan.sdp2.consumernode.domain.Energy.round;

public final class BalanceCalculator {

    private BalanceCalculator() {
    }

    /**
     * Calcula o balanço do intervalo.
     * net = produzido - consumido - exportado + importado - carregado nas baterias
     * excedente = net quando positivo
     * défice    = o que falta depois de usar a bateria local (acima da reserva mínima)
     */
    public static Balance compute(List<Device> devices, int hour, int intervalMinutes, Ledger ledger) {
        double h = intervalMinutes / 60.0;
        double consumptionKw = 0;
        double productionKw = 0;
        double capacity = 0, stored = 0, minReserve = 0, chargeKw = 0, dischargeKw = 0;
        double dischargeable = 0, chargeable = 0;
        Priority top = null;

        for (Device d : devices) {
            switch (d.type()) {
                case CONSUMPTION -> {
                    double kw = consumptionNowKw(d, hour);
                    consumptionKw += kw;
                    if (kw > 0 && (top == null || d.priority().weight() > top.weight())) {
                        top = d.priority();
                    }
                }
                case PRODUCTION -> {
                    if (d.state() == DeviceState.ACTIVE) {
                        productionKw += d.currentProductionKw();
                    }
                }
                case STORAGE -> {
                    if (d.state() == DeviceState.ACTIVE) {
                        capacity += d.capacityKwh();
                        stored += d.storedKwh();
                        minReserve += d.minReserveKwh();
                        chargeKw += d.chargeLimitKw();
                        dischargeKw += d.dischargeLimitKw();
                        dischargeable += Math.min(Math.max(0, d.storedKwh() - d.minReserveKwh()),
                                d.dischargeLimitKw() * h);
                        chargeable += Math.min(Math.max(0, d.capacityKwh() - d.storedKwh()),
                                d.chargeLimitKw() * h);
                    }
                }
            }
        }

        double produced = productionKw * h;
        double consumed = consumptionKw * h;
        double net = produced - consumed - ledger.exportedKwh() + ledger.importedKwh() - ledger.chargedKwh();
        double surplus = Math.max(0, net);
        double deficit = Math.max(0, -net - dischargeable);

        return new Balance(hour, intervalMinutes,
                round(productionKw), round(produced),
                round(consumptionKw), round(consumed),
                round(ledger.exportedKwh()), round(ledger.importedKwh()), round(ledger.chargedKwh()),
                round(net), round(surplus), round(deficit),
                top != null ? top : Priority.MEDIUM,
                round(dischargeable), round(chargeable),
                round(capacity), round(stored), round(minReserve), round(chargeKw), round(dischargeKw));
    }

    /** Potência nominal NÃO é consumo contínuo: depende do estado e do perfil de utilização. */
    static double consumptionNowKw(Device d, int hour) {
        return switch (d.state()) {
            case ACTIVE -> d.powerKw();
            case ON -> d.profile().isActiveAt(hour) ? d.powerKw() * d.profile().dutyCycle() : 0;
            default -> 0;
        };
    }
}