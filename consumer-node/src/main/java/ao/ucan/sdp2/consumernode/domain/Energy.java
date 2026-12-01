package ao.ucan.sdp2.consumernode.domain;

public final class Energy {

    private Energy() {
    }

    /** Arredonda a 3 casas decimais (evita 0.30000000000000004). */
    public static double round(double value) {
        return Math.round(value * 1000.0) / 1000.0;
    }
}