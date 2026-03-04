package nl.phoenixdev.cIVITASRP.models;

import java.util.UUID;

public class Call {

    private final int id;
    private final UUID playerUuid;
    private final String playerName;
    private final String message;
    private final String world;
    private final double x;
    private final double y;
    private final double z;
    private UUID claimedBy;
    private boolean active;
    private final long createdAt;

    public Call(int id, UUID playerUuid, String playerName, String message,
                String world, double x, double y, double z,
                UUID claimedBy, boolean active, long createdAt) {
        this.id = id;
        this.playerUuid = playerUuid;
        this.playerName = playerName;
        this.message = message;
        this.world = world;
        this.x = x;
        this.y = y;
        this.z = z;
        this.claimedBy = claimedBy;
        this.active = active;
        this.createdAt = createdAt;
    }

    public int getId() { return id; }
    public UUID getPlayerUuid() { return playerUuid; }
    public String getPlayerName() { return playerName; }
    public String getMessage() { return message; }
    public String getWorld() { return world; }
    public double getX() { return x; }
    public double getY() { return y; }
    public double getZ() { return z; }
    public UUID getClaimedBy() { return claimedBy; }
    public void setClaimedBy(UUID claimedBy) { this.claimedBy = claimedBy; }
    public boolean isActive() { return active; }
    public void setActive(boolean active) { this.active = active; }
    public long getCreatedAt() { return createdAt; }
}
