package longmapcompat;

import com.megacrit.cardcrawl.dungeons.AbstractDungeon;
import com.megacrit.cardcrawl.map.MapRoomNode;
import com.megacrit.cardcrawl.rooms.AbstractRoom;
import com.megacrit.cardcrawl.rooms.EventRoom;
import com.megacrit.cardcrawl.rooms.MonsterRoom;
import com.megacrit.cardcrawl.rooms.MonsterRoomElite;
import com.megacrit.cardcrawl.rooms.RestRoom;
import com.megacrit.cardcrawl.rooms.ShopRoom;
import com.megacrit.cardcrawl.rooms.TreasureRoom;
import longmap.Rules;

import java.util.ArrayList;

/**
 * 崩坠恶人模式下的房间分配。
 * 崩坠会把地图整体上下颠倒：旅行起点变成 y = 行数-1（最上面一行），
 * BOSS 前一行变成 y = 0。因此长路原版「y==0 固定普通敌人、最后一行为篝火」的语义要整体对调。
 */
public final class EvilFill {

    private static final int MON = 0;
    private static final int ELITE = 1;
    private static final int EVENT = 2;
    private static final int SHOP = 3;
    private static final int REST = 4;
    private static final int CHEST = 5;

    private EvilFill() {
    }

    public static ArrayList<ArrayList<MapRoomNode>> fill(ArrayList<ArrayList<MapRoomNode>> map, Rules r) {
        int h = map.size();
        int startRow = h - 1;     // 翻转后：旅行起点（最上面一行）
        int endRow = 0;           // 翻转后：BOSS 前一行
        int[] weights = r.weights;
        int sum = 0;
        if (weights != null) {
            for (int w : weights) {
                sum += w;
            }
        }

        long seedBefore = AbstractDungeon.mapRng == null ? 0L : AbstractDungeon.mapRng.counter;
        int elites = 0;
        MapRoomNode reserve = null;

        // 逆序（y 从大到小）遍历：翻转后父节点在更大的 y，这样「连续精英/商店」判定才能拿到已分配的房间
        for (int y = h - 1; y >= 0; --y) {
            ArrayList<MapRoomNode> row = map.get(y);
            if (row == null) {
                continue;
            }
            for (MapRoomNode n : row) {
                if (n == null || !n.hasEdges()) {
                    continue;
                }
                int kind = pick(n, r, weights, sum, startRow, endRow, h);
                n.setRoom(room(kind));
                if (kind == ELITE) {
                    ++elites;
                }
                if (n.y == startRow || n.y == endRow || isChestRow(n.y, r, h)) {
                    continue;
                }
                if (reserve == null
                        || Math.abs(n.y - h / 2) < Math.abs(reserve.y - h / 2)) {
                    reserve = n;
                }
            }
        }

        // 保底：权重给了精英却一个都没抽到，就在地图中段强制放一个
        if (elites == 0 && weights != null && weights[ELITE] > 0 && reserve != null) {
            reserve.setRoom(room(ELITE));
        }

        Compat.logger.info("[LongMap] " + AbstractDungeon.id + " evil fill rows=" + h
                + " rngCounter " + seedBefore + "->" + (AbstractDungeon.mapRng == null ? 0L : AbstractDungeon.mapRng.counter));
        return map;
    }

    private static int pick(MapRoomNode n, Rules r, int[] weights, int sum,
                            int startRow, int endRow, int h) {
        if (n.y == endRow) {
            // BOSS 前一行的位置（翻转后在最下面）
            return r.lastFire ? REST : roll(n, r, weights, sum);
        }
        if (n.y == startRow) {
            // 开局第一行（翻转后在最上面）
            return MON;
        }
        if (isChestRow(n.y, r, h)) {
            return CHEST;
        }
        return roll(n, r, weights, sum);
    }

    private static int roll(MapRoomNode n, Rules r, int[] weights, int sum) {
        if (weights == null) {
            return MON;
        }
        boolean elite = true;
        boolean shop = true;
        if (n.getParents() != null) {
            for (MapRoomNode p : n.getParents()) {
                if (p == null) {
                    continue;
                }
                AbstractRoom pr = p.room;
                if (!r.repeatElite && pr instanceof MonsterRoomElite) {
                    elite = false;
                }
                if (!r.repeatShop && pr instanceof ShopRoom) {
                    shop = false;
                }
            }
        }
        int total = sum - (elite ? 0 : weights[ELITE]) - (shop ? 0 : weights[SHOP]);
        if (total <= 0 || AbstractDungeon.mapRng == null) {
            return MON;
        }
        int roll = AbstractDungeon.mapRng.random(total - 1);
        for (int i = 0; i < 6; ++i) {
            if (i == ELITE && !elite) {
                continue;
            }
            if (i == SHOP && !shop) {
                continue;
            }
            if ((roll -= weights[i]) < 0) {
                return i;
            }
        }
        return MON;
    }

    /** 与长路原版一致：宝箱固定层按 (行数-1)*k/(宝箱数+1) 均分 */
    private static boolean isChestRow(int y, Rules r, int h) {
        int chests = r.chests;
        for (int k = 1; k <= chests; ++k) {
            if (y == Math.round((float) ((h - 1) * k) / ((float) chests + 1.0F))) {
                return true;
            }
        }
        return false;
    }

    private static AbstractRoom room(int kind) {
        switch (kind) {
            case ELITE:
                return new MonsterRoomElite();
            case EVENT:
                return new EventRoom();
            case SHOP:
                return new ShopRoom();
            case REST:
                return new RestRoom();
            case CHEST:
                return new TreasureRoom();
            default:
                return new MonsterRoom();
        }
    }
}
