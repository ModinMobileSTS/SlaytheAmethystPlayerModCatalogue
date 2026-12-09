package anonironfeminization;

import basemod.BaseMod;
import basemod.interfaces.PostInitializeSubscriber;
import com.evacipated.cardcrawl.modthespire.lib.SpireInitializer;
import feminization.utils.CharacterSelectionInfo;
import feminization.utils.FeminizationUtil;

/**
 * 把钢板爱音(AnonIron)自带的两套皮肤注册进 Feminization 的战士(铁甲战士)皮肤列表。
 * 只注册数据，不修改原模组 jar。
 */
@SpireInitializer
public class AnonSkinPatchMod implements PostInitializeSubscriber {

    /** 校服 */
    public static final String SKIN_ID_SCHOOL = "ironclad_anon";
    /** 私服 */
    public static final String SKIN_ID_CASUAL = "ironclad_anon2";

    public static final String SKIN_NAME_SCHOOL = "\u7231\u97f3\u6821\u670d"; // 爱音校服
    public static final String SKIN_NAME_CASUAL = "\u7231\u97f3\u79c1\u670d"; // 爱音私服

    public static final String ATLAS_SCHOOL = "AnonResources/img/mygo/data-00137-u000_templete_mygo.atlas";
    public static final String ATLAS_CASUAL = "AnonResources/img/mygo/another/data-00137-u000_templete_mygo.atlas";
    public static final String SKELETON_JSON = "AnonResources/img/mygo/chara-builddata-00137-u000_templete_mygo.json";

    public static void initialize() {
        BaseMod.subscribe(new AnonSkinPatchMod());
    }

    @Override
    public void receivePostInitialize() {
        ensureRegistered();
    }

    /** 幂等注册，避免重复条目。 */
    public static void ensureRegistered() {
        synchronized (AnonSkinPatchMod.class) {
            try {
                addIfAbsent(SKIN_ID_SCHOOL, SKIN_NAME_SCHOOL, ATLAS_SCHOOL);
                addIfAbsent(SKIN_ID_CASUAL, SKIN_NAME_CASUAL, ATLAS_CASUAL);
            } catch (Throwable t) {
                System.out.println("[AnonIronFeminization] register skins failed: " + t);
                t.printStackTrace();
            }
        }
    }

    private static void addIfAbsent(String id, String name, String atlas) {
        if (FeminizationUtil.ironcladSelections == null) {
            return;
        }
        for (int i = 0; i < FeminizationUtil.ironcladSelections.size(); i++) {
            CharacterSelectionInfo existing = FeminizationUtil.ironcladSelections.get(i);
            if (existing != null && id.equals(existing.id)) {
                return;
            }
        }
        CharacterSelectionInfo info = new CharacterSelectionInfo.Builder()
                .id(id)
                .name(name)
                .atlas(atlas)
                .json(SKELETON_JSON)
                .create();
        FeminizationUtil.ironcladSelections.add(info);
        System.out.println("[AnonIronFeminization] registered skin " + id + ", total="
                + FeminizationUtil.ironcladSelections.size());
    }
}
