package nl.phoenixdev.cIVITASRP.enums;

public enum Role {
    BURGER("Burger", "§7🧍", "civitasrp.burger"),
    POLITIE("Politie", "§9👮", "civitasrp.politie"),
    AMBULANCE("Ambulance", "§c🚑", "civitasrp.ems"),
    GEMEENTE("Gemeente", "§6🏛", "civitasrp.gemeente");

    private final String displayName;
    private final String prefix;
    private final String permission;

    Role(String displayName, String prefix, String permission) {
        this.displayName = displayName;
        this.prefix = prefix;
        this.permission = permission;
    }

    public String getDisplayName() { return displayName; }
    public String getPrefix() { return prefix; }
    public String getPermission() { return permission; }
}
