package ao.ucan.sdp2.consumernode.domain;

/**
 * Consumo:      ON (segue o perfil de utilização), ACTIVE (consome a potência total, ignora o perfil), OFF, UNAVAILABLE
 * Produção:     ACTIVE (a produzir), AVAILABLE (pronto, mas parado), INACTIVE, UNAVAILABLE
 * Armazenamento: ACTIVE (em uso), INACTIVE, UNAVAILABLE
 */
public enum DeviceState {
    ON, OFF, ACTIVE, INACTIVE, AVAILABLE, UNAVAILABLE
}