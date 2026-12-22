package pclcustomchar;

import pinacolada.resources.PCLCharacterConfig;
import pinacolada.resources.PCLPlayerData;
import pinacolada.resources.loadout.PCLLoadout;

/*
 * Fabricate player data of a player-made character. Every custom character uses the same class, the
 * concrete instance is selected through its resource bundle.
 */
public class CustomCharPlayerData extends PCLPlayerData<CustomCharResources, PCLCharacterConfig, CustomCharCharacter> {
    private CustomCharLoadout coreLoadout;

    public CustomCharPlayerData(CustomCharResources resources) {
        super(resources);
    }

    @Override
    public Class<CustomCharCharacter> getCharacterClass() {
        return CustomCharCharacter.class;
    }

    @Override
    public PCLCharacterConfig getConfig() {
        return new PCLCharacterConfig(this.resources.ID);
    }

    @Override
    public PCLLoadout getCoreLoadout() {
        if (this.coreLoadout == null) {
            this.coreLoadout = new CustomCharLoadout(this.resources);
        }
        return this.coreLoadout;
    }

    @Override
    public CustomCharCharacter createCharacter() {
        return new CustomCharCharacter(this);
    }

    /* Character editors: the player is allowed to tune everything */

    @Override
    public boolean canEditCore() {
        return true;
    }

    @Override
    public boolean canEditPool() {
        return true;
    }

    @Override
    public boolean canChangeSkin() {
        return true;
    }

    @Override
    public boolean canUseCustom() {
        return true;
    }

    @Override
    public boolean canUseCustomColorless() {
        return true;
    }

    @Override
    public boolean customDisablesProgression() {
        return false;
    }
}
