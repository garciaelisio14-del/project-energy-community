package ao.ucan.sdp2.central.domain;

import ao.ucan.sdp2.central.config.CentralProperties;

/**
 * Estado energético da central: produção do intervalo + reserva (bateria).
 * Thread-safe: todos os métodos públicos são synchronized.
 */
public class EnergyState {

    private final double productionCapacityKw;
    private final double storageCapacityKwh;
    private final double minReserveKwh;
    private final double supplyLimitKw;
    private final double chargeLimitKw;
    private final int intervalMinutes;
    private final double intervalHours;

    private double productionFactor = 1.0;   // 0..1, simula sol/vento
    private double storedKwh;                // energia na reserva
    private double tickBudgetKwh;            // produção do intervalo ainda por usar
    private double suppliedThisTickKwh;      // já fornecido neste intervalo

    public EnergyState(CentralProperties props, double storedKwh) {
        this.productionCapacityKw = props.productionCapacityKw();
        this.storageCapacityKwh = props.storageCapacityKwh();
        this.minReserveKwh = props.minReserveKwh();
        this.supplyLimitKw = props.supplyLimitKw();
        this.chargeLimitKw = props.chargeLimitKw();
        this.intervalMinutes = props.intervalMinutes();
        this.intervalHours = props.intervalMinutes() / 60.0;
        this.storedKwh = round(Math.min(storedKwh, storageCapacityKwh));
        this.tickBudgetKwh = round(currentProductionKw() * intervalHours);
    }

    /**
     * Tenta fornecer energia. Ordem: 1.º produção do intervalo, 2.º reserva
     * (nunca abaixo da reserva mínima). Respeita o limite de fornecimento (kW).
     * Devolve os kWh efetivamente concedidos (pode ser menos que o pedido).
     */
    public synchronized double supply(double requestedKwh) {
        if (requestedKwh <= 0) {
            return 0;
        }
        double limitLeft = Math.max(0, supplyLimitKw * intervalHours - suppliedThisTickKwh);
        double needed = Math.min(requestedKwh, limitLeft);

        double fromProduction = Math.min(needed, tickBudgetKwh);
        tickBudgetKwh = round(tickBudgetKwh - fromProduction);

        double usableStorage = Math.max(0, storedKwh - minReserveKwh);
        double fromStorage = Math.min(needed - fromProduction, usableStorage);
        storedKwh = round(storedKwh - fromStorage);

        double granted = round(fromProduction + fromStorage);
        suppliedThisTickKwh = round(suppliedThisTickKwh + granted);
        return granted;
    }

    /**
     * Fecha o intervalo atual: a produção que sobrou carrega a reserva
     * (respeitando o limite de carga e a capacidade) e começa um novo intervalo.
     */
    public synchronized Snapshot nextInterval() {
        double room = storageCapacityKwh - storedKwh;
        double charge = Math.min(tickBudgetKwh, Math.min(chargeLimitKw * intervalHours, room));
        if (charge > 0) {
            storedKwh = round(storedKwh + charge);
        }
        tickBudgetKwh = round(currentProductionKw() * intervalHours);
        suppliedThisTickKwh = 0;
        return snapshot();
    }

    public synchronized void setProductionFactor(double factor) {
        if (factor < 0 || factor > 1) {
            throw new IllegalArgumentException("productionFactor must be between 0 and 1");
        }
        this.productionFactor = factor;   // vale a partir do próximo intervalo
    }

    public synchronized Snapshot snapshot() {
        double limitLeft = Math.max(0, supplyLimitKw * intervalHours - suppliedThisTickKwh);
        double usableStorage = Math.max(0, storedKwh - minReserveKwh);
        double available = round(Math.min(limitLeft, tickBudgetKwh + usableStorage));
        return new Snapshot(
                currentProductionKw(),
                round(currentProductionKw() * intervalHours),
                intervalMinutes,
                storageCapacityKwh,
                storedKwh,
                minReserveKwh,
                chargeLimitKw,
                supplyLimitKw,
                available,
                productionFactor);
    }

    public synchronized double storedKwh() {
        return storedKwh;
    }

    private double currentProductionKw() {
        return round(productionCapacityKw * productionFactor);
    }

    private static double round(double value) {
        return Math.round(value * 1000.0) / 1000.0;
    }

    /** Fotografia imutável do estado (usada nos eventos e na API). */
    public record Snapshot(
            double productionKw,
            double producedKwh,
            int intervalMinutes,
            double storageCapacityKwh,
            double storedKwh,
            double minReserveKwh,
            double chargeLimitKw,
            double supplyLimitKw,
            double availableKwh,
            double productionFactor) {
    }
}