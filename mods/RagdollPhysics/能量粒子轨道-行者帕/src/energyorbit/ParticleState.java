package energyorbit;

/**
 * 单个粒子的状态机。
 *
 * <pre>
 * HIDDEN --能量增加--> ORBIT
 * HIDDEN --回合开始爆散--> BURST --(burstSettleTime)--> ORBIT
 * ORBIT  --技能/能力/诅咒牌--> COLLAPSE --(坍缩结束)--> HIDDEN
 * ORBIT  --攻击牌--> STRIKE --(命中目标)--> HIDDEN
 * ORBIT  --能量减少--> DESPAWN  --(淡出结束)--> HIDDEN
 * ORBIT  --回合结束--> TURN_END_OUT --(0.1s)--> TURN_END_IN --(收拢结束)--> HIDDEN
 * </pre>
 *
 * <p>“能量不足”的抖动/红闪是叠加在 ORBIT / BURST 上的短时修饰（{@code rejectTimer}），
 * 由全局状态机 {@link FeedbackState#REJECTING} 统一指挥，不打断粒子本身的状态。</p>
 */
public enum ParticleState {
    /** 未使用（对象池中的空闲槽位）。 */
    HIDDEN,
    /** 常规悬浮：弹簧约束在轨道锚点上，受斥力与噪声影响。 */
    ORBIT,
    /** 回合开始的爆散：低阻尼弹簧，允许过冲后回弹。 */
    BURST,
    /** 打牌消耗（技能 / 能力 / 诅咒）：向胸口坍缩吸入。 */
    COLLAPSE,
    /** 打牌消耗（攻击）：加速俯冲砸向目标，命中时触发冲击环。 */
    STRIKE,
    /** 能量减少（非打牌）：收缩淡出并留下一点亮光。 */
    DESPAWN,
    /** 回合结束：极短外扩。 */
    TURN_END_OUT,
    /** 回合结束：向角色体内收拢并隐藏。 */
    TURN_END_IN
}
