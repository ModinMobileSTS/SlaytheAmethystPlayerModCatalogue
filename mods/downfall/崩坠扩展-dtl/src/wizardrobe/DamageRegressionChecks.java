package wizardrobe;

import basemod.abstracts.AbstractCardModifier;
import basemod.helpers.CardModifierManager;
import com.megacrit.cardcrawl.actions.GameActionManager;
import com.megacrit.cardcrawl.blights.AbstractBlight;
import com.megacrit.cardcrawl.cards.AbstractCard;
import com.megacrit.cardcrawl.cards.DamageInfo;
import com.megacrit.cardcrawl.cards.red.Strike_Red;
import com.megacrit.cardcrawl.cards.red.Cleave;
import com.megacrit.cardcrawl.cards.red.Defend_Red;
import com.megacrit.cardcrawl.characters.AbstractPlayer;
import com.megacrit.cardcrawl.core.CardCrawlGame;
import com.megacrit.cardcrawl.dungeons.AbstractDungeon;
import com.megacrit.cardcrawl.map.MapRoomNode;
import com.megacrit.cardcrawl.monsters.AbstractMonster;
import com.megacrit.cardcrawl.monsters.MonsterGroup;
import com.megacrit.cardcrawl.powers.AbstractPower;
import com.megacrit.cardcrawl.powers.StrengthPower;
import com.megacrit.cardcrawl.powers.WeakPower;
import com.megacrit.cardcrawl.powers.VulnerablePower;
import com.megacrit.cardcrawl.relics.AbstractRelic;
import com.megacrit.cardcrawl.rooms.AbstractRoom;
import com.megacrit.cardcrawl.rooms.MonsterRoom;
import com.megacrit.cardcrawl.stances.AbstractStance;
import com.megacrit.cardcrawl.stances.NeutralStance;
import guardian.GuardianMod;
import java.util.ArrayList;
import wizardrobe.blights.GemHunter;
import wizardrobe.cards.PunchedSocketsModifier;

/** Exercises the actually patched game methods once during splash; never starts a run or writes a save. */
final class DamageRegressionChecks {
    private static boolean done;
    private static int assertions;
    private DamageRegressionChecks() { }

    static void onUpdate() {
        if (done || CardCrawlGame.mainMenuScreen == null || CardCrawlGame.characterManager == null
                || AbstractDungeon.player != null || AbstractDungeon.currMapNode != null) return;
        done = true;
        run();
    }

    private static void check(boolean ok, String message) {
        assertions++;
        if (!ok) throw new IllegalStateException("Gem Hunter damage regression: " + message);
    }

    private static void gem(AbstractCard card) {
        check(PunchedSocketsModifier.punch(card), "cannot prepare gemmed card");
        PunchedSocketsModifier.get(card).gems.add(GuardianMod.socketTypes.RED);
    }

    private static void expect(AbstractCard card, AbstractMonster enemy, int preview, int targetDamage, String label) {
        card.applyPowers();
        check(card.damage == preview, label + " preview=" + card.damage + " expected=" + preview);
        card.calculateCardDamage(enemy);
        check(card.damage == targetDamage, label + " actual=" + card.damage + " expected=" + targetDamage);
        // Repeated evaluations must start from baseDamage, never multiply an already modified number.
        card.calculateCardDamage(enemy);
        check(card.damage == targetDamage, label + " repeated actual=" + card.damage);
        card.applyPowers();
        check(card.damage == preview, label + " repeated preview=" + card.damage);
    }

