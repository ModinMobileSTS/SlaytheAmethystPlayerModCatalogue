package pclcustomchar;

import java.io.Serializable;

/*
 * Player-authored definition of one custom character. Stored as JSON in the game folder.
 */
public class CustomCharacterDefinition implements Serializable {
    public int slot;
    public String name;
    public String description;

    public CustomCharacterDefinition() {
        this(0, "", "");
    }

    public CustomCharacterDefinition(int slot, String name, String description) {
        this.slot = slot;
        this.name = name == null ? "" : name;
        this.description = description == null ? "" : description;
    }
}
