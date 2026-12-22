package pclcustomchar;

import basemod.BaseMod;
import basemod.devcommands.ConsoleCommand;
import basemod.interfaces.EditCardsSubscriber;
import basemod.interfaces.EditKeywordsSubscriber;
import basemod.interfaces.EditStringsSubscriber;
import basemod.interfaces.PostInitializeSubscriber;
import com.evacipated.cardcrawl.modthespire.lib.SpireInitializer;

@SpireInitializer
public class CustomCharMod implements EditStringsSubscriber, EditKeywordsSubscriber, EditCardsSubscriber, PostInitializeSubscriber {

    public static void initialize() {
        BaseMod.subscribe(new CustomCharMod());
        CustomCharacters.ensureRegistered();
    }

    @Override
    public void receiveEditStrings() {
        CustomCharacters.ensureRegistered();
        CustomCharacters.loadStrings();
    }

    @Override
    public void receiveEditKeywords() {
        CustomCharacters.ensureRegistered();
        CustomCharacters.loadKeywords();
    }

    @Override
    public void receiveEditCards() {
        CustomCharacters.ensureRegistered();
        CustomCharacters.loadDefinitions();
        for (int i = 0; i < CCEnums.MAX_CHARACTERS; i++) {
            if (CustomCharacters.isUsed(i)) {
                CustomBasicCards.register(i);
            }
        }
    }

    @Override
    public void receivePostInitialize() {
        ConsoleCommand.addCommand("customchar", CustomCharCommand.class);
    }
}
