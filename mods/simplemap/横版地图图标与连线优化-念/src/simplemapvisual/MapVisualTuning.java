package simplemapvisual;

import com.badlogic.gdx.graphics.Color;
import com.badlogic.gdx.graphics.Pixmap;
import com.badlogic.gdx.graphics.Texture;
import com.megacrit.cardcrawl.core.Settings;
import com.megacrit.cardcrawl.map.MapEdge;
import com.megacrit.cardcrawl.map.MapRoomNode;
import com.megacrit.cardcrawl.rooms.AbstractRoom;
import com.megacrit.cardcrawl.rooms.EventRoom;
import com.megacrit.cardcrawl.rooms.MonsterRoomElite;
import com.megacrit.cardcrawl.rooms.RestRoom;
import com.megacrit.cardcrawl.rooms.ShopRoom;
import com.megacrit.cardcrawl.rooms.TreasureRoom;
import simplemap.patch.MapSize;
import simplemap.patch.ShrinkMap;

/**
 * 横版（缩小）地图的视觉参数集中在这里：
 * 图标大小按房间间距自适应，连线粗细同样按间距计算，房间类型用颜色区分。
 */
public final class MapVisualTuning {

    /** 房间图标贴图在 MapRoomNode.render 里是按 128x128 绘制的。 */
    private static final float ICON_TEX_SIZE = 128f;
    /** 图标显示尺寸占相邻房间间距的比例。 */
    private static final float ICON_SIZE_RATIO = 0.60f;
    /** 大小脉冲幅度（原版可达房间会从 0.5 抖动到 1.25，这里压缩成很小的幅度）。 */
    private static final float PULSE_MIN = 0.88f;
    private static final float PULSE_MAX = 1.06f;
    /** 原版 MapRoomNode.scale 的“静止”值与脉冲跨度。 */
    private static final float VANILLA_IDLE_SCALE = 0.5f;
    private static final float PULSE_SPAN = 0.75f;
    /** 当前不可前往的房间压暗系数。 */
    private static final float UNAVAILABLE_BRIGHTNESS = 0.62f;

    private static final float LINE_THICKNESS_RATIO = 0.13f;
    private static final int MIN_LINE_TEX_SIZE = 8;
    private static final int MAX_LINE_TEX_SIZE = 32;

    private static final float DEFAULT_ROWS = 15f;
    private static final float DEFAULT_COLS = 7f;

    private static final Color ELITE_TINT = new Color(0.98f, 0.30f, 0.28f, 1f);
    private static final Color REST_TINT = new Color(1.00f, 0.62f, 0.20f, 1f);
    private static final Color TREASURE_TINT = new Color(1.00f, 0.87f, 0.30f, 1f);
    private static final Color EVENT_TINT = new Color(0.78f, 0.55f, 0.98f, 1f);
    private static final Color SHOP_TINT = new Color(0.36f, 0.86f, 0.80f, 1f);

    private static final Color EDGE_DIM = new Color(0.46f, 0.47f, 0.50f, 1f);
    private static final Color EDGE_READY = new Color(0.56f, 0.81f, 1.00f, 1f);
    private static final Color EDGE_TAKEN = new Color(0.30f, 0.34f, 0.40f, 1f);

    private static Texture lineTexture = null;

    private MapVisualTuning() {
    }

    /** 相邻两行/两列房间之间的距离（像素，已包含 Settings.scale）。 */
    public static float spacingPixels() {
        float rows = MapSize.expectedHeight;
        float cols = MapSize.expectedWidth;
        if (rows < 2f) {
            rows = DEFAULT_ROWS;
        }
        if (cols < 2f) {
            cols = DEFAULT_COLS;
        }
        float acrossRows = ShrinkMap.SHRUNK_MAP_WIDTH / rows;
        float acrossCols = ShrinkMap.SHRUNK_MAP_HEIGHT / cols;
        float spacing = Math.min(acrossRows, acrossCols);
        float min = 40f * Settings.scale;
        float max = 400f * Settings.scale;
        if (spacing < min) {
            spacing = min;
        }
        if (spacing > max) {
            spacing = max;
        }
        return spacing;
    }

