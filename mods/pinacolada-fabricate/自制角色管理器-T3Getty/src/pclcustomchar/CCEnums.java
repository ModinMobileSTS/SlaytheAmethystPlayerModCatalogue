package pclcustomchar;

import com.evacipated.cardcrawl.modthespire.lib.SpireEnum;
import com.megacrit.cardcrawl.cards.AbstractCard;
import com.megacrit.cardcrawl.characters.AbstractPlayer;
import com.megacrit.cardcrawl.helpers.CardLibrary;

/*
 * Fixed pool of enum constants used by the custom characters. Each custom character slot maps to one
 * card color / library type / player class triple. Enum constants cannot be created at runtime, so a
 * fixed maximum number of slots is reserved here.
 */
public final class CCEnums {
    public static final int MAX_CHARACTERS = 4;

    private CCEnums() {
    }

    public static AbstractCard.CardColor color(int slot) {
        switch (slot) {
            case 0:
                return CardColors.CC_1;
            case 1:
                return CardColors.CC_2;
            case 2:
                return CardColors.CC_3;
            case 3:
                return CardColors.CC_4;
            default:
                return null;
        }
    }

    public static CardLibrary.LibraryType libraryType(int slot) {
        switch (slot) {
            case 0:
                return LibraryTypes.CC_1;
            case 1:
                return LibraryTypes.CC_2;
            case 2:
                return LibraryTypes.CC_3;
            case 3:
                return LibraryTypes.CC_4;
            default:
                return null;
        }
    }

    public static AbstractPlayer.PlayerClass playerClass(int slot) {
        switch (slot) {
            case 0:
                return PlayerClasses.CC_1;
            case 1:
                return PlayerClasses.CC_2;
            case 2:
                return PlayerClasses.CC_3;
            case 3:
                return PlayerClasses.CC_4;
            default:
                return null;
        }
    }

    public static class CardColors {
        @SpireEnum
        public static AbstractCard.CardColor CC_1;
        @SpireEnum
        public static AbstractCard.CardColor CC_2;
        @SpireEnum
        public static AbstractCard.CardColor CC_3;
        @SpireEnum
        public static AbstractCard.CardColor CC_4;
    }

    public static class LibraryTypes {
        @SpireEnum
        public static CardLibrary.LibraryType CC_1;
        @SpireEnum
        public static CardLibrary.LibraryType CC_2;
        @SpireEnum
        public static CardLibrary.LibraryType CC_3;
        @SpireEnum
        public static CardLibrary.LibraryType CC_4;
    }

    public static class PlayerClasses {
        @SpireEnum
        public static AbstractPlayer.PlayerClass CC_1;
        @SpireEnum
        public static AbstractPlayer.PlayerClass CC_2;
        @SpireEnum
        public static AbstractPlayer.PlayerClass CC_3;
        @SpireEnum
        public static AbstractPlayer.PlayerClass CC_4;
    }
}
