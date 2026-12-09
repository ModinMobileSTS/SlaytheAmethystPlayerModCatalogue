package randomforesight;

import basemod.IUIElement;

/**
 * 设置面板里由 {@link SettingsList} 统一摆放的控件。
 *
 * <p>控件不再自己写死 Y：位置由列表按加入顺序从上往下排，因此以后加多少选项都不用改坐标，
 * {@link ConfigButton}（重置为默认）放在最后就永远在最后。</p>
 */
public interface ScrollItem extends IUIElement {

    /** 这个控件占用的行高（含行间距），用来自动排列。 */
    float pitch();

    /** 设定控件的世界坐标 Y（内部同时把 hitbox 挪过去）。 */
    void setY(float y);

    /**
     * 这个控件此刻是否正被拖动（例如正在拉滑条）。
     * 返回 {@code true} 时列表不再响应上下滑动，免得一边拉滑条一边整页乱跑。
     */
    default boolean blocksScroll() {
        return false;
    }
}
