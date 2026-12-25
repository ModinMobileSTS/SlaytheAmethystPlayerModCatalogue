package energyorbit;

/**
 * 单个能量粒子的数据容器（对象池元素）。
 *
 * <p>所有字段都由 {@link EnergyOrbitSystem} / {@link EnergyOrbitPreview} 复用，
 * 运行期间不会 new 新对象。坐标采用“相对角色胸口的伪 3D 坐标系”：</p>
 * <ul>
 *   <li>x：屏幕水平方向</li>
 *   <li>y：屏幕垂直方向（向上为正）</li>
 *   <li>z：朝向镜头为正、远离镜头为负；投影缩放 = focal / (focal + z)</li>
 * </ul>
 * 单位与 {@code drawX / drawY} 相同（像素），因此可以直接叠加到角色坐标上。
 */
final class EnergyParticle {

    // ---------------- 状态机 ----------------

    /** 当前粒子状态。 */
    ParticleState state = ParticleState.HIDDEN;

    /** 在当前状态中已经过的模拟时间（秒）。 */
    float stateTime;

    /** 启动的错峰/蓄力延迟（秒）；大于 0 时表示“已锁定但还没启动”。 */
    float delay;

    /** 本次消耗使用的表现风格（攻击 / 技能 / 能力 / 诅咒）。 */
    SpendStyle spendStyle = SpendStyle.GENERIC;

    // ---------------- 伪 3D 位置与速度 ----------------

    float x, y, z;
    float vx, vy, vz;

    /** 本步累积的力（每步结束清零）。 */
    float fx, fy, fz;

    /** 轨道锚点（每步根据时间重新计算）。 */
    float ax, ay, az;

    /** 攻击牌：砸向的目标位置（相对胸口）。 */
    float strikeX, strikeY;

    /** 攻击牌：弧线偏移量（世界单位，逐粒子不同，让轨迹不是直线）。 */
    float strikeArc;

    /** 攻击牌：目标下标（多目标分裂时用来分配）。 */
    int strikeTarget = -1;

    // ---------------- 轨道参数（逐粒子差异化，避免整齐划一） ----------------

    /** 轨道起始角度。 */
    float orbitAngle;
    /** 轨道半径系数。 */
    float orbitRadiusScale;
    /** 轨道高度系数。 */
    float orbitHeightScale;
    /** 上下漂浮相位。 */
    float bobPhase;
    /** 上下漂浮频率。 */
    float bobSpeed;
    /** 绕角色旋转速度系数。 */
    float spinScale;
    /** 噪声/抖动相位种子。 */
    float seed;

    // ---------------- 外观 ----------------

    float scale = 1.0f;
    float alpha = 0.0f;
    float rotation;
    float spinVelocity;

    /** 配色随机系数（0~1），用于计算 tintR/tintG/tintB。 */
    float tintT = 0.5f;
    /** 逐粒子底色，避免每次渲染都算色相。 */
    float tintR = 0.45f, tintG = 0.82f, tintB = 1.0f;
    /** 白色高光强度（蓄力/坍缩/闪烁时使用）。 */
    float flashGlow;

    /** 实际使用的几何样式（由 {@link EnergyOrbitConfig#shape} 解析而来）。 */
    ParticleShape shape = ParticleShape.GLOW;
    /** 样式挑选用的随机数（0~1），改设置时可用同一随机数重新解析，保持稳定。 */
    float shapeRoll;

    // ---------------- 反馈计时 ----------------

    /** 能量不足的抖动剩余时间（秒）。 */
    float rejectTimer;

    /** 闪烁次数（回合结束残留闪烁 / 消散的最后一下亮光）。 */
    int flashCount;

    /** 闪烁计时。 */
    float flashTimer;

    /** 本颗粒子的淡出时长（秒）；0 表示使用 {@link EnergyOrbitConfig#despawnDuration}。 */
    float fadeTime;

    // ---------------- 投影缓存（每帧重新计算一次） ----------------

    /** 本帧投影后的屏幕坐标与尺寸。 */
    float sx, sy, ssize, salpha;

    /** 上一帧的屏幕坐标与尺寸，用于拉丝拖尾。 */
    float prevSx, prevSy, prevSsize;

    /** 是否处于“悬浮轨道”状态（计入当前显示数量）。 */
    boolean isDisplayed() {
        return state == ParticleState.ORBIT || state == ParticleState.BURST;
    }

    /** 是否需要参与绘制。 */
    boolean isVisible() {
        return state != ParticleState.HIDDEN && alpha > 0.01f && scale > 0.02f;
    }

    /** 回收进对象池，并复位所有计时与外观数据。 */
    void hide() {
        state = ParticleState.HIDDEN;
        stateTime = 0.0f;
        delay = 0.0f;
        spendStyle = SpendStyle.GENERIC;
        x = y = z = 0.0f;
        vx = vy = vz = 0.0f;
        fx = fy = fz = 0.0f;
        strikeX = 0.0f;
        strikeY = 0.0f;
        strikeArc = 0.0f;
        strikeTarget = -1;
        scale = 1.0f;
        alpha = 0.0f;
        rotation = 0.0f;
        flashGlow = 0.0f;
        rejectTimer = 0.0f;
        flashCount = 0;
        flashTimer = 0.0f;
        fadeTime = 0.0f;
        salpha = 0.0f;
        ssize = 0.0f;
        // 屏幕缓存也一并清掉：下一轮生成的粒子不会从上一轮的位置拖出残影
        sx = 0.0f;
        sy = 0.0f;
        prevSx = 0.0f;
        prevSy = 0.0f;
        prevSsize = 0.0f;
    }
}
