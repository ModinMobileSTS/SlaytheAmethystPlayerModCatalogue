/**
 * 原版随机结果预测（含涅奥祝福撤回重选）的代码总览。
 *
 * <h2>这个 mod 做什么</h2>
 * 只对「玩家还能做选择」的随机结果做预测：涅奥祝福、事件选项、商店／奖励／Boss 三选一遗物、
 * 篝火动作、变牌结果。结果在触发那一刻本来就会摆到眼前、或玩家无法影响结果的（例如魔法书、
 * 工具箱、尼尔瑞的抄本、翘曲钳、黑星、诅咒钥匙、套娃），一律不做——那是观赏，不是决策。
 *
 * <h2>包内分层</h2>
 * <ul>
 *   <li><b>推算层</b>：{@code NeowPredictor}、{@code EventPreview}、{@code EventPreviewMore}、
 *       {@code RelicUpgradePreview}、{@code CampfirePreview}、{@code TransformPredictor}。
 *       只负责算出「会发生什么」，尽量不直接画。</li>
 *   <li><b>绘制层</b>：上面几个类里的 {@code draw*} 方法，以及 {@code PercentSlider}、{@code ConfigToggle}。
 *       卡面一律按 {@code Config.imageScale()} 缩放；放不下一行就折行，不为了塞进一行而整体缩小。</li>
 *   <li><b>挂钩层</b>：{@code randomforesight.patches} 里的 {@code @SpirePatch2} 类。每个类只做
 *       「判断时机 → 交给推算层／绘制层」，不写业务逻辑。</li>
 *   <li><b>基础设施</b>：{@code Config}（设置）、{@code Lang}（中英文案）、{@code PreviewCache}（按状态缓存）、
 *       {@code Rng}（随机数副本）、{@code Reflect}（读原版私有成员）、{@code Snapshot}／{@code RestorePoint}
 *       （撤回点与它的磁盘副本）。</li>
 * </ul>
 *
 * <h2>硬约定（改代码前请看）</h2>
 * <ol>
 *   <li><b>绝不消耗真随机数</b>：所有推算都用 {@code rng.copy()} 得到的副本，算完即弃。
 *       只在必须调用原版「会消耗随机数」的方法时才临时替换字段，并立刻还原。</li>
 *   <li><b>不产生副作用</b>：不调用会 {@code markCardAsSeen} 的原版取牌方法（会污染卡牌图鉴解锁），
 *       改为复刻它的取池逻辑；不改存档，撤回点只写本模组自己的 SpireConfig 文件。</li>
 *   <li><b>渲染钩子必须容错</b>：所有 {@code @SpirePostfixPatch} 的方法体都包在
 *       {@code try/catch (Throwable)} 里，预测失败最多是不显示，绝不能让游戏崩。</li>
 *   <li><b>结果要缓存</b>：绘制每帧都会跑，推算必须走 {@code PreviewCache}，键用「对象 + 状态串」，
 *       状态串包含相关随机数计数器、悬停项、手牌等会改变结果的东西。</li>
 *   <li><b>给真实详情，不给图标</b>：卡牌给卡面，遗物／药水给原版提示框（{@code TipHelper.queuePowerTips}）,
 *       并且同一条排队里先放详情、再放卡面。</li>
 * </ol>
 *
 * <h2>依赖的原版行为（换版本时优先复核这几条）</h2>
 * <ul>
 *   <li>{@code AbstractDungeon.render} 的顺序：房间画面 → {@code room.renderEventTexts}（对话框）
 *       → 非后置特效（涅奥对话气泡在这里）→ 覆盖层／界面 → 顶栏。所以事件预览要挂在它的最后，
 *       否则会被气泡和覆盖层压住；只有 {@code TipHelper.render} 还在更后面（提示框本就该在最上层）。</li>
 *   <li>{@code TipHelper.queuePowerTips} 每帧只接受一次排队，先排的那份显示；
 *       所以「遗物自己的提示 + 详情」要合并成一次排队，并且用 Prefix 抢在遗物默认提示之前。</li>
 *   <li>{@code AbstractCampfireOption.render} 之后还有别的按钮会重画同一块区域，
 *       篝火预测因此改挂 {@code CampfireUI.render} 的后缀。</li>
 *   <li>原版卡牌关键词提示画在牌左右两侧且最后绘制，{@code TipsLayoutPatch} 把提示框整体挤到预测卡下方，
 *       牌旁预览才不会被它盖住。</li>
 * </ul>
 *
 * <h2>关于包名与配置文件名</h2>
 * 包名 {@code randomforesight} 与模组 id {@code RandomForesight} 一致（英文名 Random Foresight）。
 * 两个 SpireConfig 文件也随之叫 {@code RandomForesight_config} 与 {@code RandomForesight_restore}；
 * 那是玩家设置与撤回点的存放位置，模组发布之后不要再改，否则所有人的设置会回到默认、撤回点失效。
 */
package randomforesight;
