package cn.amethyst.burningelite;

import com.badlogic.gdx.graphics.g2d.SpriteBatch;
import com.evacipated.cardcrawl.modthespire.lib.SpirePatch2;
import com.megacrit.cardcrawl.map.MapRoomNode;
import com.megacrit.cardcrawl.rooms.AbstractRoom;
import com.megacrit.cardcrawl.rooms.MonsterRoomElite;

/**
 * 把所有精英房的地图节点标记为“带火精英”（hasEmeraldKey）。
 * 原版就是靠这个字段给节点画火焰、给战斗加强化、给翡翠钥匙。
 */
public final class MapRoomNodePatches {
    private MapRoomNodePatches() {
    }

    /** 房间被放到地图节点上时立刻打标记（地图生成、MonsterToElite 转换都会走这里）。 */
    @SpirePatch2(clz = MapRoomNode.class, method = "setRoom", paramtypez = {AbstractRoom.class})
    public static class MarkBurningOnSetRoom {
        public static void Postfix(MapRoomNode __instance, Object[] __args) {
            if (__args != null && __args.length > 0 && __args[0] instanceof MonsterRoomElite) {
                __instance.hasEmeraldKey = true;
            }
        }
    }

    /** 兜底：某些模组会直接给 node.room 赋值，每帧检查一次补上标记。 */
    @SpirePatch2(clz = MapRoomNode.class, method = "update", paramtypez = {})
    public static class MarkBurningOnUpdate {
        public static void Postfix(MapRoomNode __instance) {
            if (!__instance.hasEmeraldKey && __instance.room instanceof MonsterRoomElite) {
                __instance.hasEmeraldKey = true;
            }
        }
    }

    @SpirePatch2(clz = MapRoomNode.class, method = "updateEmerald", paramtypez = {})
    public static class ForceFlameUpdate {
        public static void Prefix() {
            BurningEliteFlags.force();
        }

        public static void Postfix() {
            BurningEliteFlags.release();
        }
    }

    @SpirePatch2(clz = MapRoomNode.class, method = "renderEmeraldVfx", paramtypez = {SpriteBatch.class})
    public static class ForceFlameRender {
        public static void Prefix() {
            BurningEliteFlags.force();
        }

        public static void Postfix() {
            BurningEliteFlags.release();
        }
    }
}
