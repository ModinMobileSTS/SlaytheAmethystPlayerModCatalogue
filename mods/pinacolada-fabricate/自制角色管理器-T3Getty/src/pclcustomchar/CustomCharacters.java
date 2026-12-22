package pclcustomchar;

import com.badlogic.gdx.Gdx;
import com.badlogic.gdx.files.FileHandle;
import com.google.gson.Gson;
import com.megacrit.cardcrawl.cards.AbstractCard;
import extendedui.EUIUtils;
import java.util.ArrayList;
import pinacolada.resources.PGR;

/*
 * Registry of the player-authored custom characters: loads / saves the JSON definition file and
 * registers the playable resources (card color + player class) for every defined slot.
 */
public final class CustomCharacters {
    public static final String MOD_ID = "pclcustomchar";
    public static final int MAX_CHARACTERS = CCEnums.MAX_CHARACTERS;
    private static final String FOLDER = "custom/characters";
    private static final String FILE_NAME = "custom_characters.json";

    private static final CustomCharacterDefinition[] DEFINITIONS = new CustomCharacterDefinition[MAX_CHARACTERS];
    private static final CustomCharResources[] RESOURCES = new CustomCharResources[MAX_CHARACTERS];
    private static boolean loaded = false;
    private static boolean registered = false;

    private CustomCharacters() {
    }

    private static FileHandle getFile() {
        return Gdx.files.local(FOLDER + "/" + FILE_NAME);
    }

    public static void loadDefinitions() {
        if (loaded || Gdx.files == null) {
            return;
        }
        loaded = true;
        try {
            FileHandle file = getFile();
            if (file.exists()) {
                String json = file.readString("UTF-8");
                CustomCharacterDefinition[] defs = json == null || json.trim().isEmpty()
                        ? null
                        : new Gson().fromJson(json, CustomCharacterDefinition[].class);
                if (defs != null) {
                    for (CustomCharacterDefinition def : defs) {
                        if (def == null || def.slot < 0 || def.slot >= MAX_CHARACTERS) {
                            continue;
                        }
                        if (def.name == null) {
                            def.name = "";
                        }
                        if (def.description == null) {
                            def.description = "";
                        }
                        DEFINITIONS[def.slot] = def;
                    }
                }
            }
        } catch (Exception e) {
            EUIUtils.logError(CustomCharacters.class, "Failed to load custom characters: " + e);
            e.printStackTrace();
        }
    }

    public static void saveDefinitions() {
        try {
            FileHandle folder = Gdx.files.local(FOLDER);
            if (!folder.exists()) {
                folder.mkdirs();
            }
            ArrayList<CustomCharacterDefinition> list = new ArrayList<>();
            for (int i = 0; i < MAX_CHARACTERS; i++) {
                if (DEFINITIONS[i] != null) {
                    list.add(DEFINITIONS[i]);
                }
            }
            folder.child(FILE_NAME).writeString(new Gson().toJson(list), false, "UTF-8");
        } catch (Exception e) {
            EUIUtils.logError(CustomCharacters.class, "Failed to save custom characters: " + e);
            e.printStackTrace();
        }
    }

    public static CustomCharacterDefinition get(int slot) {
        return slot >= 0 && slot < MAX_CHARACTERS ? DEFINITIONS[slot] : null;
    }

    /** Creates or renames the character stored in the given slot. */
    public static void set(int slot, String name, String description) {
        loadDefinitions();
        if (slot < 0 || slot >= MAX_CHARACTERS) {
            return;
        }
        CustomCharacterDefinition def = DEFINITIONS[slot];
        if (def == null) {
            def = new CustomCharacterDefinition(slot, name, description);
        }
        def.name = name == null ? "" : name;
        def.description = description == null ? "" : description;
        DEFINITIONS[slot] = def;
        saveDefinitions();
    }

    public static void remove(int slot) {
        loadDefinitions();
        if (slot < 0 || slot >= MAX_CHARACTERS) {
            return;
        }
        DEFINITIONS[slot] = null;
        saveDefinitions();
    }

    public static String getResourceID(int slot) {
        return MOD_ID + "_" + (slot + 1);
    }

    public static String getCharacterID(int slot) {
        return getResourceID(slot) + ":" + CustomCharCharacter.class.getSimpleName();
    }

    public static CustomCharResources getResources(int slot) {
        return slot >= 0 && slot < MAX_CHARACTERS ? RESOURCES[slot] : null;
    }

    public static boolean isUsed(int slot) {
        return get(slot) != null;
    }

    /** Returns the custom character slot owning the given card color, or -1. */
    public static int slotOfColor(AbstractCard.CardColor color) {
        if (color == null) {
            return -1;
        }
        for (int i = 0; i < MAX_CHARACTERS; i++) {
            if (CCEnums.color(i) == color) {
                return i;
            }
        }
        return -1;
    }

    /**
     * Registers a card color, player class and Fabricate resource bundle for every available slot.
     * Reader availability (Gdx.files) is checked before the definition file is loaded, so the JSON
     * file is read during the BaseMod hooks instead of the mod initializer.
     */
    public static void ensureRegistered() {
        if (registered || PGR.core == null) {
            return;
        }
        registered = true;
        for (int i = 0; i < MAX_CHARACTERS; i++) {
            CustomCharResources resources = new CustomCharResources(i);
            RESOURCES[i] = resources;
            PGR.registerResource(resources);
        }
    }

    /** Loads the strings of every registered resource (the parent hook may have run earlier). */
    public static void loadStrings() {
        for (CustomCharResources resources : RESOURCES) {
            if (resources != null) {
                resources.receiveEditStrings();
            }
        }
    }

    /** Loads the keyword / tooltip objects of every registered resource. */
    public static void loadKeywords() {
        for (CustomCharResources resources : RESOURCES) {
            if (resources != null) {
                resources.receiveEditKeywords();
            }
        }
    }

    public static boolean isRegistered() {
        return registered;
    }
}
