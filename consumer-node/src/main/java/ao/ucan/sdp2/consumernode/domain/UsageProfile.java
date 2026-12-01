package ao.ucan.sdp2.consumernode.domain;

/**
 * Perfil de utilização: janela horária [startHour, endHour) e fração do tempo em que consome (dutyCycle 0..1).
 * Ex.: televisor 18 → 23 com dutyCycle 1; frigorífico 0 → 24 com dutyCycle 0.4.
 */
public record UsageProfile(int startHour, int endHour, double dutyCycle) {

    public static UsageProfile always() {
        return new UsageProfile(0, 24, 1.0);
    }

    public boolean isActiveAt(int hour) {
        if (startHour < endHour) {
            return hour >= startHour && hour < endHour;
        }
        return hour >= startHour || hour < endHour;   // atravessa a meia-noite (ex.: 22 → 6)
    }
}