    /** 把原版 MapRoomNode.scale 换算成本补丁使用的大小。 */
    public static float iconScale(float vanillaScale) {
        float base = spacingPixels() * ICON_SIZE_RATIO / (ICON_TEX_SIZE * Settings.scale);
        float pulse = (vanillaScale - VANILLA_IDLE_SCALE) / PULSE_SPAN;
        if (pulse < 0f) {
            pulse = 0f;
        }
        if (pulse > 1f) {
            pulse = 1f;
        }
        return base * (PULSE_MIN + (PULSE_MAX - PULSE_MIN) * pulse);
    }

    /**
     * 原版用 AVAILABLE_COLOR(0.09,0.13,0.17) 表示“可前往”，用 NOT_TAKEN_COLOR(0.34,0.34,0.34) 表示“不可前往”。
     * 这里靠颜色特征判断，避免修改原版字段。
     */
    public static boolean looksAvailable(Color color) {
        return color != null && color.r < 0.25f && (color.b - color.r) > 0.02f;
    }

    /** 返回按房间类型着色后的节点颜色；不需要着色时返回 null。 */
    public static Color tintedNodeColor(MapRoomNode node) {
        if (node == null) {
            return null;
        }
        Color tint = tintFor(node.room);
        if (tint == null) {
            return null;
        }
        Color base = node.color;
        float brightness = looksAvailable(base) ? 1f : UNAVAILABLE_BRIGHTNESS;
        float alpha = base == null ? 1f : base.a;
        return new Color(tint.r * brightness, tint.g * brightness, tint.b * brightness, alpha);
    }

    private static Color tintFor(AbstractRoom room) {
        if (room == null) {
            return null;
        }
        if (room instanceof MonsterRoomElite) {
            return ELITE_TINT;
        }
        if (room instanceof RestRoom) {
            return REST_TINT;
        }
        if (room instanceof TreasureRoom) {
            return TREASURE_TINT;
        }
        if (room instanceof EventRoom) {
            return EVENT_TINT;
        }
        if (room instanceof ShopRoom) {
            return SHOP_TINT;
        }
        return null;
    }

    /** 连线颜色：已走过＝灰蓝、可前往＝亮蓝、其他＝浅灰。每次都返回新对象，避免污染原版共享颜色实例。 */
    public static Color edgeColor(MapEdge edge) {
        if (edge == null) {
            return null;
        }
        if (edge.taken) {
            return new Color(EDGE_TAKEN);
        }
        if (looksAvailable(edge.color)) {
            return new Color(EDGE_READY);
        }
        return new Color(EDGE_DIM);
    }

    /** 用于绘制连线的纯白贴图边长（像素单位，原版会再乘一次 Settings.scale）。 */
    public static int lineTextureSize() {
        int size = Math.round(spacingPixels() * LINE_THICKNESS_RATIO / Math.max(0.01f, Settings.scale));
        if (size < MIN_LINE_TEX_SIZE) {
            size = MIN_LINE_TEX_SIZE;
        }
        if (size > MAX_LINE_TEX_SIZE) {
            size = MAX_LINE_TEX_SIZE;
        }
        return size;
    }

    /** 供 Simple Map 的线延长贴图替换使用：纯白、可被 sb.setColor 染色。 */
    public static Texture lineTexture() {
        if (lineTexture != null && lineTexture.getTextureObjectHandle() != 0) {
            return lineTexture;
        }
        try {
            int size = lineTextureSize();
            Pixmap pixmap = new Pixmap(size, size, Pixmap.Format.RGBA8888);
            pixmap.setColor(Color.WHITE);
            pixmap.fill();
            Texture texture = new Texture(pixmap);
            texture.setFilter(Texture.TextureFilter.Linear, Texture.TextureFilter.Linear);
            pixmap.dispose();
            lineTexture = texture;
            return lineTexture;
        } catch (Throwable t) {
            lineTexture = null;
            return null;
        }
    }
}
