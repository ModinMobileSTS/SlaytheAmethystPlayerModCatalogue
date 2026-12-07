package wizardrobe;

import basemod.BaseMod;
import basemod.helpers.RelicType;
import basemod.interfaces.AddCustomModeModsSubscriber;
import basemod.interfaces.EditRelicsSubscriber;
import basemod.interfaces.EditStringsSubscriber;
import basemod.interfaces.OnCardUseSubscriber;
import basemod.interfaces.OnStartBattleSubscriber;
import basemod.interfaces.PostDungeonUpdateSubscriber;
import basemod.interfaces.PostInitializeSubscriber;
import com.evacipated.cardcrawl.modthespire.lib.SpireInitializer;
import com.megacrit.cardcrawl.cards.AbstractCard;
import com.megacrit.cardcrawl.cards.CardGroup;
import com.megacrit.cardcrawl.core.Settings;
import com.megacrit.cardcrawl.dungeons.AbstractDungeon;
import com.megacrit.cardcrawl.localization.RelicStrings;
import com.megacrit.cardcrawl.relics.AbstractRelic;
import com.megacrit.cardcrawl.rooms.AbstractRoom;
import com.megacrit.cardcrawl.screens.custom.CustomMod;
import java.util.List;
import wizardrobe.cards.PunchedSocketsModifier;
import wizardrobe.relics.CompileDirective;
import wizardrobe.relics.HolePuncher;
import wizardrobe.relics.KnowledgeBase;
import wizardrobe.relics.PastLifeMemory;
import wizardrobe.relics.SevenStarGift;
import wizardrobe.relics.WizardRobe;

@SpireInitializer
public class WizardRobeMod implements EditStringsSubscriber, EditRelicsSubscriber, OnStartBattleSubscriber,
        PostDungeonUpdateSubscriber, PostInitializeSubscriber, AddCustomModeModsSubscriber, OnCardUseSubscriber,
        basemod.interfaces.PostUpdateSubscriber, basemod.interfaces.PreDungeonUpdateSubscriber,
        basemod.interfaces.PreStartGameSubscriber {
    public static final String MOD_ID = "wizardrobe";
    private static final int REPAIR_INTERVAL_FRAMES = 60;
    private int repairFrame = 0;

    public WizardRobeMod() {
        BaseMod.subscribe(this);
        BaseMod.addSaveField(makeID("StartingRelicQueue"), StartingRelicQueue.INSTANCE);
        StartingQueueDiagnostics.initialized();
    }

    public static void initialize() {
        new WizardRobeMod();
    }

    public static String makeID(String id) {
        return MOD_ID + ":" + id;
    }

    @Override
    public void receiveCustomModeMods(List<CustomMod> mods) {
        GemFeatures.addOptions(mods);
    }

    @Override
    public void receiveCardUsed(AbstractCard card) {
        GemFeatures.cardUsed(card);
    }

    @Override
    public void receivePostUpdate() {
        // Test fixtures execute real damage/onEquip code and must never run in player sessions.
        if (Boolean.getBoolean("wizardrobe.regressionChecks")) {
            DamageRegressionChecks.onUpdate();
            InteractionRegressionChecks.onUpdate();
            QueueProgressionChecks.onUpdate();
        }
    }

    @Override
    public void receivePostInitialize() {
        if (Boolean.getBoolean("wizardrobe.regressionChecks")) SocketSafetyChecks.run();
    }

    @Override
    public void receivePreStartGame() {
        StartingRelicQueue.reset();
        GunSelectionSafety.reset();
        StartingQueueDiagnostics.preStart();
    }

    @Override
    public void receivePreDungeonUpdate() {
        StartingQueueDiagnostics.tick();
        StartingRelicQueue.tick();
        GunSelectionSafety.tick();
    }

    @Override
    public void receivePostDungeonUpdate() {
        if (++this.repairFrame >= REPAIR_INTERVAL_FRAMES) {
            this.repairFrame = 0;
            WizardRobeMod.repairSockets();
        }
    }

    @Override
    public void receiveEditStrings() {
        String lang;
        switch (Settings.language) {
            case ZHS:
            case ZHT:
                lang = "zhs";
                break;
            default:
                lang = "eng";
                break;
        }
        BaseMod.loadCustomStringsFile(RelicStrings.class, "wizardrobe/localization/" + lang + "/RelicStrings.json");
        GemFeatures.loadStrings();
    }

    @Override
    public void receiveEditRelics() {
        BaseMod.addRelic(new WizardRobe(), RelicType.SHARED);
        BaseMod.addRelic(new KnowledgeBase(), RelicType.SHARED);
        BaseMod.addRelic(new PastLifeMemory(), RelicType.SHARED);
        BaseMod.addRelic(new CompileDirective(), RelicType.SHARED);
        BaseMod.addRelic(new HolePuncher(), RelicType.SHARED);
        BaseMod.addRelic(new SevenStarGift(), RelicType.SHARED);
    }

    @Override
    public void receiveOnBattleStart(AbstractRoom room) {
        if (AbstractDungeon.player == null) {
            return;
        }
        WizardRobeMod.repairSockets();
        for (AbstractRelic relic : AbstractDungeon.player.relics) {
            if (relic instanceof KnowledgeBase) {
                ((KnowledgeBase) relic).beginBattle(room);
            }
        }
    }

    /** Keeps punched-socket state consistent across all card piles (stale gems, invalid hosts, overflow). */
    private static void repairSockets() {
        if (AbstractDungeon.player == null || AbstractDungeon.getCurrMapNode() == null) {
            return;
        }
        PunchedSocketsModifier.repairGroup(AbstractDungeon.player.masterDeck);
        PunchedSocketsModifier.repairGroup(AbstractDungeon.player.hand);
        PunchedSocketsModifier.repairGroup(AbstractDungeon.player.drawPile);
        PunchedSocketsModifier.repairGroup(AbstractDungeon.player.discardPile);
        PunchedSocketsModifier.repairGroup(AbstractDungeon.player.exhaustPile);
    }
}
