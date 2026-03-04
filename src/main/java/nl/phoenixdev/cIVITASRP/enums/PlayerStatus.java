package nl.phoenixdev.cIVITASRP.enums;

public enum PlayerStatus {
    NORMAAL("Normaal", "§a🙂"),
    VERDACHT("Verdacht", "§e😐"),
    GEZOCHT("Gezocht", "§c😡");

    private final String displayName;
    private final String display;

    PlayerStatus(String displayName, String display) {
        this.displayName = displayName;
        this.display = display;
    }

    public String getDisplayName() { return displayName; }
    public String getDisplay() { return display; }
}
