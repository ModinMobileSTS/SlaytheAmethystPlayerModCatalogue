package wizardrobe.blights;

import com.megacrit.cardcrawl.blights.AbstractBlight;

/** Lobby blight (Spire Together custom rooms): gemless cards deal 30% less, gemmed cards deal 30% more damage. */
public final class GemHunter extends AbstractBlight {
    public static final String ID = "wizardrobe:GemHunter";
    public static final String NAME = "宝石猎人";
    public static final String DESCRIPTION = "没有镶嵌宝石的牌对敌人造成的伤害降低 #r30% ；镶嵌宝石的牌对敌人造成的伤害提高 #g30% 。 NL 空孔不算镶嵌宝石。 NL 先计入力量、易伤等全部加成，再按比例计算并向上取整。";

    public GemHunter() {
        super(ID, NAME, DESCRIPTION, "trophy.png", true);
    }
}