    private static void run() {
        AbstractPlayer oldPlayer = AbstractDungeon.player;
        MapRoomNode oldNode = AbstractDungeon.currMapNode;
        GameActionManager oldActions = AbstractDungeon.actionManager;
        AbstractPlayer player = CardCrawlGame.characterManager.getCharacter(AbstractPlayer.PlayerClass.IRONCLAD);
        ArrayList<AbstractPower> oldPowers = player.powers;
        ArrayList<AbstractRelic> oldRelics = player.relics;
        ArrayList<AbstractBlight> oldBlights = player.blights;
        AbstractStance oldStance = player.stance;
        try {
            AbstractDungeon.player = player;
            AbstractDungeon.actionManager = new GameActionManager();
            player.powers = new ArrayList<AbstractPower>();
            player.relics = new ArrayList<AbstractRelic>();
            player.blights = new ArrayList<AbstractBlight>();
            player.stance = new NeutralStance();
            MapRoomNode node = new MapRoomNode(0, 0);
            MonsterRoom room = new MonsterRoom();
            room.phase = AbstractRoom.RoomPhase.COMBAT;
            DummyMonster first = new DummyMonster();
            DummyMonster second = new DummyMonster();
            room.monsters = new MonsterGroup(new AbstractMonster[]{first, second});
            node.room = room;
            AbstractDungeon.currMapNode = node;
            Strike_Red plain = new Strike_Red();
            expect(plain, first, 6, 6, "inactive");
            player.blights.add(new GemHunter());
            expect(plain, first, 5, 5, "base 6 / no gem");
            check(plain.isDamageModified, "damage-modified flag missing");
            Strike_Red filled = new Strike_Red();
            gem(filled);
            expect(filled, first, 8, 8, "base 6 / gem");
            Strike_Red empty = new Strike_Red();
            PunchedSocketsModifier.punch(empty);
            expect(empty, first, 5, 5, "empty socket");
            player.powers.add(new StrengthPower(player, 6));
            expect(plain, first, 9, 9, "6 + 6 Strength / no gem");
            expect(filled, first, 16, 16, "6 + 6 Strength / gem");
            player.powers.add(new WeakPower(player, 1, false));
            first.powers.add(new VulnerablePower(first, 1, false));
            expect(plain, first, 7, 10, "Strength + Weak + Vulnerable / no gem");
            expect(filled, first, 12, 18, "Strength + Weak + Vulnerable / gem");
            Cleave multi = new Cleave();
            multi.baseDamage = 6;
            expect(multi, first, 7, 10, "multi / no gem");
            multi.calculateCardDamage(first);
            check(multi.multiDamage.length == 2 && multi.multiDamage[0] == 10 && multi.multiDamage[1] == 7,
                    "multi lost per-enemy Vulnerable");
            gem(multi);
            expect(multi, first, 12, 18, "multi / gem");
            multi.calculateCardDamage(first);
            check(multi.multiDamage[0] == 18 && multi.multiDamage[1] == 12, "multi gem per-enemy damage");
            player.powers.clear();
            first.powers.clear();
            CardModifierManager.addModifier(plain, new FinalBonus());
            expect(plain, first, 6, 6, "final +2 card modifier before scaling");
            Strike_Red exact = new Strike_Red();
            exact.baseDamage = 10;
            expect(exact, first, 7, 7, "exact 10 * 0.7");
            gem(exact);
            expect(exact, first, 13, 13, "exact 10 * 1.3");
            exact.baseDamage = 0;
            expect(exact, first, 0, 0, "zero");
            Defend_Red block = new Defend_Red();
            block.applyPowers();
            check(block.block == 5, "blight changed Block");
            check(GemRules.scaled(0.00001f, empty) == 1f, "small positive damage erased");
            System.out.println("[wizardrobe] DamageRegressionChecks PASSED (" + assertions
                    + "): Strength, Weak, Vulnerable, final modifiers, single/multi, preview, repeat, zero, Block");
        } finally {
            player.powers = oldPowers;
            player.relics = oldRelics;
            player.blights = oldBlights;
            player.stance = oldStance;
            AbstractDungeon.player = oldPlayer;
            AbstractDungeon.currMapNode = oldNode;
            AbstractDungeon.actionManager = oldActions;
        }
    }

    private static final class DummyMonster extends AbstractMonster {
        DummyMonster() { super("Gem Hunter Check", "wizardrobe:CheckTarget", 100, 0, 0, 20, 20, null); }
        @Override public void takeTurn() { }
        @Override protected void getMove(int roll) { }
    }

    private static final class FinalBonus extends AbstractCardModifier {
        @Override public float modifyDamageFinal(float damage, DamageInfo.DamageType type, AbstractCard card, AbstractMonster target) {
            return damage + 2f;
        }
        @Override public AbstractCardModifier makeCopy() { return new FinalBonus(); }
    }
}
