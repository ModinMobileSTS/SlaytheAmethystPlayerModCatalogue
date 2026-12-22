package pclcustomchar;

import pinacolada.resources.AbstractImages;
import pinacolada.ui.PCLEnergyOrb;

/*
 * Image resources of a custom character. Card frames, card energy orbs and affinity icons are reused
 * from Fabricate's own "pcl" image set, while the character select button / background and the default
 * in-game appearance fall back to the vanilla assets (the appearance can be changed in-game with
 * Fabricate's skin picker).
 */
public class CustomCharImages extends AbstractImages {
    public static final String CHAR_BUTTON = "images/ui/charSelect/ironcladButton.png";
    public static final String CHAR_BACKGROUND = "images/ui/charSelect/ironcladPortrait.jpg";
    public static final String CHAR_PORTRAIT = "images/characters/ironclad/idle/ironclad.png";
    public static final String SHOULDER1 = "images/characters/ironclad/shoulder.png";
    public static final String SHOULDER2 = "images/characters/ironclad/shoulder2.png";
    public static final String CORPSE = "images/characters/ironclad/corpse.png";
    public static final String SKELETON_ATLAS = "images/characters/ironclad/idle/skeleton.atlas";
    public static final String SKELETON_JSON = "images/characters/ironclad/idle/skeleton.json";

    private static final String ENERGY_ORB_BASE = "images/pcl/ui/energy/BaseLayer.png";
    private static final String ENERGY_ORB_TOP1 = "images/pcl/ui/energy/TopLayer1.png";
    private static final String ENERGY_ORB_TOP2 = "images/pcl/ui/energy/TopLayer2.png";
    private static final String ENERGY_ORB_TOP3 = "images/pcl/ui/energy/TopLayer3.png";
    private static final String ENERGY_ORB_TOP4 = "images/pcl/ui/energy/TopLayer4.png";
    private static final String ENERGY_ORB_FLASH = "images/pcl/ui/energy/OrbFlash.png";
    private static final String ENERGY_ORB_BORDER = "images/pcl/ui/energy/BaseBorder.png";

    public CustomCharImages() {
        super("pcl");
    }

    @Override
    public String getCharButtonPath() {
        return CHAR_BUTTON;
    }

    @Override
    public String getCharBackgroundPath() {
        return CHAR_BACKGROUND;
    }

    @Override
    public String getCharacterPath() {
        return CHAR_PORTRAIT;
    }

    @Override
    public PCLEnergyOrb createEnergyOrb() {
        return this.createEnergyOrb(ENERGY_ORB_BASE, ENERGY_ORB_TOP1, ENERGY_ORB_TOP2, ENERGY_ORB_TOP3, ENERGY_ORB_TOP4, ENERGY_ORB_FLASH, ENERGY_ORB_BORDER);
    }
}
