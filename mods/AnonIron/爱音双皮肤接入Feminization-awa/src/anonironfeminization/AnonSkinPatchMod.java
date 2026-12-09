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

    /**
     * Feminization 会用游戏自带的 Spine 3.8 解析这两个皮肤的 atlas/json，
     * 而 AnonIron 自带的 mygo 骨架是 4.x 格式（会报 Named value not found: time 并崩溃），
     * 因此这里统一指向 Feminization 自带的合法骨架；实际画面仍由 AnonIron 的渲染补丁绘制。
     */
    public static final String SKIN_ATLAS = "feminizationResources/images/characters/ironclad-2/idle/skeleton.atlas";
    public static final String SKIN_JSON = "feminizationResources/images/characters/ironclad-2/idle/skeleton.json";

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
                addIfAbsent(SKIN_ID_SCHOOL, SKIN_NAME_SCHOOL);
                addIfAbsent(SKIN_ID_CASUAL, SKIN_NAME_CASUAL);
            } catch (Throwable t) {
                System.out.println("[AnonIronFeminization] register skins failed: " + t);
                t.printStackTrace();
            }
        }
    }

    private static void addIfAbsent(String id, String name) {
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
                .atlas(SKIN_ATLAS)
                .json(SKIN_JSON)
                .create();
        FeminizationUtil.ironcladSelections.add(info);
        System.out.println("[AnonIronFeminization] registered skin " + id + ", total="
                + FeminizationUtil.ironcladSelections.size());
    }
}
