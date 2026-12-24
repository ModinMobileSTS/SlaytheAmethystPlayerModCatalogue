package falconerzhs;

import com.megacrit.cardcrawl.core.Settings;

/**
 * 简体中文提示文本辅助类。
 */
public final class ZhsMessage {

    public static final String FIRST_CARD_EN = "Can only be played as the first card.";
    public static final String FIRST_THREE_EN = "Can only be played as one of your first 3 cards.";

    public static final String FIRST_CARD_ZH = "只能作为本回合打出的第一张牌打出。";
    public static final String FIRST_THREE_ZH = "只能作为本回合打出的前 3 张牌之一打出。";

    private ZhsMessage() {
    }

    public static boolean isChinese() {
        return Settings.language == Settings.GameLanguage.ZHS;
    }

    public static void translateCantUse(com.megacrit.cardcrawl.cards.AbstractCard card) {
        if (card == null || card.cantUseMessage == null) {
            return;
        }
        if (!isChinese()) {
            return;
        }
        if (FIRST_CARD_EN.equals(card.cantUseMessage.trim())) {
            card.cantUseMessage = FIRST_CARD_ZH;
        } else if (FIRST_THREE_EN.equals(card.cantUseMessage.trim())) {
            card.cantUseMessage = FIRST_THREE_ZH;
        }
    }
}
