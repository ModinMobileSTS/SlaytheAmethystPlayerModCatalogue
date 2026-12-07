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
        java.util.ArrayList<com.megacrit.cardcrawl.daily.mods.AbstractDailyMod> oldMods = com.megacrit.cardcrawl.helpers.ModHelper.enabledMods;
        int oldEffects = AbstractDungeon.effectList.size();
        AbstractPlayer oldPlayer = AbstractDungeon.player;
        MapRoomNode oldNode = AbstractDungeon.currMapNode;
        GameActionManager oldActions = AbstractDungeon.actionManager;
        AbstractPlayer player = CardCrawlGame.characterManager.getCharacter(AbstractPlayer.PlayerClass.IRONCLAD);
        ArrayList<AbstractPower> oldPowers = player.powers;
        ArrayList<AbstractRelic> oldRelics = player.relics;
        ArrayList<AbstractBlight> oldBlights = player.blights;
        AbstractStance oldStance = player.stance;
        try {
            com.megacrit.cardcrawl.helpers.ModHelper.enabledMods = new java.util.ArrayList<com.megacrit.cardcrawl.daily.mods.AbstractDailyMod>();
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
            com.megacrit.cardcrawl.helpers.ModHelper.enabledMods.add(com.megacrit.cardcrawl.helpers.ModHelper.getMod(GemRules.HUNTER));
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
            testModifierBindings(first);
            testGemification(first, second, filled);
            System.out.println("[wizardrobe] DamageRegressionChecks PASSED (" + assertions
                    + "): Strength, Weak, Vulnerable, final modifiers, single/multi, preview, repeat, zero, Block");
        } finally {
            while (AbstractDungeon.effectList.size() > oldEffects) AbstractDungeon.effectList.remove(AbstractDungeon.effectList.size() - 1);
            com.megacrit.cardcrawl.helpers.ModHelper.enabledMods = oldMods;
            player.powers = oldPowers;
            player.relics = oldRelics;
            player.blights = oldBlights;
            player.stance = oldStance;
            AbstractDungeon.player = oldPlayer;
            AbstractDungeon.currMapNode = oldNode;
            AbstractDungeon.actionManager = oldActions;
        }
    }

    private static void testGemification(AbstractMonster first, AbstractMonster second, AbstractCard gemmed) {
        wizardrobe.blights.Gemification blight = new wizardrobe.blights.Gemification();
        first.type = AbstractMonster.EnemyType.NORMAL;
        second.type = AbstractMonster.EnemyType.ELITE;
        check(!wizardrobe.blights.Gemification.due(first, 1) && !wizardrobe.blights.Gemification.due(first, 2)
                && wizardrobe.blights.Gemification.due(first, 3) && wizardrobe.blights.Gemification.due(first, 6), "normal schedule");
        check(!wizardrobe.blights.Gemification.due(second, 1) && wizardrobe.blights.Gemification.due(second, 2), "elite schedule");
        second.type = AbstractMonster.EnemyType.BOSS;
        check(wizardrobe.blights.Gemification.due(second, 1) && wizardrobe.blights.Gemification.due(second, 2), "boss schedule");
        AbstractDungeon.actionManager.actions.clear();
        blight.atBattleStart();
        blight.atTurnStart();
        check(blight.counter == 1 && AbstractDungeon.actionManager.actions.size() == 1, "turn one grants boss only");
        AbstractDungeon.actionManager.actions.clear();
        blight.atTurnStart();
        check(blight.counter == 2 && AbstractDungeon.actionManager.actions.size() == 1, "turn two grants boss only with normal companion");
        AbstractDungeon.actionManager.actions.clear();
        blight.atTurnStart();
        check(blight.counter == 3 && AbstractDungeon.actionManager.actions.size() == 2, "turn three grants normal and boss");
        AbstractDungeon.actionManager.actions.clear();
        wizardrobe.powers.GemificationPower power = new wizardrobe.powers.GemificationPower(first, 3);
        first.powers.add(power);
        first.powers.add(new LateBonus(first));
        first.currentHealth = 100;
        first.damage(new DamageInfo(AbstractDungeon.player, 10));
        check(first.currentHealth == 93 && first.lastDamageTaken == 7, "reduction after late +4 power");
        DamageInfo gemInfo = new DamageInfo(AbstractDungeon.player, 10);
        com.evacipated.cardcrawl.mod.stslib.damagemods.DamageModifierManager.bindInstigator(gemInfo, gemmed);
        first.damage(gemInfo);
        check(first.currentHealth == 86 && first.lastDamageTaken == 7, "gemmed attack still receives 50 percent reduction");
        check(power.amount == 3, "damage consumed turns");
        first.powers.removeIf(p -> p instanceof LateBonus);
        first.damage(new DamageInfo(null, 5, DamageInfo.DamageType.THORNS));
        check(first.currentHealth == 84, "non-card damage and floor rounding");
        first.damage(new DamageInfo(null, 1, DamageInfo.DamageType.HP_LOSS));
        check(first.currentHealth == 84, "one damage halves to zero");
        power.atEndOfRound();
        check(AbstractDungeon.actionManager.actions.size() == 1
                && AbstractDungeon.actionManager.actions.get(0) instanceof wizardrobe.actions.LocalGemificationAction,
                "end of enemy round must reduce one layer");
        AbstractDungeon.actionManager.actions.remove(0).update();
        check(power.amount == 2, "local end of round must reduce exactly one layer");
        testLocalTurnEffects();
        AbstractDungeon.actionManager.actions.clear();
        testGemCounts(first);
        first.powers.clear();
        boolean oldSetup = charbosses.bosses.AbstractCharBoss.finishedSetup;
        try {
            DummyBoss boss = new DummyBoss();
            boss.currentHealth = boss.maxHealth = 1000;
            boss.powers.add(new wizardrobe.powers.GemificationPower(boss, 1));
            boss.powers.add(new BossLateBonus(boss));
            boss.damage(new DamageInfo(AbstractDungeon.player, 10));
            check(boss.currentHealth == 993 && boss.lastDamageTaken == 7, "Downfall boss reduction after onLoseHp +4");
            DamageInfo bypass = new DamageInfo(AbstractDungeon.player, 10);
            com.evacipated.cardcrawl.mod.stslib.damagemods.DamageModifierManager.bindInstigator(bypass, gemmed);
            boss.damage(bypass);
            check(boss.currentHealth == 986 && boss.lastDamageTaken == 7, "Downfall boss gem attack still halved");
            testGemCounts(boss);
        } finally {
            charbosses.bosses.AbstractCharBoss.finishedSetup = oldSetup;
        }
        com.megacrit.cardcrawl.helpers.ModHelper.enabledMods.add(com.megacrit.cardcrawl.helpers.ModHelper.getMod(GemRules.GEM_POWER));
        Defend_Red skill = new Defend_Red();
        for (int i = 0; i < 5; i++) gem(skill);
        GemFeatures.cardUsed(skill);
        check(AbstractDungeon.actionManager.actions.size() == 1 && AbstractDungeon.actionManager.actions.get(0).amount == 15,
                "gem skill must queue 15 block");
        AbstractDungeon.actionManager.actions.clear();
        skill.type = AbstractCard.CardType.POWER;
        GemFeatures.cardUsed(skill);
        check(AbstractDungeon.actionManager.actions.size() == 1 && AbstractDungeon.actionManager.actions.get(0).amount == 30,
                "gem power must queue 30 block");
        AbstractDungeon.actionManager.actions.clear();
        skill.dontTriggerOnUseCard = true;
        GemFeatures.cardUsed(skill);
        check(AbstractDungeon.actionManager.actions.isEmpty(), "non-play trigger granted block");
    }

    private static void testModifierBindings(AbstractMonster target) {
        java.util.ArrayList<com.megacrit.cardcrawl.daily.mods.AbstractDailyMod> old =
                com.megacrit.cardcrawl.helpers.ModHelper.enabledMods;
        try {
            Strike_Red attack = new Strike_Red();
            attack.baseDamage = 10;
            for (int i = 0; i < 5; i++) gem(attack);
            Defend_Red skill = new Defend_Red();
            skill.baseDamage = 10;
            for (int i = 0; i < 5; i++) gem(skill);
            for (int mode = 0; mode < 4; mode++) {
                com.megacrit.cardcrawl.helpers.ModHelper.enabledMods = new java.util.ArrayList<com.megacrit.cardcrawl.daily.mods.AbstractDailyMod>();
                boolean hunter = (mode & 1) != 0;
                boolean gemPower = (mode & 2) != 0;
                if (hunter) com.megacrit.cardcrawl.helpers.ModHelper.enabledMods.add(com.megacrit.cardcrawl.helpers.ModHelper.getMod(GemRules.HUNTER));
                if (gemPower) com.megacrit.cardcrawl.helpers.ModHelper.enabledMods.add(com.megacrit.cardcrawl.helpers.ModHelper.getMod(GemRules.GEM_POWER));
                int damage = 10 + (hunter ? 3 : 0) + (gemPower ? 5 : 0);
                expect(attack, target, damage, damage, "modifier binding mode=" + mode);
                expect(skill, target, hunter ? 13 : 10, hunter ? 13 : 10, "skill excludes attack bonus mode=" + mode);
                skill.type = AbstractCard.CardType.POWER;
                expect(skill, target, hunter ? 13 : 10, hunter ? 13 : 10, "power excludes attack bonus mode=" + mode);
                skill.type = AbstractCard.CardType.SKILL;
            }
        } finally {
            com.megacrit.cardcrawl.helpers.ModHelper.enabledMods = old;
        }
    }

    private static void testLocalTurnEffects() {
        java.lang.reflect.Field[] flags = new java.lang.reflect.Field[0];
        boolean[] original = new boolean[0];
        try {
            if (com.evacipated.cardcrawl.modthespire.Loader.isModLoaded("spireTogether")) {
                Class<?> type = Class.forName("spireTogether.patches.network.CreatureSyncPatches");
                flags = new java.lang.reflect.Field[]{type.getField("syncMonsterPowerAdd"),
                        type.getField("syncMonsterReducePower"), type.getField("syncMonsterLosePower")};
                original = new boolean[flags.length];
                for (int i = 0; i < flags.length; i++) original[i] = flags[i].getBoolean(null);
            }
            for (int clients = 1; clients <= 4; clients++) {
                for (int client = 0; client < clients; client++) {
                    DummyMonster target = new DummyMonster();
                    target.powers.add(new SyncProbe(target, flags));
                    for (int i = 0; i < flags.length; i++) flags[i].setBoolean(null, i != 1);
                    wizardrobe.actions.LocalGemificationAction add = new wizardrobe.actions.LocalGemificationAction(target, false);
                    add.update();
                    add.update();
                    AbstractPower power = target.getPower(wizardrobe.powers.GemificationPower.POWER_ID);
                    check(power != null && power.amount == 1, "local grant counted other clients or repeat updates");
                    for (int i = 0; i < flags.length; i++) check(flags[i].getBoolean(null) == (i != 1), "sync flags not restored");
                    new wizardrobe.actions.LocalGemificationAction(target, false).update();
                    check(power.amount == 2, "legitimate next grant did not stack");
                    new wizardrobe.actions.LocalGemificationAction(target, true).update();
                    check(power.amount == 1, "local reduction incorrect");
                    new wizardrobe.actions.LocalGemificationAction(target, true).update();
                    check(!target.hasPower(wizardrobe.powers.GemificationPower.POWER_ID), "local expiry failed");
                    for (int i = 0; i < flags.length; i++) check(flags[i].getBoolean(null) == (i != 1), "expiry sync flags not restored");
                }
            }
        } catch (ReflectiveOperationException e) { throw new IllegalStateException(e); }
        finally {
            for (int i = 0; i < flags.length; i++) {
                try { flags[i].setBoolean(null, original[i]); }
                catch (IllegalAccessException e) { throw new IllegalStateException(e); }
            }
        }
    }

    private static final class SyncProbe extends AbstractPower {
        private final java.lang.reflect.Field[] flags;
        SyncProbe(AbstractMonster target, java.lang.reflect.Field[] flags) {
            ID = "wizardrobe:SyncProbe"; owner = target; amount = -1; this.flags = flags;
        }
        @Override public void onApplyPower(AbstractPower power, com.megacrit.cardcrawl.core.AbstractCreature target,
                com.megacrit.cardcrawl.core.AbstractCreature source) {
            if (!wizardrobe.powers.GemificationPower.POWER_ID.equals(power.ID)) return;
            try {
                for (java.lang.reflect.Field flag : flags) check(!flag.getBoolean(null), "local grant broadcast not suppressed");
            } catch (IllegalAccessException e) { throw new IllegalStateException(e); }
        }
    }

    private static void testGemCounts(AbstractMonster target) {
        target.powers.removeIf(p -> p instanceof LateBonus || p instanceof BossLateBonus);
        Strike_Red card = new Strike_Red();
        for (int count = 0; count <= 5; count++) {
            if (count > 0) gem(card);
            target.currentHealth = 1000;
            DamageInfo info = new DamageInfo(AbstractDungeon.player, 100);
            com.evacipated.cardcrawl.mod.stslib.damagemods.DamageModifierManager.bindInstigator(info, card);
            target.damage(info);
            int expected = 50;
            check(target.currentHealth == 1000 - expected && target.lastDamageTaken == expected,
                    "gemification actual settlement count=" + count + " target=" + target.id);
            check(wizardrobe.powers.GemificationPower.settle(target, info, 19) == 9,
                    "gemification floor count=" + count);
        }
        guardian.cards.Strike_Guardian nativeCard = new guardian.cards.Strike_Guardian();
        for (int count = 0; count < 7; count++) nativeCard.sockets.add(GuardianMod.socketTypes.RED);
        DamageInfo capped = new DamageInfo(AbstractDungeon.player, 100);
        com.evacipated.cardcrawl.mod.stslib.damagemods.DamageModifierManager.bindInstigator(capped, nativeCard);
        target.currentHealth = 1000;
        target.damage(capped);
        check(target.currentHealth == 950, "native seven gems still receive half damage");
        check(wizardrobe.powers.GemificationPower.settle(target, capped, Integer.MAX_VALUE) == Integer.MAX_VALUE / 2,
                "gemification integer overflow");
        check(wizardrobe.powers.GemificationPower.settle(target, capped, 0) == 0, "gemification zero damage");
    }

    private static final class DummyBoss extends charbosses.bosses.AbstractCharBoss {
        DummyBoss() { super("Gemification Check", "wizardrobe:CheckBoss", 1000, 0, 0, 20, 20, null, 0, 0,
                AbstractPlayer.PlayerClass.IRONCLAD); }
    }

    private static final class BossLateBonus extends AbstractPower {
        BossLateBonus(AbstractMonster monster) { ID = "wizardrobe:BossLateBonusCheck"; owner = monster; amount = -1; }
        @Override public int onLoseHp(int damage) { return damage + 4; }
    }

    private static final class LateBonus extends AbstractPower {
        LateBonus(AbstractMonster monster) { ID = "wizardrobe:LateBonusCheck"; owner = monster; amount = -1; }
        @Override public int onAttacked(DamageInfo info, int damage) { return damage + 4; }
    }

    private static final class DummyMonster extends AbstractMonster {
        DummyMonster() { super("Gem Hunter Check", "wizardrobe:CheckTarget", 100, 0, 0, 20, 20, null); }
        @Override public void takeTurn() { }
        // Test targets have no intent/move; power refresh must not evaluate a missing move.
        @Override public void applyPowers() { }
        @Override protected void getMove(int roll) { }
    }

    private static final class FinalBonus extends AbstractCardModifier {
        @Override public float modifyDamageFinal(float damage, DamageInfo.DamageType type, AbstractCard card, AbstractMonster target) {
            return damage + 2f;
        }
        @Override public AbstractCardModifier makeCopy() { return new FinalBonus(); }
    }
}
