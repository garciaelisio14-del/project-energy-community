package ao.ucan.sdp2.consumernode.domain;

/** Energia movimentada no intervalo atual: dada a outros, recebida de outros e usada para carregar baterias. */
public record Ledger(double exportedKwh, double importedKwh, double chargedKwh) {

    public static final Ledger EMPTY = new Ledger(0, 0, 0);

    public Ledger addExported(double kwh) {
        return new Ledger(exportedKwh + kwh, importedKwh, chargedKwh);
    }

    public Ledger addImported(double kwh) {
        return new Ledger(exportedKwh, importedKwh + kwh, chargedKwh);
    }

    public Ledger addCharged(double kwh) {
        return new Ledger(exportedKwh, importedKwh, chargedKwh + kwh);
    }
}