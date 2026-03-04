package nl.phoenixdev.cIVITASRP.models;

import nl.phoenixdev.cIVITASRP.enums.PlayerStatus;
import nl.phoenixdev.cIVITASRP.enums.Role;

import java.util.UUID;

public class RPPlayer {

    private final UUID uuid;
    private String name;
    private Role role;
    private int reputation;
    private PlayerStatus status;

    public RPPlayer(UUID uuid, String name, Role role, int reputation, PlayerStatus status) {
        this.uuid = uuid;
        this.name = name;
        this.role = role;
        this.reputation = reputation;
        this.status = status;
    }

    public RPPlayer(UUID uuid, String name) {
        this(uuid, name, Role.BURGER, 0, PlayerStatus.NORMAAL);
    }

    public UUID getUuid() { return uuid; }
    public String getName() { return name; }
    public void setName(String name) { this.name = name; }
    public Role getRole() { return role; }
    public void setRole(Role role) { this.role = role; }
    public int getReputation() { return reputation; }

    public void addReputation(int amount) {
        this.reputation = Math.max(-100, Math.min(100, this.reputation + amount));
    }

    public PlayerStatus getStatus() { return status; }
    public void setStatus(PlayerStatus status) { this.status = status; }
}
