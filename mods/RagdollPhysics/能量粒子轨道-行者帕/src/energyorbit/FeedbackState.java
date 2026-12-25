package energyorbit;

/**
 * 全局反馈状态机。
 *
 * <p>同一时刻只有一种“主体反馈”，避免多种特效互相抢夺粒子：</p>
 * <pre>
 * INACTIVE --进入战斗--> IDLE
 * IDLE     --打牌消耗--> COLLAPSING --(坍缩结束)--> IDLE
 * IDLE     --费用不足--> REJECTING  --(0.3s)--> IDLE
 * IDLE     --回合结束--> TURN_END   --(外扩+收拢)-->&gt; INACTIVE
 * 回合开始 --> TURN_START --(窗口结束)--> IDLE
 * 任意状态 --战斗结束/死亡/离开战斗--> SHUTDOWN --> INACTIVE
 * </pre>
 *
 * <p>优先级：SHUTDOWN &gt; TURN_END &gt; COLLAPSING &gt; REJECTING &gt; TURN_START &gt; IDLE。
 * 高优先级的反馈会打断低优先级反馈，低优先级的反馈不会干扰高优先级反馈。</p>
 */
public enum FeedbackState {
    /** 未激活：非战斗场景、战斗结束或尚未开始。不更新、不渲染。 */
    INACTIVE,
    /** 常规悬浮（可接受新的反馈）。 */
    IDLE,
    /** 打牌消耗能量的坍缩吸入。 */
    COLLAPSING,
    /** 能量不足的拒绝反馈（抖动 + 红闪 + 轻屏震）。 */
    REJECTING,
    /** 回合结束的归位蓄力。 */
    TURN_END,
    /** 回合开始的爆散落回。 */
    TURN_START,
    /** 收尾中：粒子快速消散，随后清理为 INACTIVE。 */
    SHUTDOWN
}
