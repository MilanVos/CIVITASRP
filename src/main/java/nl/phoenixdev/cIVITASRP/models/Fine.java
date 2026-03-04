package nl.phoenixdev.cIVITASRP.models;

import java.util.UUID;

public class Fine {

    private final int id;
    private final UUID playerUuid;
    private final UUID issuedBy;
    private final int amount;
    private final String reason;
    private boolean paid;
    private final long issuedAt;

    public Fine(int id, UUID playerUuid, UUID issuedBy, int amount, String reason, boolean paid, long issuedAt) {
        this.id = id;
        this.playerUuid = playerUuid;
        this.issuedBy = issuedBy;
        this.amount = amount;
        this.reason = reason;
        this.paid = paid;
        this.issuedAt = issuedAt;
    }

    public int getId() { return id; }
    public UUID getPlayerUuid() { return playerUuid; }
    public UUID getIssuedBy() { return issuedBy; }
    public int getAmount() { return amount; }
    public String getReason() { return reason; }
    public boolean isPaid() { return paid; }
    public void setPaid(boolean paid) { this.paid = paid; }
    public long getIssuedAt() { return issuedAt; }
}
