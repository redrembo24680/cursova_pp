package ua.lpnu.homeappliances.model;

/**
 * Represents a room in an apartment where an electrical appliance can be located.
 */
public enum Room {
    KITCHEN("Кухня"),
    LIVING_ROOM("Вітальня"),
    BEDROOM("Спальня"),
    BATHROOM("Ванна кімната"),
    OFFICE("Кабінет"),
    HALLWAY("Коридор"),
    CHILDREN_ROOM("Дитяча кімната");

    private final String displayName;

    Room(String displayName) {
        this.displayName = displayName;
    }

    public String getDisplayName() {
        return displayName;
    }

    @Override
    public String toString() {
        return displayName;
    }
}
