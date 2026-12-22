package pclcustomchar;

import basemod.DevConsole;
import basemod.devcommands.ConsoleCommand;
import com.megacrit.cardcrawl.core.CardCrawlGame;
import java.util.ArrayList;
import pinacolada.resources.PCLEnum;

/*
 * Dev console helper for the custom character manager:
 * customchar list | open | close | panel | add <1-4> <name...> | remove <1-4>
 * plus a few diagnostics (pools, editors, skiptour).
 */
public class CustomCharCommand extends ConsoleCommand {

    public CustomCharCommand() {
        this.requiresPlayer = false;
    }

    @Override
    protected void execute(String[] tokens, int depth) {
        if (tokens.length <= depth) {
            DevConsole.log("Usage: customchar list | open | close | panel | add <1-" + CCEnums.MAX_CHARACTERS + "> <name> | remove <1-" + CCEnums.MAX_CHARACTERS + ">");
            return;
        }
        String sub = tokens[depth].toLowerCase();
        if ("list".equals(sub)) {
            CustomCharacters.loadDefinitions();
            StringBuilder sb = new StringBuilder("Custom characters:");
            for (int i = 0; i < CCEnums.MAX_CHARACTERS; i++) {
                CustomCharacterDefinition def = CustomCharacters.get(i);
                sb.append(" [").append(i + 1).append("] ").append(def == null ? "-" : def.name);
            }
            DevConsole.log(sb.toString());
            return;
        }
        if ("open".equals(sub)) {
            CustomCharScreen.openScreen();
            DevConsole.log("Opened the custom character manager.");
            return;
        }
        if ("panel".equals(sub)) {
            CardCrawlGame.mainMenuScreen.panelScreen.open(PCLEnum.Menus.CUSTOM);
            DevConsole.log("Opened the Fabricate editor panel.");
            return;
        }
        if ("skiptour".equals(sub)) {
            extendedui.ui.tooltips.EUITourTooltip.clearTutorialQueue();
            DevConsole.log("Cleared the active tutorial / tour tooltips.");
            return;
        }
        if ("pools".equals(sub)) {
            DevConsole.log("common=" + com.megacrit.cardcrawl.dungeons.AbstractDungeon.srcCommonCardPool.size()
                    + " uncommon=" + com.megacrit.cardcrawl.dungeons.AbstractDungeon.srcUncommonCardPool.size()
                    + " rare=" + com.megacrit.cardcrawl.dungeons.AbstractDungeon.srcRareCardPool.size());
            return;
        }
        if ("close".equals(sub)) {
            CustomCharScreen.closeScreen();
            DevConsole.log("Closed the custom character manager.");
            return;
        }
        if ("editors".equals(sub)) {
            StringBuilder sb = new StringBuilder("Fabricate editor panel entries:");
            for (extendedui.ui.controls.EUIMainMenuPanelButton button : pinacolada.patches.screens.CustomEditorMenuScreenPatches.getEditors()) {
                sb.append(" | ").append(button.header);
            }
            DevConsole.log(sb.toString());
            return;
        }
        if ("add".equals(sub) || "set".equals(sub)) {
            if (tokens.length < depth + 2) {
                DevConsole.log("Usage: customchar add <1-" + CCEnums.MAX_CHARACTERS + "> <name>");
                return;
            }
            int slot = parseSlot(tokens[depth + 1]);
            if (slot < 0) {
                DevConsole.log("Slot must be between 1 and " + CCEnums.MAX_CHARACTERS);
                return;
            }
            StringBuilder nameBuilder = new StringBuilder();
            for (int i = depth + 2; i < tokens.length; i++) {
                if (nameBuilder.length() > 0) {
                    nameBuilder.append(' ');
                }
                nameBuilder.append(tokens[i]);
            }
            String name = nameBuilder.toString().trim();
            if (name.isEmpty()) {
                name = CCText.pick("自制角色", "Custom Character") + " " + (slot + 1);
            }
            CustomCharacterDefinition old = CustomCharacters.get(slot);
            String description = old == null || old.description == null ? "" : old.description;
            CustomCharacters.set(slot, name, description);
            DevConsole.log("Saved custom character '" + name + "' in slot " + (slot + 1) + ". Restart the game to play it.");
            return;
        }
        if ("remove".equals(sub)) {
            if (tokens.length < depth + 2) {
                DevConsole.log("Usage: customchar remove <1-" + CCEnums.MAX_CHARACTERS + ">");
                return;
            }
            int slot = parseSlot(tokens[depth + 1]);
            if (slot < 0) {
                DevConsole.log("Slot must be between 1 and " + CCEnums.MAX_CHARACTERS);
                return;
            }
            CustomCharacters.remove(slot);
            DevConsole.log("Removed custom character in slot " + (slot + 1) + ". Restart the game to apply.");
            return;
        }
        DevConsole.log("Unknown subcommand: " + sub);
    }

    protected int parseSlot(String token) {
        try {
            int value = Integer.parseInt(token);
            if (value >= 1 && value <= CCEnums.MAX_CHARACTERS) {
                return value - 1;
            }
        } catch (NumberFormatException ignored) {
        }
        return -1;
    }

    @Override
    protected ArrayList<String> extraOptions(String[] tokens, int depth) {
        ArrayList<String> options = new ArrayList<>();
        if (tokens.length <= depth || tokens[depth].isEmpty()) {
            options.add("list");
            options.add("open");
            options.add("panel");
            options.add("add");
            options.add("remove");
            return options;
        }
        complete = true;
        return options;
    }
}
