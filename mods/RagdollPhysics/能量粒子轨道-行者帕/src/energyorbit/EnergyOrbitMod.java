package energyorbit;

import basemod.BaseMod;
import basemod.interfaces.OnPlayerTurnStartSubscriber;
import basemod.interfaces.OnStartBattleSubscriber;
import basemod.interfaces.PostBattleSubscriber;
import basemod.interfaces.PostDeathSubscriber;
import basemod.interfaces.PostInitializeSubscriber;
import com.evacipated.cardcrawl.modthespire.lib.SpireInitializer;
import com.megacrit.cardcrawl.rooms.AbstractRoom;

/**
 * 模组入口。
 *
 * <p>本模组不注册任何卡牌 / 遗物 / 角色，只借用 BaseMod 的生命周期回调把
 * “回合开始 / 战斗开始 / 战斗结束 / 死亡” 事件转交给 {@link EnergyOrbitSystem}，
 * 并在初始化完成后注册模组徽章与设置面板；其余行为（更新、渲染、出牌能量差值、
 * 能量不足、回合结束）通过 {@code @SpirePatch2} 实现。</p>
 *
 * <p>与父模组（Ragdoll Physics）没有任何代码或资源依赖，完全独立。</p>
 */
@SpireInitializer
public class EnergyOrbitMod implements OnPlayerTurnStartSubscriber, OnStartBattleSubscriber,
        PostBattleSubscriber, PostDeathSubscriber, PostInitializeSubscriber {

    public EnergyOrbitMod() {
        // 只从主类订阅一次，避免产生永不释放的重复订阅者
        BaseMod.subscribe(this);
    }

    public static void initialize() {
        // 先读存档，保证第一次进战斗时用的就是玩家上次的设定
        EnergyOrbitSettings.load();
        new EnergyOrbitMod();
    }

    @Override
    public void receivePostInitialize() {
        // 徽章 + 设置面板（BaseMod 的 Mods 列表里可打开）
        EnergyOrbitSettingsPanel.register();
        EnergyOrbitSystem.get().applySettings();
    }

    @Override
    public void receiveOnPlayerTurnStart() {
        EnergyOrbitSystem.get().onPlayerTurnStart();
    }

    @Override
    public void receiveOnBattleStart(AbstractRoom room) {
        EnergyOrbitSystem.get().onBattleStart();
    }

    @Override
    public void receivePostBattle(AbstractRoom room) {
        EnergyOrbitSystem.get().onBattleEnd();
    }

    @Override
    public void receivePostDeath() {
        EnergyOrbitSystem.get().onPlayerDeath();
    }
}
