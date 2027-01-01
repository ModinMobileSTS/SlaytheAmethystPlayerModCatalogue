# Slay the Amethyst Player Mod Catalogue

玩家分享的 AI 补丁模组目录，供 Slay the Amethyst 浏览、下载和分享适用的模组补丁。

<!-- MOD_LIST_START -->
## AnimeTheIronCladAndTheDefect

### 猎宝与三职业卡图共存

同时启用「战士哥,鸡煲,观者卡图娘化」与「二刺螈猎宝卡图」时，两者覆盖同一批卡图集页面\(cards/cards\.png\~cards5\.png 及 oldCards/ 旧版卡图页\)，后加载者整页生效，另一套角色的卡面会回退成原版。本补丁在卡图集加载后按区域合成两包同名页面：绿色\(猎宝\)区域取猎宝包，红/蓝/紫/无色等区域取主包，并用 glTexSubImage2D 直接覆盖原有图集纹理像素\(不新建、不销毁纹理\)，使两套娘化卡面同时生效且不额外占用纹理内存。加载时按 modid 精确匹配两个卡图包，找不到则按模组名/jar 文件名关键字回退匹配，便于在电脑版安装不同来源的同名卡图包时使用。

- **补丁版本**：`0.2.1`
- **作者**：lc2005
- **适用版本**：`1.0.0`
- **下载**：[下载](https://raw.githubusercontent.com/ModinMobileSTS/SlaytheAmethystPlayerModCatalogue/main/mods/AnimeTheIronCladAndTheDefect/%E7%8C%8E%E5%AE%9D%E4%B8%8E%E4%B8%89%E8%81%8C%E4%B8%9A%E5%8D%A1%E5%9B%BE%E5%85%B1%E5%AD%98-lc2005/amethyst.ai.patch.animetheironcladandthedefect.patch-1795895532982-bce4635a.jar)

---

## AnonIron

### 爱音双皮肤接入Feminization

将 AnonIron 的两套爱音皮肤（校服/私服）注册进 Feminization 的战士皮肤列表；atlas/json 改用 Feminization 自带的 ironclad\-2 骨架，避免其 Spine 3\.8 解析 AnonIron 的 4\.x 骨架时崩溃。仅在选中爱音皮肤时启用 AnonIron 的 spine 渲染并同步其皮肤索引，隐藏自带换装按钮，唐笑音效 6 秒去重且离开爱音/退回主菜单立即停止，恢复原版战士选人图标。

- **补丁版本**：`0.2.0`
- **作者**：awa
- **适用版本**：`0.0.1`
- **下载**：[下载](https://raw.githubusercontent.com/ModinMobileSTS/SlaytheAmethystPlayerModCatalogue/main/mods/AnonIron/%E7%88%B1%E9%9F%B3%E5%8F%8C%E7%9A%AE%E8%82%A4%E6%8E%A5%E5%85%A5Feminization-awa/amethyst.ai.patch.anoniron.patch-1796799571482-fde3be9e.jar)

---

## AnonMod

### AnonMod配置与刀痕特效闪退修复

修复两类闪退：\(1\) 小星星\(LittleStar\)卡牌的 CutEffect 刀痕特效着色器 cuts\.fs 里 \`u\_progress\[i\] &lt; 0\` 用 float 与 int 比较，安卓 GLES 编译器报 \`0:60: S0001: Cannot compare &\#x27;float&\#x27; with &\#x27;int&\#x27;\`，CutEffect\.render 随即抛 RuntimeException 导致 Game crashed；补丁用改成 \`&lt; 0\.0\` 的兼容版着色器替换该静态着色器，若设备仍不接受则跳过特效渲染并标记特效结束，只丢特效不闪退，并写入编译日志。\(2\) 保留原有 SpireConfig\.getInt/getFloat 空值与非法值回退，避免配置项缺失时 Integer\.parseInt\(null\) 抛 NumberFormatException。

- **补丁版本**：`1.1.0`
- **作者**：久帝的地狱单骑
- **适用版本**：`1.1.6`
- **下载**：[下载](https://raw.githubusercontent.com/ModinMobileSTS/SlaytheAmethystPlayerModCatalogue/main/mods/AnonMod/AnonMod%E9%85%8D%E7%BD%AE%E4%B8%8E%E5%88%80%E7%97%95%E7%89%B9%E6%95%88%E9%97%AA%E9%80%80%E4%BF%AE%E5%A4%8D-%E4%B9%85%E5%B8%9D%E7%9A%84%E5%9C%B0%E7%8B%B1%E5%8D%95%E9%AA%91/amethyst.ai.patch.anonmod.patch-1795661975612-bbbba4c1.jar)

---

## Azoth

### Azoth 圣物模组汉化

为 Azoth&\#x27;s Reliquariam 提供简体中文本地化，并按实际代码校正/补全遗物描述：新增 zhs 遗物、能力与关键词文本，在中文环境下覆盖模组自带英文文本；修正雪花球伤害倍率、赤牛\+与虚空核心的替换来源、挑战者手套精英房几率、钥匙串几率、黄金牙触发时机、商人单片眼镜奖励等描述，补全合成来源与关键数值；同时汉化遗物统计、模组徽章与设置面板标签、战斗台词中的硬编码英文。

- **补丁版本**：`0.2.0`
- **作者**：玄羽
- **适用版本**：`0.4.2`
- **下载**：[下载](https://raw.githubusercontent.com/ModinMobileSTS/SlaytheAmethystPlayerModCatalogue/main/mods/Azoth/Azoth%20%E5%9C%A3%E7%89%A9%E6%A8%A1%E7%BB%84%E6%B1%89%E5%8C%96-%E7%8E%84%E7%BE%BD/amethyst.ai.patch.azoth.patch-1798552955624-6b2bc13d.jar)

---

## BetterBash

### 痛击完美升级

母模组“更好的痛击”把痛击升级改成只降1费，丢掉了原版升级的伤害\+2与易伤\+1。本补丁在其基础上补回这两个原版升级效果，使升级后的痛击为1费、10伤害、3层易伤（未升级时保持原版2费、8伤害、2层易伤）。

- **补丁版本**：`1.0.0`
- **作者**：Ginga
- **适用版本**：`1.0.0`
- **下载**：[下载](https://raw.githubusercontent.com/ModinMobileSTS/SlaytheAmethystPlayerModCatalogue/main/mods/BetterBash/%E7%97%9B%E5%87%BB%E5%AE%8C%E7%BE%8E%E5%8D%87%E7%BA%A7-Ginga/amethyst.ai.patch.betterbash.patch-1795203094995-96a2c2da.jar)

---

## BlueLaboratory

### 蓝色实验室中文汉化

模组自带的中文文本从未被加载（receiveEditStrings 只读取 eng 文件），因此中文环境下药剂与能力都显示英文。本补丁在模组加载完英文文本后，于中文环境载入完整中文文本：55 种药剂与 17 种能力的名称与描述全部译为中文，并统一使用游戏官方术语（多层护甲、残影、印记、真言等），修正了原自带文本中残留的英文与错译。

- **补丁版本**：`0.2.0`
- **作者**：dhdkfkfkf
- **适用版本**：`1.0.45`
- **下载**：[下载](https://raw.githubusercontent.com/ModinMobileSTS/SlaytheAmethystPlayerModCatalogue/main/mods/BlueLaboratory/%E8%93%9D%E8%89%B2%E5%AE%9E%E9%AA%8C%E5%AE%A4%E4%B8%AD%E6%96%87%E6%B1%89%E5%8C%96-dhdkfkfkf/amethyst.ai.patch.bluelaboratory.patch-1794633145363-82cc36a4.jar)

---

## Bundle\_Of\_Peglin

### Bundle Of Peglin 中文本地化

为 Bundle Of Peglin 补齐并修正简体中文本地化：翻译未汉化的遗物/能力/设置文本，修正与当前英文版不符的遗物与关键词描述，并覆盖加载中文文本文件。

- **补丁版本**：`1.0.0`
- **作者**：csc001
- **适用版本**：`7.2.0`
- **下载**：[下载](https://raw.githubusercontent.com/ModinMobileSTS/SlaytheAmethystPlayerModCatalogue/main/mods/Bundle_Of_Peglin/Bundle%20Of%20Peglin%20%E4%B8%AD%E6%96%87%E6%9C%AC%E5%9C%B0%E5%8C%96-csc001/amethyst.ai.patch.bundle_of_peglin.patch-1797642584245-6b9824e5.jar)

---

## Bundle\_Of\_Terra

### Bundle Of Terra 中文本地化补全

补全并修正 Bundle Of Terra 的简体中文本地化：翻译遗物、药水、能力、事件、卡牌、充能球与怪物条目中残留的英文与过时描述，并为模组关键字补充中文名称与说明。

- **补丁版本**：`1.0.0`
- **作者**：csc001
- **适用版本**：`5.3.5`
- **下载**：[下载](https://raw.githubusercontent.com/ModinMobileSTS/SlaytheAmethystPlayerModCatalogue/main/mods/Bundle_Of_Terra/Bundle%20Of%20Terra%20%E4%B8%AD%E6%96%87%E6%9C%AC%E5%9C%B0%E5%8C%96%E8%A1%A5%E5%85%A8-csc001/amethyst.ai.patch.bundle_of_terra.patch-1797643919276-2d390baf.jar)

---

## CommunicationMod

### Apotheosis 本地AI进程内运行修复

修复 Apotheosis 0\.6\.2 搜索版父模组本地 AI 无法启动的问题：其通过 app\_process 启动的 AI worker 子进程刚加载 libcrypto\_python\.so 就被系统以退出码 137 杀掉，导致搜索始终未初始化。补丁把 communicationmod\.LocalAI 的工作线程改为在游戏 JVM 进程内直接加载内置 Python 运行时（与子进程同一入口 LocalAI\.load），失败时自动回退到原来的 worker 子进程；首次启动时输出运行时路径、库文件大小与内存诊断日志。已在沙盒中验证 Agent 成功连接并输出胜率/出牌建议。

- **补丁版本**：`0.1.0`
- **作者**：古绫地恋
- **适用版本**：`1.2.1`
- **下载**：[下载](https://raw.githubusercontent.com/ModinMobileSTS/SlaytheAmethystPlayerModCatalogue/main/mods/CommunicationMod/Apotheosis%20%E6%9C%AC%E5%9C%B0AI%E8%BF%9B%E7%A8%8B%E5%86%85%E8%BF%90%E8%A1%8C%E4%BF%AE%E5%A4%8D-%E5%8F%A4%E7%BB%AB%E5%9C%B0%E6%81%8B/amethyst.ai.patch.communicationmod.patch-1797935980877-c671f723.jar)

---

## DNKmod

### DNKmod 汉化与金币倍率

保留 DNKmod 界面汉化（配置面板开关标签、模组徽章悬停简介、随从名称与技能提示），并在 DNKmod 配置面板新增“金币倍率”滑块（1\~100 倍，默认 1 倍，数值保存在本补丁独立配置文件中）。倍率作用于战斗（普通/精英/Boss，以及战斗事件）掉落的金币奖励，奖励卡片显示的数字与实际获得的金币一致。

- **补丁版本**：`1.1.0`
- **作者**：枫陵
- **适用版本**：`2.3.0`
- **下载**：[下载](https://raw.githubusercontent.com/ModinMobileSTS/SlaytheAmethystPlayerModCatalogue/main/mods/DNKmod/DNKmod%20%E6%B1%89%E5%8C%96%E4%B8%8E%E9%87%91%E5%B8%81%E5%80%8D%E7%8E%87-%E6%9E%AB%E9%99%B5/amethyst.ai.patch.dnkmod.patch-1793374002735-342aafcd.jar)

---

## EnchantMod

### 火堆附魔刷新闪退修复

修复营火附魔在刷新货架后再点附魔时闪退（AbstractDungeon\.update 遍历效果列表时抛 ConcurrentModificationException）：把 CampfireEnchantEffect 的结算逻辑（扣金币触发遗物钩子、附加附魔触发卡牌修改器钩子、开关选牌与营火界面）从效果列表遍历中移到遍历结束后统一执行；营火「附魔」按钮改为通过 effectsQueue 入队效果，不再直接写 effectList。

- **补丁版本**：`0.1.1`
- **作者**：Yemingxi
- **适用版本**：`2.1`
- **下载**：[下载](https://raw.githubusercontent.com/ModinMobileSTS/SlaytheAmethystPlayerModCatalogue/main/mods/EnchantMod/%E7%81%AB%E5%A0%86%E9%99%84%E9%AD%94%E5%88%B7%E6%96%B0%E9%97%AA%E9%80%80%E4%BF%AE%E5%A4%8D-Yemingxi/amethyst.ai.patch.enchantmod.patch-1796189903487-118b2a6c.jar)

---

## EvolutionMod

### The Evolution 简中本地化

为父模组 The Evolution 提供简体中文本地化（跟随游戏语言，仅简/繁体中文时生效）：翻译卡牌、遗物、能力、药水、基因（充能球）、角色文本与全部模组关键字，并处理模组硬编码英文（基因与卡牌悬浮提示、选牌网格提示、模组信息面板、角色心脏/吸血鬼事件文本）。本次润色：统一“进化者/适应/熔岩人基因”等术语与措辞，调整卡牌与能力描述语序使其更通顺，修正关键字与标点之间的分隔以保证高亮与提示正常，并补充不带模组前缀的中文关键字（形态、适应）注册。

- **补丁版本**：`1.1.0`
- **作者**：玄羽
- **适用版本**：`1.3.3`
- **下载**：[下载](https://raw.githubusercontent.com/ModinMobileSTS/SlaytheAmethystPlayerModCatalogue/main/mods/EvolutionMod/The%20Evolution%20%E7%AE%80%E4%B8%AD%E6%9C%AC%E5%9C%B0%E5%8C%96-%E7%8E%84%E7%BE%BD/amethyst.ai.patch.evolutionmod.patch-1798130192590-113b14b3.jar)

---

## FlamingIronclad

### FlamingIronclad 简体中文翻译

为 FlamingIronclad 补充简体中文文本（卡牌、能力、遗物、药水、事件、角色、UI 与关键词），游戏语言为简体中文时自动生效；补齐原本没有任何文本的卡牌 RefractoryArmor（名称“耐火装甲”）；并修复能力“炼狱”在中文下抽到“灼伤”时不触发获得力量的问题。

- **补丁版本**：`1.1.1`
- **作者**：Amarynth
- **适用版本**：`0.0.0`
- **下载**：[下载](https://raw.githubusercontent.com/ModinMobileSTS/SlaytheAmethystPlayerModCatalogue/main/mods/FlamingIronclad/FlamingIronclad%20%E7%AE%80%E4%BD%93%E4%B8%AD%E6%96%87%E7%BF%BB%E8%AF%91-Amarynth/amethyst.ai.patch.flamingironclad.patch-1795699966838-a36d04e5.jar)

---

## FrierenMod

### 芙莉莲特殊BGM闪退修复

修复 FrierenMod 特殊 BGM 导致的闪退：放弃本局/死亡结算时 FrierenMod 会请求自定义音乐键 Frieren\_DeathStinger，原版 TempMusic 兜底成无扩展名的 audio/music/Frieren\_DeathStinger 并抛出 Unknown file extension for music。补丁为 TempMusic\.getSong 增加前置处理，把 Frieren 开头的自定义键指向 Mod 内的 mp3；并在 MainMusic\.newMusic 对无扩展名或不可用的音乐路径补全扩展名或替换为原版合法 ogg，使坏音乐路径不再造成崩溃。

- **补丁版本**：`1.0.0`
- **作者**：dhdkfkfkf
- **适用版本**：`2.3.1`
- **下载**：[下载](https://raw.githubusercontent.com/ModinMobileSTS/SlaytheAmethystPlayerModCatalogue/main/mods/FrierenMod/%E8%8A%99%E8%8E%89%E8%8E%B2%E7%89%B9%E6%AE%8ABGM%E9%97%AA%E9%80%80%E4%BF%AE%E5%A4%8D-dhdkfkfkf/amethyst.ai.patch.frierenmod.patch-1794513610169-f6f84220.jar)

---

## Gensokyo

### 东方Project联机兼容修复

修复 Gensokyo 与 Together in Spire 联机时的兼容性问题：对怪物/玩家遍历、随机目标与渲染的 Gensokyo 钩子安全降级；为符卡站位、爪牙死亡及格挡遍历钩子增加联机空值保护；并按游戏实际屏幕缩放比例修正联机同步重建怪物的坐标，避免非 16:9 或移动端缩放下战斗怪物整体错位。单人模式行为不变。

- **补丁版本**：`0.3.0`
- **作者**：T3Getty
- **适用版本**：`4.0.0`
- **下载**：[下载](https://raw.githubusercontent.com/ModinMobileSTS/SlaytheAmethystPlayerModCatalogue/main/mods/Gensokyo/%E4%B8%9C%E6%96%B9Project%E8%81%94%E6%9C%BA%E5%85%BC%E5%AE%B9%E4%BF%AE%E5%A4%8D-T3Getty/amethyst.ai.patch.gensokyo.patch-1795412480614-c9c1d62c.jar)

---

## Goldenglow

### 浮标与卡牌数值调整

浮标与卡牌调整：浮标充能球被动（伤害/格挡）3、激发6；锁定攻击升级版改为1层跟踪锁定并给予2个浮标；心电感应费用1、伤害15→5（升级后8）；浮标回收费用2→1（升级后0）；信标的愤怒重做为费用2（升级后1）：激发所有浮标，然后用浮标填满玩家的空充能球栏位，并同步改写卡面说明（中/英/韩）。

- **补丁版本**：`1.3.0`
- **作者**：暴龙
- **适用版本**：`1.1.1`
- **下载**：[下载](https://raw.githubusercontent.com/ModinMobileSTS/SlaytheAmethystPlayerModCatalogue/main/mods/Goldenglow/%E6%B5%AE%E6%A0%87%E4%B8%8E%E5%8D%A1%E7%89%8C%E6%95%B0%E5%80%BC%E8%B0%83%E6%95%B4-%E6%9A%B4%E9%BE%99/amethyst.ai.patch.goldenglow.patch-1795056314634-683fc973.jar)

---

## Hallownest

### Hallownest守望者骑士复活修复

修复二章精英「守望者骑士」增员复活卡死。原实现 FakeDead 后把 nextMove 设为 4，要等 RollMoveAction→getMove 按 lastMove\(4\) 历史选到复活招式、再由 createIntent\(\) 刷新 nextMove 才能复活；这条链一旦没接上，骑士就停在 nextMove=4 的空过分支，以半死状态（999血、血条隐藏、不可选中）一直待机，而房间 cannotLose 只在 Revive\(\) 把 Revive\_COUNTER 减到 0 时才清除，战斗于是无法结算。1\.1\.0 改为：takeTurn\(\) 前缀在半死时直接把 nextMove 设为 3 走原版复活分支（不再依赖招式与意图）；getMove\(\) 前缀在半死时直接选复活招式并立即 createIntent\(\)，非半死时清掉招式历史里遗留的 4 以免重复复活；每帧看门狗：半死后整整一个玩家回合仍是 halfDead（说明它没轮到出手）就反射调用 Revive\(\) 强制复活；以及 cannotLose 兜底：场上已无存活或半死待复活的骑士时清掉 cannotLose。附带把骑士状态变化写入工作区 watcherknight\-diag\.log 便于复查。

- **补丁版本**：`1.1.0`
- **作者**：lution
- **适用版本**：`1.0.2`
- **下载**：[下载](https://raw.githubusercontent.com/ModinMobileSTS/SlaytheAmethystPlayerModCatalogue/main/mods/Hallownest/Hallownest%E5%AE%88%E6%9C%9B%E8%80%85%E9%AA%91%E5%A3%AB%E5%A4%8D%E6%B4%BB%E4%BF%AE%E5%A4%8D-lution/amethyst.ai.patch.hallownest.patch-1798553607346-3a0d6918.jar)

### Hallownest敌人数值平衡

逐个核对Hallownest三个章节约80个敌人的数值，按原版同章同类型敌人的水平削弱明显过强者。第一层格挡与护甲：躯壳守卫格挡5→3；躯壳战士格挡6→3、防御8→5、蓄力甲板护甲3→2；苔藓爬虫隐藏格挡5→3、甲刺2→1；巴德尔甲壳4→3与格挡4/3→3/2；乌玛甲板护甲3→1与后退格挡7→4；苔藓冲锋者开局格挡14→8与金属化4→2。第一层荆棘：啪嗒虫与爬虫开局的1层荆棘（高进阶2层）移除，原版第一层没有荆棘敌人。另加一层格挡兜底，Hallownest普通敌人在第一层单次获得的格挡不超过8点（作用在GainBlockAction上，显示与结算一致）。第一层其他：愚人吞食者、欧玛（自爆22→18）、不稳定苔藓（自爆12→9）、阿斯匹德之母（约65→58）生命与伤害下调，复仇苍蝇咬击12→9，精英苔藓骑士（叶形态格挡35→20、回血减半、连击14→12），Boss大黄蜂242→约210、辐光600→约510。第二层：错误（生命\-15%、撞击10→8）、螳螂幼体（生命\-15%）、暴食躯壳（开局力量4→2）、螳螂战士（上挑16→14、战舞\+4→\+3）、蘑菇先生（生命\-10%、回血6→4）、吸虫（自爆11→8）、诺斯克（第二形态140→120、践踏2x12→2x10）、精英灵魂战士（疾退格挡24→18）。第三层：黏滑躯壳（200\~225→130\~146、死亡爆炸30→18）、凶暴躯壳（175\~185→126\~133、死亡爆炸30→18）、精英蜂巢骑士、精英收藏家、精英潜行信徒、蜂巢士兵、大跳虫、Boss空洞骑士；灰王子佐特召唤物跳跃/飞翼佐特灵生命下调、爆裂佐特灵爆炸30→16。另有按章节的生命与单段伤害兜底（一层普通65/精英115/Boss250，二层125/180/380，三层190/290/500；单段上限20/30/45）。

- **补丁版本**：`1.6.0`
- **作者**：lution
- **适用版本**：`1.0.2`
- **下载**：[下载](https://raw.githubusercontent.com/ModinMobileSTS/SlaytheAmethystPlayerModCatalogue/main/mods/Hallownest/Hallownest%E6%95%8C%E4%BA%BA%E6%95%B0%E5%80%BC%E5%B9%B3%E8%A1%A1-lution/amethyst.ai.patch.hallownest.patch-1796623954858-01d6a2d2.jar)

---

## HextechRelics

### PowerShield空指针崩溃修复

修复 HextechRelics 遗物 PowerShield 在房间重启后 currRoom 为空时报空指针、把异常抛到渲染线程导致游戏直接退出的问题：为 PowerShield\.update 加空值守卫（房间状态不完整时跳过该方法）；并让 AbstractDungeon\.getCurrRoom 在 currMapNode 为空时返回 null 而不是抛异常，使其它遗物/模组的判空写法能生效。

- **补丁版本**：`0.1.0`
- **作者**：Yemingxi
- **适用版本**：`0.0.1`
- **下载**：[下载](https://raw.githubusercontent.com/ModinMobileSTS/SlaytheAmethystPlayerModCatalogue/main/mods/HextechRelics/PowerShield%E7%A9%BA%E6%8C%87%E9%92%88%E5%B4%A9%E6%BA%83%E4%BF%AE%E5%A4%8D-Yemingxi/amethyst.ai.patch.hextechrelics.patch-1796186583902-0690a47d.jar)

---

## HighlightPath2\.0

### HighlightPath 触屏标记按钮

为 HighlightPath 2\.0 适配触屏操作：在地图界面新增圆形标记按钮，默认位于图例面板左侧、与图例图标列（精英/休息/商人等）垂直居中对齐。点按按钮进入/退出标记模式（中心白点表示已开启），标记模式下点击节点切换路径高亮标记（替代原版鼠标右键），并阻止误触进入节点。支持长按按钮拖动换位置，位置按屏幕比例自动保存。

- **补丁版本**：`0.2.0`
- **作者**：无聊人
- **适用版本**：`0.0.6`
- **下载**：[下载](https://raw.githubusercontent.com/ModinMobileSTS/SlaytheAmethystPlayerModCatalogue/main/mods/HighlightPath2.0/HighlightPath%20%E8%A7%A6%E5%B1%8F%E6%A0%87%E8%AE%B0%E6%8C%89%E9%92%AE-%E6%97%A0%E8%81%8A%E4%BA%BA/amethyst.ai.patch.highlightpath2.0.patch-1798108633665-0c62a630.jar)

---

## HighwaymanMod

### Highwayman 简体中文汉化

修正 Highwayman Mod 汉化的显示问题：角色名改为「强盗」；「弹药、开火、流血、闪避、反击、推进、撤退、装填」等专属词条改为中文本名注册并独立成词，不再出现 thehighwayman: 前缀，且可正常高亮与显示效果提示；通用词条（格挡、易伤、虚弱、力量、消耗、固有等）紧贴上下文，避免词条两侧出现多余空格；\[E\] 独立成词，正常显示强盗的能量图标。可算搞好了，ds贵是贵了点，但用着也烧心❤️

- **补丁版本**：`1.1.0`
- **作者**：水母2号
- **适用版本**：`0.0.1`
- **下载**：[下载](https://raw.githubusercontent.com/ModinMobileSTS/SlaytheAmethystPlayerModCatalogue/main/mods/HighwaymanMod/Highwayman%20%E7%AE%80%E4%BD%93%E4%B8%AD%E6%96%87%E6%B1%89%E5%8C%96-%E6%B0%B4%E6%AF%8D2%E5%8F%B7/amethyst.ai.patch.highwaymanmod.patch-1790456913035-76203d82.jar)

---

## HugYouRelics

### HugYouRelics 简中本地化

为 HugYouRelics 2\.0 添加简体中文（zhs）本地化资源：遗物、卡牌、事件、能力、药水、充能球、UI 与关键词文本，覆盖全部 189 个遗物条目及卡牌/事件/能力/药水/UI 字符串，保持原文本分段与占位符结构。

- **补丁版本**：`1.0.0`
- **作者**：玄羽
- **适用版本**：`2.0.6.2`
- **下载**：[下载](https://raw.githubusercontent.com/ModinMobileSTS/SlaytheAmethystPlayerModCatalogue/main/mods/HugYouRelics/HugYouRelics%20%E7%AE%80%E4%B8%AD%E6%9C%AC%E5%9C%B0%E5%8C%96-%E7%8E%84%E7%BE%BD/amethyst.ai.patch.hugyourelics.patch-1798044546373-1728c988.jar)

---

## IroncladBoosterPackMod

### 铁甲战士扩展包 简体中文本地化

为 The Ironclad Booster Pack 补充简体中文（zhs）本地化资源：在 ironcladboosterpackmod/localization/zhs/ 下提供 8 个字符串 JSON（卡牌、能力、遗物、事件、角色、充能球、药水、UI）与关键词 JSON，覆盖 10 张卡牌与 6 个能力的名称与描述。术语对照游戏内置简中词典（格挡/易伤/消耗/力量/敏捷/晕眩/不能被打出）。父模组会按当前游戏语言自动加载该目录，无需字节码补丁。

- **补丁版本**：`0.1.1`
- **作者**：玄羽
- **适用版本**：`1.0.0`
- **下载**：[下载](https://raw.githubusercontent.com/ModinMobileSTS/SlaytheAmethystPlayerModCatalogue/main/mods/IroncladBoosterPackMod/%E9%93%81%E7%94%B2%E6%88%98%E5%A3%AB%E6%89%A9%E5%B1%95%E5%8C%85%20%E7%AE%80%E4%BD%93%E4%B8%AD%E6%96%87%E6%9C%AC%E5%9C%B0%E5%8C%96-%E7%8E%84%E7%BE%BD/amethyst.ai.patch.ironcladboosterpackmod.patch-1798644289098-be7c39c6.jar)

---

## KimMoca

### 金莫卡汉化

简体中文汉化 Slay the KimMoca：覆盖卡牌、遗物、能力、事件、角色、球体、药水和关键词文本，并修正运行时硬编码韩文片段、徽章提示、设置开关与选牌提示

- **补丁版本**：`0.1.6`
- **作者**：ice
- **适用版本**：`v1.0.2`
- **下载**：[下载](https://raw.githubusercontent.com/ModinMobileSTS/SlaytheAmethystPlayerModCatalogue/main/mods/KimMoca/%E9%87%91%E8%8E%AB%E5%8D%A1%E6%B1%89%E5%8C%96-ice/amethyst.ai.patch.kimmoca.patch-1795158093334-aeb54ef9.jar)

---

## Mittens

### Mittens关键词悬浮提示

修复 Mittens Mod 中“激光笔、挤奶、黑猫、牛奶、毛线球”五个术语未在卡牌说明框显示悬浮说明的问题：注册中文关键词（原模组只注册了英文关键词），并在非中文语言下把英文卡牌描述中的多词关键词改为不换行空格，使其能像原版防御一样高亮并显示悬浮说明。

- **补丁版本**：`0.1.0`
- **作者**：啊啊啊
- **适用版本**：`0.1`
- **下载**：[下载](https://raw.githubusercontent.com/ModinMobileSTS/SlaytheAmethystPlayerModCatalogue/main/mods/Mittens/Mittens%E5%85%B3%E9%94%AE%E8%AF%8D%E6%82%AC%E6%B5%AE%E6%8F%90%E7%A4%BA-%E5%95%8A%E5%95%8A%E5%95%8A/amethyst.ai.patch.mittens.patch-1798807378019-7437fb80.jar)

---

## MonsterToElite

### 精英带火化

配合 MonsterToElite（把小怪房全部变成精英房），把所有精英房标记为原版“带火精英”：地图节点显示火焰，进战时获得带火精英的随机强化，并保留翡翠钥匙奖励逻辑。修补了原版对“心脏解锁”开关的限制，未解锁心脏的存档同样能正常带火。

- **补丁版本**：`1.0.1`
- **作者**：Gingai
- **适用版本**：`1.0.0`
- **下载**：[下载](https://raw.githubusercontent.com/ModinMobileSTS/SlaytheAmethystPlayerModCatalogue/main/mods/MonsterToElite/%E7%B2%BE%E8%8B%B1%E5%B8%A6%E7%81%AB%E5%8C%96-Gingai/amethyst.ai.patch.monstertoelite.patch-1795936251753-b9e6ac0b.jar)

---

## MoreClassRelics

### More Class Relics 中文本地化

为 More Class Relics 补充简体中文本地化：16 件遗物的名称/描述/风味文本、2 个能力（专注流失、复仇）文本与「复仇」关键词说明；简中环境下还汉化模组配置菜单的 5 个开关/提示标签、模组徽章简介，以及 BaseMod「这是什么模组」在遗物/能力提示顶部显示的模组名（显示为「更多职业遗物」，仅对 MoreClassRelics 包下的类生效）。实现方式为在 receiveEditStrings / receiveEditKeywords 后追加加载汉化 JSON（含异常保护）、注册不带前缀的「复仇」关键词，并翻译 ModLabel、registerModBadge 与 WhatMod\.findModName 中的英文文本。

- **补丁版本**：`1.1.1`
- **作者**：玄羽
- **适用版本**：`0.1.2`
- **下载**：[下载](https://raw.githubusercontent.com/ModinMobileSTS/SlaytheAmethystPlayerModCatalogue/main/mods/MoreClassRelics/More%20Class%20Relics%20%E4%B8%AD%E6%96%87%E6%9C%AC%E5%9C%B0%E5%8C%96-%E7%8E%84%E7%BE%BD/amethyst.ai.patch.moreclassrelics.patch-1798556716737-0b0aad11.jar)

---

## Muelsyse\_FimmlpS

### 溯源钥匙开局自动获取

在缪尔赛思本体「模组设置」面板末尾新增开关「开局自动获得溯源钥匙」（默认关闭）。开启后，新开局或读档时若持有生命吊坠/自然之息，直接把溯源钥匙置为已获得（遗物 sourceKey=true、getSourceKey=false，顶栏显示白色钥匙）；关闭时按遗物真实状态同步钥匙标志，不会残留上一局的钥匙贴图，原有获取方式（生命吊坠计数达到20后在战斗奖励中出现钥匙）完全不变。

- **补丁版本**：`0.1.1`
- **作者**：暴龙
- **适用版本**：`1.0.0`
- **下载**：[下载](https://raw.githubusercontent.com/ModinMobileSTS/SlaytheAmethystPlayerModCatalogue/main/mods/Muelsyse_FimmlpS/%E6%BA%AF%E6%BA%90%E9%92%A5%E5%8C%99%E5%BC%80%E5%B1%80%E8%87%AA%E5%8A%A8%E8%8E%B7%E5%8F%96-%E6%9A%B4%E9%BE%99/amethyst.ai.patch.muelsyse_fimmlps.patch-1797476787460-092b2389.jar)

---

## OneHundredRelics

### One Hundred Relics 中文本地化

为 One Hundred Relics 补充简体中文本地化：新增 localization/zhs 下的遗物、卡牌、能力、事件、关键词等全部字符串文件（含 104 个遗物名称/描述/风味文本与 Charge 关键词），并修正两处硬编码的奖励标题文本。

- **补丁版本**：`1.0.0`
- **作者**：玄羽
- **适用版本**：`1.0.0`
- **下载**：[下载](https://raw.githubusercontent.com/ModinMobileSTS/SlaytheAmethystPlayerModCatalogue/main/mods/OneHundredRelics/One%20Hundred%20Relics%20%E4%B8%AD%E6%96%87%E6%9C%AC%E5%9C%B0%E5%8C%96-%E7%8E%84%E7%BE%BD/amethyst.ai.patch.onehundredrelics.patch-1798022244717-95aa5769.jar)

---

## OneshotMod

### 方块化卡牌闪退修复

修复使用方块化相关卡牌时偶发的闪退：1\) MelancholyAction 在敌人没有方块化（如被人工制品格挡）时 getPower 返回 null 导致空指针崩溃；2\) Squares 力量的 update/atStartOfTurn 直接操作 AbstractDungeon\.player\.powers 列表，回合开始时在迭代中移除元素引发 ConcurrentModificationException，改为通过 RemoveSpecificPowerAction 延迟安全移除。

- **补丁版本**：`0.1.0`
- **作者**：oneshot的niko本人
- **适用版本**：`1.0`
- **下载**：[下载](https://raw.githubusercontent.com/ModinMobileSTS/SlaytheAmethystPlayerModCatalogue/main/mods/OneshotMod/%E6%96%B9%E5%9D%97%E5%8C%96%E5%8D%A1%E7%89%8C%E9%97%AA%E9%80%80%E4%BF%AE%E5%A4%8D-oneshot%E7%9A%84niko%E6%9C%AC%E4%BA%BA/amethyst.ai.patch.oneshotmod.patch-1797086437845-c1b62855.jar)

### 自定义事件文本仅对Niko生效

修复启用「自定义事件文本」后，其他角色的事件文本也被替换为 OneShot/霓光风格的问题。通过补丁 LocalizedStrings\.getEventString，在非 Niko 角色时返回游戏原版事件文本，使自定义事件文本仅对模组角色 Niko 生效。

- **补丁版本**：`0.1.0`
- **作者**：oneshot的niko本人
- **适用版本**：`1.0`
- **下载**：[下载](https://raw.githubusercontent.com/ModinMobileSTS/SlaytheAmethystPlayerModCatalogue/main/mods/OneshotMod/%E8%87%AA%E5%AE%9A%E4%B9%89%E4%BA%8B%E4%BB%B6%E6%96%87%E6%9C%AC%E4%BB%85%E5%AF%B9Niko%E7%94%9F%E6%95%88-oneshot%E7%9A%84niko%E6%9C%AC%E4%BA%BA/amethyst.ai.patch.oneshotmod.patch-1797060463769-db783c93.jar)

### 蓝荧光体多层护甲修复

修复卡牌「蓝荧光体」在抽牌堆为空时不提供多层护甲的 bug：将获得多层护甲的效果从「抽牌堆非空」的判断中移出，使抽牌堆为空时仍能获得多层护甲。

- **补丁版本**：`0.1.0`
- **作者**：oneshot的niko本人
- **适用版本**：`1.0`
- **下载**：[下载](https://raw.githubusercontent.com/ModinMobileSTS/SlaytheAmethystPlayerModCatalogue/main/mods/OneshotMod/%E8%93%9D%E8%8D%A7%E5%85%89%E4%BD%93%E5%A4%9A%E5%B1%82%E6%8A%A4%E7%94%B2%E4%BF%AE%E5%A4%8D-oneshot%E7%9A%84niko%E6%9C%AC%E4%BA%BA/amethyst.ai.patch.oneshotmod.patch-1797059755141-b6c4f016.jar)

---

## OuterWildsMod

### 时间流逝加倍

让挪麦雕像的「时间」流逝速度加倍：进入房间、战斗胜利、获得卡牌的计时增量翻倍（日志由 \+3 变为 \+6），火堆冥想的计时增量由 11 翻倍为 22。

- **补丁版本**：`1.0.0`
- **作者**：lution
- **适用版本**：`1.0.0`
- **下载**：[下载](https://raw.githubusercontent.com/ModinMobileSTS/SlaytheAmethystPlayerModCatalogue/main/mods/OuterWildsMod/%E6%97%B6%E9%97%B4%E6%B5%81%E9%80%9D%E5%8A%A0%E5%80%8D-lution/amethyst.ai.patch.outerwildsmod.patch-1797919938477-6b96bb4b.jar)

---

## PickAllBossRelics

### Pick All Boss Relics 修复

修复 Pick All Boss Relics 在 Boss 选遗物界面（Boss宝箱）的问题：1\) 触摸模式下点确认只关闭界面、不给予遗物；2\) 拿完遗物后列表变短，机器手柄左右/上下键触发数组越界崩溃；3\) Black Blood / Ring of the Serpent / Frozen Core / Holy Water 被吞掉、拿不到；4\) Empty Cage / Astrolabe / Pandora&\#x27;s Box / Tiny House / Orrery 等会打开子界面的遗物与 Boss 选遗物界面互相抢屏幕（该类遗物会让本次多选正常结束，避免嵌套界面错乱）；5\) 点“跳过/取消”会把已经获得的遗物收回；6\) 离开 Boss 宝箱房后旧的选遗物界面被复活。

- **补丁版本**：`1.0.0`
- **作者**：lution
- **适用版本**：`1.1.3`
- **下载**：[下载](https://raw.githubusercontent.com/ModinMobileSTS/SlaytheAmethystPlayerModCatalogue/main/mods/PickAllBossRelics/Pick%20All%20Boss%20Relics%20%E4%BF%AE%E5%A4%8D-lution/amethyst.ai.patch.pickallbossrelics.patch-1793968537129-ed7cef8e.jar)

---

## PotionMod

### 药水扩展修复

修复幽灵药水缺少第 3 条 DESCRIPTIONS 导致构造函数越界、药剂图鉴与随机药水空指针；修复三个无效效果：转化药水会清空全部能量且只塞无色牌（改为随机转化手牌 2 张牌、不再扣能量）、混乱药水无实际作用（喝下时与每回合结束让敌人重新决策意图）、打折能力只闪不降费（回合开始手牌费用 \-1，最低 0）；并按实际强度改写描述：折扣药水改为“下回合抽 3 张”、偷窃药水与偷窃能力说明整场战斗按伤害 7 倍获得金币、虚化药水说明授予腐化。

- **补丁版本**：`1.2.0`
- **作者**：yanx
- **适用版本**：`3.0.1`
- **下载**：[下载](https://raw.githubusercontent.com/ModinMobileSTS/SlaytheAmethystPlayerModCatalogue/main/mods/PotionMod/%E8%8D%AF%E6%B0%B4%E6%89%A9%E5%B1%95%E4%BF%AE%E5%A4%8D-yanx/amethyst.ai.patch.potionmod.patch-1794584157184-8b6d64c0.jar)

---

## PvPInTheSpire

### PvP对局屏蔽Act Like It选幕事件

可选补丁（依赖 Act Like It，未安装时无法加载）：PvP 对局内屏蔽 Act Like It 的「岔路」选幕事件（Get Forked）。把 actlikeit\.dungeons\.CustomDungeon\#isForkNecessary\(\) 在 PvP 对局内强制为 false，一处判定同时覆盖 ProceedButton 换幕、心脏房、门后解锁三个入口；PvP 幕固定为同一个 FakeEnding，选幕没有意义，而事件房会顶掉当前房间、隐藏继续按钮并要求选择，联机中只有一侧看得到，容易一边卡事件房一边已进入下一幕。非 PvP 时完全放行，不影响单人 Act Like It 选幕。PvP 状态由 CardCrawlGame\.dungeon instanceof FakeEnding \+ 10 秒短时记忆判定（AbstractDungeon\.update 每帧刷新，兜住换幕瞬间 dungeon 置空的窗口），自带判定、不依赖主补丁。

- **补丁版本**：`0.1.0`
- **作者**：空格屑
- **适用版本**：`0.6.3`
- **下载**：[下载](https://raw.githubusercontent.com/ModinMobileSTS/SlaytheAmethystPlayerModCatalogue/main/mods/PvPInTheSpire/PvP%E5%AF%B9%E5%B1%80%E5%B1%8F%E8%94%BDAct%20Like%20It%E9%80%89%E5%B9%95%E4%BA%8B%E4%BB%B6-%E7%A9%BA%E6%A0%BC%E5%B1%91/amethyst.ai.patch.pvpinthespire.patch-1796651710222-0aa58f29.jar)

### PvP尖塔联机与非PVP战斗跳过

修复 PvP 联机兼容、战斗同步与相关崩溃（仅对 Amethyst/安卓\+直连环境生效，真 Steam 桌面端保持原行为）：1\) 联机入口改为「远程联机」IP 直连、连接超时延长、开房地址横幅、返回键退出与端口释放；2\) 修复开局崩溃、玩家标识稳定化、assignTeam 空指针兜底；3\) 非 PVP 战斗不再生成原版遭遇，房间直接判定胜利并发放奖励；4\) 同步层丢弃无法用玩家标签表达的生物，避免强转崩溃；5\) 三层后不再被别的 mod 送去原版第四幕（心脏房）；6\) 修复 PVP 血量/格挡不同步；7\) 恢复模组原生随机地图布局；8\) 修复清除负面 buff 卡崩溃；9\) 修复「跳过敌方回合」卡死锁；10\) 修复延迟叠加；11\) 遗物伤害钩子保护；12\) 断线后的发包风暴处理；13\) 离开 PvP 战斗时重置血量快照基线；14\) 减伤/免伤 buff 补算；15\) 修复「靴子」遗物 hack 顺带关掉「无实体」免伤；16\) 镜像带命名空间的自定义 buff 并在替身伤害钩子里补跑真身逻辑；17\) 根治 ApplyPowerAction 构造函数里 AbstractDungeon\.getMonsters\(\) 的空指针；18\) pvp\-diag\.log 精简诊断文件；19\) 修复模组复活道具导致对方结束 PvP、自己卡住；20\) 修复胜利后房主卡在结束页：父模组每帧调用 PVPVictory\.enterVictory\(\) 会不断重置 nextRoom 与当前界面，现在每场只真正启动一次（nextRoom 就位或已进入胜利过场后跳过，prepareWin 复位时自动重置）；若房间仍停在战斗阶段且怪物已全灭，则把房间收尾并清掉父模组等待对方回包的翻页动作；21\) 新增结束流程诊断（getDungeon 幕 key、enterVictory 时机、胜利过场 isDone/switchTimer、每秒胜利状态快照）。说明：Act Like It 选幕屏蔽已拆成独立可选补丁。

- **补丁版本**：`0.21.5`
- **作者**：空格屑
- **适用版本**：`0.6.3`
- **下载**：[下载](https://raw.githubusercontent.com/ModinMobileSTS/SlaytheAmethystPlayerModCatalogue/main/mods/PvPInTheSpire/PvP%E5%B0%96%E5%A1%94%E8%81%94%E6%9C%BA%E4%B8%8E%E9%9D%9EPVP%E6%88%98%E6%96%97%E8%B7%B3%E8%BF%87-%E7%A9%BA%E6%A0%BC%E5%B1%91/amethyst.ai.patch.pvpinthespire.patch-1796483997790-8aff3624.jar)

---

## RachelDefectSkin

### 雷其儿皮肤崩溃修复

修复安装 RamSaver 时雷其儿皮肤启动崩溃

- **补丁版本**：`0.3.0`
- **作者**：ice
- **适用版本**：`0.1.14`
- **下载**：[下载](https://raw.githubusercontent.com/ModinMobileSTS/SlaytheAmethystPlayerModCatalogue/main/mods/RachelDefectSkin/%E9%9B%B7%E5%85%B6%E5%84%BF%E7%9A%AE%E8%82%A4%E5%B4%A9%E6%BA%83%E4%BF%AE%E5%A4%8D-ice/amethyst.ai.patch.racheldefectskin.patch-1797214307006-b1e687f2.jar)

---

## RagdollPhysics

### 能量粒子轨道

美化你的能量表现形式与交互。

- **补丁版本**：`2.0.0`
- **作者**：行者帕
- **适用版本**：`1.1.7`
- **下载**：[下载](https://raw.githubusercontent.com/ModinMobileSTS/SlaytheAmethystPlayerModCatalogue/main/mods/RagdollPhysics/%E8%83%BD%E9%87%8F%E7%B2%92%E5%AD%90%E8%BD%A8%E9%81%93-%E8%A1%8C%E8%80%85%E5%B8%95/amethyst.ai.patch.ragdollphysics.patch-1793725160103-e3db6396.jar)

---

## RainWorld

### Spine附件缺失崩溃修复

修复 RainWorld 角色 Spine 骨架在合并/切换皮肤后因缺少 ear2 等附件而抛出 IllegalArgumentException（Attachment not found）导致游戏崩溃的问题：为 Skeleton\.setAttachment\(String,String\) 增加前缀守卫，附件或槽位不存在时跳过调用并写入一次日志，其余情况完全保持原版行为。

- **补丁版本**：`0.1.1`
- **作者**：NIF
- **适用版本**：`4.0.0`
- **下载**：[下载](https://raw.githubusercontent.com/ModinMobileSTS/SlaytheAmethystPlayerModCatalogue/main/mods/RainWorld/Spine%E9%99%84%E4%BB%B6%E7%BC%BA%E5%A4%B1%E5%B4%A9%E6%BA%83%E4%BF%AE%E5%A4%8D-NIF/amethyst.ai.patch.rainworld.patch-1794898577552-c0f5614b.jar)

---

## RandomNumberPredictionMaster

### 原版预测与涅奥祝福重选

只对能更改的随机结果做预测，并支持涅奥祝福重选。

推算只用随机数副本、不消耗游戏随机数；触发那一刻本来就会显示、或选择前无法改变/无法确定（如魔法书、工具箱、尼尔瑞的抄本、翘曲钳、黑星、诅咒钥匙、套娃）一律不做。图片尺寸由「图片大小」决定（默认 75%，可调 50%–150%）。卡牌叠放方向默认：「右盖左」、「下盖上」。设置里能关掉原版关键词提示，即卡牌效果的提示\(如格挡、易伤）。

一、涅奥祝福：悬停显示卡牌整组、药水详情、遗物详情与代价；选完可用「更改祝福」撤回重选，撤回点只写本模组配置、不改存档，强杀读档后仍可撤回。

二、变牌：变牌确认界面用真实结果替换随机翻牌；变牌时实时结果预测。

三、遗物：磨刀石／战纹涂料显示实际被升级的两张牌；潘多拉之盒显示替换初始打击与防御的牌；召唤铃显示三件遗物；坩埚显示五瓶药水；天球仪显示四组卡牌奖励；小房子显示随机升级的那张牌与那瓶药水。

四、篝火：悬停「挖掘」显示会挖到的遗物；带睡梦捕手时悬停「休息」显示可选的三张牌。

五、事件：微光、决斗、拾荒史莱姆、死亡冒险家、诅咒之书、换脸商人、蓝衣女子、成瘾者、蒙面强盗（只给确定的遗物：红色面具，已有则 Circlet）、大鱼、心灵绽放、神秘圆球、大图书馆、感知石、我们又见面了、陵墓、篝火精灵、尖端设计师、全知头骨。

六、可调节的设置：图片大小（50%–150%，默认 75）、涅奥始终有四个选项、开启涅奥选项预测、卡牌下盖上、卡牌右盖左、原版关键词提示、重置为默认。

- **补丁版本**：`1.0.0`
- **作者**：九梦
- **适用版本**：`1.0.0`
- **下载**：[下载](https://raw.githubusercontent.com/ModinMobileSTS/SlaytheAmethystPlayerModCatalogue/main/mods/RandomNumberPredictionMaster/%E5%8E%9F%E7%89%88%E9%A2%84%E6%B5%8B%E4%B8%8E%E6%B6%85%E5%A5%A5%E7%A5%9D%E7%A6%8F%E9%87%8D%E9%80%89-%E4%B9%9D%E6%A2%A6/amethyst.ai.patch.randomnumberpredictionmaster.patch-1795464400798-f6aa7163.jar)

---

## ReplayTheSpireMod

### Replay 漏译补全

Replay The Spire 自带中文已基本完整，本补丁补齐仍显示英文的内容：失明、潜藏威胁两个能力，蓝衣法师怪物及其招式，4 个地精/流浪者联动遗物与地精敲击牌，以及 3 条遗物解锁成就说明。

- **补丁版本**：`1.0.0`
- **作者**：csc001
- **适用版本**：`1.6.7`
- **下载**：[下载](https://raw.githubusercontent.com/ModinMobileSTS/SlaytheAmethystPlayerModCatalogue/main/mods/ReplayTheSpireMod/Replay%20%E6%BC%8F%E8%AF%91%E8%A1%A5%E5%85%A8-csc001/amethyst.ai.patch.replaythespiremod.patch-1794225505019-e080e50e.jar)

---

## RiskOfRelics

### Risk Of Relics 中文补全

补齐 Risk Of Relics 在简体中文下仍未翻译或缺失的文本：能力名称与描述（14 项全部汉化）、遗物文本（念珠、AtG 导弹、飞镖、雏菊、护盾发生器、酒瓮、众筹者、打火机、神像、聚焦装置、黄玉胸针、雨衣、便士）、卡牌“念珠”、机运神龛/净化池/死亡元素/神器密室事件、相位圣龛的行动条、UI 文本（遗物摧毁提示、3D 打印机废料串、模组设置说明、指令与复仇神格）以及 6 个关键字的名称与说明。仅在游戏语言为简体中文时加载，其余语言不受影响。

- **补丁版本**：`1.0.3`
- **作者**：csc001
- **适用版本**：`2.3.12`
- **下载**：[下载](https://raw.githubusercontent.com/ModinMobileSTS/SlaytheAmethystPlayerModCatalogue/main/mods/RiskOfRelics/Risk%20Of%20Relics%20%E4%B8%AD%E6%96%87%E8%A1%A5%E5%85%A8-csc001/amethyst.ai.patch.riskofrelics.patch-1794228127166-1b6c2f11.jar)

---

## RyoikiTenkai

### 猎手能力牌特效补齐

重做「必备工具」：以猎手腰侧的赤褐皮匣、银钩、冰蓝曲刃和钢锥替换绿色卡影与光圈。施加时开匣，叠加时重新展开；回合开始触发抽弃时提起下一件、收回上一件。不改抽弃规则。

- **补丁版本**：`3.7.0`
- **作者**：apricityx
- **适用版本**：`1.1.5`
- **下载**：[下载](https://raw.githubusercontent.com/ModinMobileSTS/SlaytheAmethystPlayerModCatalogue/main/mods/RyoikiTenkai/%E7%8C%8E%E6%89%8B%E8%83%BD%E5%8A%9B%E7%89%8C%E7%89%B9%E6%95%88%E8%A1%A5%E9%BD%90-apricityx/amethyst.ai.patch.ryoikitenkai.patch-1793074330811-30586f74.jar)

### 观者能力牌特效补齐

观者能力牌特效：洞悉现实改为专用的「校准刻印」——右侧身外的＋刻印，下方六道刻痕＝本场已升级的牌数；施放时演刻印成形与滑到栖位，触发时按新牌的真实去向落到手牌区／抽牌堆／弃牌堆。同时移除以手拒之（攻击牌）的全部特效与其设置开关。

- **补丁版本**：`6.6.0`
- **作者**：apricityx
- **适用版本**：`1.1.5`
- **下载**：[下载](https://raw.githubusercontent.com/ModinMobileSTS/SlaytheAmethystPlayerModCatalogue/main/mods/RyoikiTenkai/%E8%A7%82%E8%80%85%E8%83%BD%E5%8A%9B%E7%89%8C%E7%89%B9%E6%95%88%E8%A1%A5%E9%BD%90-apricityx/amethyst.ai.patch.ryoikitenkai.patch-1793076375821-ac0e26c7.jar)

### 铁甲战士能力牌特效补齐

为铁甲战士两张能力牌补齐/重做战斗特效：进化改为背后向上生长的三叉光芽（股数 = 1 \+ 额外抽牌数），抽到状态牌时标记环跟随那张牌移动、吸收弧汇入芽尖，并按额外抽牌数抛出光苞；金属化改为腰肋处环绕身体的分片护甲带（甲片数 = 每回合格挡点数），按深度排序绘制、甲体走普通混合、高光沿环扫过，回合末获得格挡时甲片合拢并亮起接缝，施放时甲片逐片飞入锁上；清除星芒与每回合的火星粒子，删除被取代的旧特效类。

- **补丁版本**：`2.6.0`
- **作者**：apricityx
- **适用版本**：`1.1.5`
- **下载**：[下载](https://raw.githubusercontent.com/ModinMobileSTS/SlaytheAmethystPlayerModCatalogue/main/mods/RyoikiTenkai/%E9%93%81%E7%94%B2%E6%88%98%E5%A3%AB%E8%83%BD%E5%8A%9B%E7%89%8C%E7%89%B9%E6%95%88%E8%A1%A5%E9%BD%90-apricityx/amethyst.ai.patch.ryoikitenkai.patch-1792905380963-42a27a3a.jar)

---

## ShionUnlock

### Shion地图Boss框空指针修复

修复 VUPShionMod\(ShionMod\) 自定义地图补丁 VUPShionMod\.ui\.Map\.ShionDungeonMap$BossHBPatch\.Insert 在 DungeonMap\.update 中的空指针崩溃：当 Mod 依赖的反射字段 DungeonMap\.mapOffsetY 不可读或 bossHb 为空时，临时让该补丁的触发条件不成立，从而跳过这段危险逻辑，其余 Shion 自定义地图绘制照常工作。

- **补丁版本**：`0.1.1`
- **作者**：十七
- **适用版本**：`1.0.0`
- **下载**：[下载](https://raw.githubusercontent.com/ModinMobileSTS/SlaytheAmethystPlayerModCatalogue/main/mods/ShionUnlock/Shion%E5%9C%B0%E5%9B%BEBoss%E6%A1%86%E7%A9%BA%E6%8C%87%E9%92%88%E4%BF%AE%E5%A4%8D-%E5%8D%81%E4%B8%83/amethyst.ai.patch.shionunlock.patch-1798834149617-50ed728b.jar)

---

## Snowpunk

### 雪人列车长汉化修正

修正 The Conductor（Snowpunk）简体中文文本并统一为官方中文风格。本轮新增「温度行」重写：原模组描述里的温度行只写关键词、不写层数，导致「只升级温度」的档位在卡面上看不出提升；现在改为「2 层 酷寒 。」「1 层 炽热 。」，升级变化直接可见（有「炽燃」改装时不重复）。卡面淡青绿/淡红是温度染色：冷（酷寒）打出时抽等量牌，热（炽热）打出后进入蒸发堆。此前已修正：31 张 uDesc\(\) 卡的 UPGRADE\_DESCRIPTION 齐全、按下标取词数组与代码索引一致、蒸发提示数组由 1 条补为 3 条修崩溃、多次升级等级后缀改为「\+」并重新指向父模组静态缓存、能力/遗物/关键词/药水/界面提示统一 \#y中文 与中文词。

- **补丁版本**：`1.4.0`
- **作者**：aaa厂长滑稽
- **适用版本**：`1.1.2`
- **下载**：[下载](https://raw.githubusercontent.com/ModinMobileSTS/SlaytheAmethystPlayerModCatalogue/main/mods/Snowpunk/%E9%9B%AA%E4%BA%BA%E5%88%97%E8%BD%A6%E9%95%BF%E6%B1%89%E5%8C%96%E4%BF%AE%E6%AD%A3-aaa%E5%8E%82%E9%95%BF%E6%BB%91%E7%A8%BD/amethyst.ai.patch.snowpunk.patch-1797209724617-2567477a.jar)

---

## SomnambulantMod

### 梦游者模组中文本地化

为 The Somnambulant（梦游者）模组补全简体中文本地化：卡牌/能力/遗物/药水文本、关键字（思维屏障/飞行/幻影）、角色名与选人文本、结局与吸血鬼事件文本、卡牌选择界面英文提示、模组设置面板与徽章文本；同时修复加载补丁后父模组类扫描因 CodeSource 缺失导致的启动崩溃。

- **补丁版本**：`0.2.1`
- **作者**：玄羽
- **适用版本**：`1.11`
- **下载**：[下载](https://raw.githubusercontent.com/ModinMobileSTS/SlaytheAmethystPlayerModCatalogue/main/mods/SomnambulantMod/%E6%A2%A6%E6%B8%B8%E8%80%85%E6%A8%A1%E7%BB%84%E4%B8%AD%E6%96%87%E6%9C%AC%E5%9C%B0%E5%8C%96-%E7%8E%84%E7%BE%BD/amethyst.ai.patch.somnambulantmod.patch-1798642136155-b845ce1b.jar)

---

## SpearAndShield

### 商店服务卡与确认键排版优化

商店内&quot;卡牌移除服务&quot;（原版图标）与&quot;卡牌融合服务&quot;（本模组图标）原先互相重叠、融合图标还被屏幕右边缘裁掉，并且都压在右下角&quot;确认&quot;键上，手机上很难点。补丁把两张服务卡统一成相同尺寸、等间距排成一行，整体上移到&quot;确认&quot;键上方（与商店底排卡牌顶边对齐），并保持&quot;移除卡在左、融合卡在右&quot;的相对顺序；同时同步缩放悬停放大效果与点击热区，使三者互不重叠、间距均衡。

- **补丁版本**：`0.2.0`
- **作者**：念
- **适用版本**：`1.0.8`
- **下载**：[下载](https://raw.githubusercontent.com/ModinMobileSTS/SlaytheAmethystPlayerModCatalogue/main/mods/SpearAndShield/%E5%95%86%E5%BA%97%E6%9C%8D%E5%8A%A1%E5%8D%A1%E4%B8%8E%E7%A1%AE%E8%AE%A4%E9%94%AE%E6%8E%92%E7%89%88%E4%BC%98%E5%8C%96-%E5%BF%B5/amethyst.ai.patch.spearandshield.patch-1797177897070-ca35ff06.jar)

---

## Spirepass

### Spirepass 41级彩蛋一键解锁

进入游戏时自动解锁 Spirepass（尖塔通行证）隐藏的 41 级彩蛋并写盘保存，无需再连点 marcus 开关 5 次、满足 2000 XP 且玩家名为 &quot;pee&quot;。

- **补丁版本**：`0.2.0`
- **作者**：ZAQOU
- **适用版本**：`1.4.3`
- **下载**：[下载](https://raw.githubusercontent.com/ModinMobileSTS/SlaytheAmethystPlayerModCatalogue/main/mods/Spirepass/Spirepass%2041%E7%BA%A7%E5%BD%A9%E8%9B%8B%E4%B8%80%E9%94%AE%E8%A7%A3%E9%94%81-ZAQOU/amethyst.ai.patch.spirepass.patch-1792849960971-900cc5c1.jar)

---

## SteamMerchant

### Steam商人娘化兼容

让 Steam 风格商人在加载娘化模组（Feminize the Spire）时使用其娘化商人立绘、娘化指向手图片，并跟随娘化模组的 R18 开关切换到 nsfw 皮肤。

- **补丁版本**：`0.1.1`
- **作者**：玄羽
- **适用版本**：`1.0.1`
- **下载**：[下载](https://raw.githubusercontent.com/ModinMobileSTS/SlaytheAmethystPlayerModCatalogue/main/mods/SteamMerchant/Steam%E5%95%86%E4%BA%BA%E5%A8%98%E5%8C%96%E5%85%BC%E5%AE%B9-%E7%8E%84%E7%BE%BD/amethyst.ai.patch.steammerchant.patch-1798129380553-cad6ab65.jar)

---

## Stellive

### 帕斯泰尔中文补丁

简体中文汉化帕斯泰尔的卡牌、角色、遗物、状态、事件与教程；补译重绘原版牌、卡牌标签及署名、教程按钮和选牌提示，并翻译运行时模组资料。

- **补丁版本**：`1.4.6`
- **作者**：ice
- **适用版本**：`1.0.6`
- **下载**：[下载](https://raw.githubusercontent.com/ModinMobileSTS/SlaytheAmethystPlayerModCatalogue/main/mods/Stellive/%E5%B8%95%E6%96%AF%E6%B3%B0%E5%B0%94%E4%B8%AD%E6%96%87%E8%A1%A5%E4%B8%81-ice/amethyst.ai.patch.stellive.patch-1794891538184-6ccfe961.jar)

---

## TS05\_Marisa

### 黑猫事件选项残留修复

修复黑猫事件重掷后选项残留：魔理沙模组在 AbstractDungeon\.getEvent 之后丢弃已构造的事件（黑猫/蘑菇事件）并重抽，被丢弃实例已写入全局静态 RoomEventDialog\.optionList 的选项按钮不会被撤销，导致真正事件的房间里同时出现猫事件选项、且真正事件的选项因共享列表长度参与坐标计算而错位跑出屏幕。补丁在每次抽取事件前清空残留选项，并在图像类事件房间入场后清空房间对话列表、纠正共享事件类型为 IMAGE。

- **补丁版本**：`1.0.0`
- **作者**：lution
- **适用版本**：`0.15.4`
- **下载**：[下载](https://raw.githubusercontent.com/ModinMobileSTS/SlaytheAmethystPlayerModCatalogue/main/mods/TS05_Marisa/%E9%BB%91%E7%8C%AB%E4%BA%8B%E4%BB%B6%E9%80%89%E9%A1%B9%E6%AE%8B%E7%95%99%E4%BF%AE%E5%A4%8D-lution/amethyst.ai.patch.ts05_marisa.patch-1796046315960-4d559d9d.jar)

---

## TheNecrobinder

### 亡灵契约师汉化修复

为「亡灵契约师」模组提供简体中文本地化及缺陷修复。涵盖全部内容（卡牌、遗物、能力、关键词、角色、事件等）的中文翻译，以及以下修复：四处选牌界面一帧即结束导致游戏死锁的卡死问题；奥斯蒂死亡淡出期间误清除新召唤实例；右手法掌牌补丁硬编码行号在版本更新后失效；领域与友谊能力描述中能量图标显示为红色的问题；牺牲牌在奥斯蒂未存活时打出会崩溃的空指针；解缚命匣因遗物标识缺少前缀导致永远无法在商店刷出；女妖之嚎在刚抽入手牌时追溯计算本战斗全部有飘牌造成费用骤降的问题；中文环境下赋予有飘/保留/重放描述前缀显示为英文的问题。

- **补丁版本**：`0.0.8`
- **作者**：24
- **适用版本**：`1.1.0`
- **下载**：[下载](https://raw.githubusercontent.com/ModinMobileSTS/SlaytheAmethystPlayerModCatalogue/main/mods/TheNecrobinder/%E4%BA%A1%E7%81%B5%E5%A5%91%E7%BA%A6%E5%B8%88%E6%B1%89%E5%8C%96%E4%BF%AE%E5%A4%8D-24/amethyst.ai.patch.thenecrobinder.patch-1793620024231-b157a118.jar)

---

## TheNohDancer

### 能乐舞者中文翻译

The Noh Dancer（Kokoro）模组自带 zhs 翻译不完整，仍有英文残留。本补丁在其字符串加载完成后用覆盖 JSON 重新加载：挑战模式运行修饰符（怒火无边等）、UI 字符串（挑战模式选择、关键词图标裁剪文本）、幻想乡联动角色对话（GensokyoModExtra）、淡漠姿势说明；并在主菜单初始化后将设置面板三个英文按钮和模组徽章名称/描述替换为中文。仅在简体中文环境下生效。

- **补丁版本**：`1.0.0`
- **作者**：T3Getty
- **适用版本**：`1.1.1`
- **下载**：[下载](https://raw.githubusercontent.com/ModinMobileSTS/SlaytheAmethystPlayerModCatalogue/main/mods/TheNohDancer/%E8%83%BD%E4%B9%90%E8%88%9E%E8%80%85%E4%B8%AD%E6%96%87%E7%BF%BB%E8%AF%91-T3Getty/amethyst.ai.patch.thenohdancer.patch-1794819040986-5625394a.jar)

---

## TheRailgun

### 炮姐修复补丁

修复卡牌显示与文字描述

修改了部分卡牌效果

- **补丁版本**：`0.4.2`
- **作者**：ice
- **适用版本**：`1.1.1`
- **下载**：[下载](https://raw.githubusercontent.com/ModinMobileSTS/SlaytheAmethystPlayerModCatalogue/main/mods/TheRailgun/%E7%82%AE%E5%A7%90%E4%BF%AE%E5%A4%8D%E8%A1%A5%E4%B8%81-ice/amethyst.ai.patch.therailgun.patch-1795488826242-2eff0a3d.jar)

---

## TimeKeeperMod

### TimeKeeper皮肤立绘修复

修复 TimeKeeper 附带的原版角色皮肤（铁甲战士「苦痛恶魔」、静默猎手「花烛君主」）：选人界面立绘改到背景立绘之后绘制，正常显示；皮肤序号改用独立配置文件，避免母模组三个界面共用存档键 TimeCutter:skin 在读档时把序号刷回默认；玩家角色进入游戏第一帧无条件重设一次骨架，之后定期复查，被还原就补回；换骨架按「皮肤→备用皮肤→默认」逐级尝试，用骨架是否真的被替换判定成功。

- **补丁版本**：`0.6.1`
- **作者**：浮尘
- **适用版本**：`1.4.5`
- **下载**：[下载](https://raw.githubusercontent.com/ModinMobileSTS/SlaytheAmethystPlayerModCatalogue/main/mods/TimeKeeperMod/TimeKeeper%E7%9A%AE%E8%82%A4%E7%AB%8B%E7%BB%98%E4%BF%AE%E5%A4%8D-%E6%B5%AE%E5%B0%98/amethyst.ai.patch.timekeepermod.patch-1794519907664-4dd7ac7b.jar)

---

## VUPShionMod

### ShionMod全内容解锁

解锁 ShionMod\(Anastasia Project\) 中需要达成条件才能获得的全部角色皮肤/形态（含 Shion、王川各 9/5 种及其他角色皮肤）与模组内置成就：进入角色选择界面时把解锁状态写入当前存档位并保存，统计界面中的模组成就同步显示为已解锁。

- **补丁版本**：`1.0.1`
- **作者**：Ginga
- **适用版本**：`10.1.10`
- **下载**：[下载](https://raw.githubusercontent.com/ModinMobileSTS/SlaytheAmethystPlayerModCatalogue/main/mods/VUPShionMod/ShionMod%E5%85%A8%E5%86%85%E5%AE%B9%E8%A7%A3%E9%94%81-Ginga/amethyst.ai.patch.vupshionmod.patch-1795205123505-4762952b.jar)

---

## VeigarMod

### 邪恶小法师汉化

为 Veigar Mod 添加简体中文本地化（卡牌/能力/遗物/事件/药水/角色/充能球/关键词及设置面板、模组徽章标签）；修正中文卡面中模组关键词与本体关键词的排版与高亮（关键词独立成词并使用中文关键词名）；修复横版地图 Simple Map 启动时因 simplemap/images 与 simplemap/localization 目录探测失败导致游戏崩溃的问题。

- **补丁版本**：`0.3.1`
- **作者**：玄羽
- **适用版本**：`1.3.5`
- **下载**：[下载](https://raw.githubusercontent.com/ModinMobileSTS/SlaytheAmethystPlayerModCatalogue/main/mods/VeigarMod/%E9%82%AA%E6%81%B6%E5%B0%8F%E6%B3%95%E5%B8%88%E6%B1%89%E5%8C%96-%E7%8E%84%E7%BE%BD/amethyst.ai.patch.veigarmod.patch-1798126576824-a3c20c13.jar)

---

## YakuzaMod

### Yakuza卡牌效果调整

调整若干Yakuza卡牌，均同步更新卡牌描述：非法武器/抓取精力饮料/抓取鬼炎的匕首及升级版改为1费；龙神及升级版改为2费；抓取摩托车及升级版改为2费；斗技场改为1费、斗技场\+改为0费；铁拳伤害改为14、铁拳\+改为18；四代目会长及升级版改为1费且获得热血值由3点改为2点；究极的精髓及升级版增加「保留」；抓取单车及升级版改为1费并获得「消耗」；缴械的精髓及升级版消耗热血值由2点改为1点；像笨蛋一样及升级版新增获得1层热血值、升级版抽牌2改3、实际易伤3改2；闪身击及升级版新增获得格挡（基础1/3点），卡面改为 \!B\! 动态数值并受热血值与敏捷影响（同时按相同算法结算实际格挡）；抓取破管道及升级版新增抽1张牌；修缮及升级版新增获得5点格挡；废品回收及升级版的道具损坏触发改为「一回合一次」，卡牌与能力描述同步；废品回收\+改为0费并移除「固有」；冲刺连击及升级版获得费用由1点改为2点；应龙之怒改为1费、应龙之怒\+新增抽2张牌。

- **补丁版本**：`0.9.1`
- **作者**：暴龙
- **适用版本**：`1.3.7`
- **下载**：[下载](https://raw.githubusercontent.com/ModinMobileSTS/SlaytheAmethystPlayerModCatalogue/main/mods/YakuzaMod/Yakuza%E5%8D%A1%E7%89%8C%E6%95%88%E6%9E%9C%E8%B0%83%E6%95%B4-%E6%9A%B4%E9%BE%99/amethyst.ai.patch.yakuzamod.patch-1794984085479-38b83388.jar)

---

## YuAiBloodMusic

### 残血播放修复与音量滑条

修复原版残血播放的四个缺陷：解码失败后永久停播、BGM 压低反射永久失效、新一局续播上一局进度、播放状态与实际音频不同步。

\.新增配置面板音量滑条。

- **补丁版本**：`1.0.2`
- **作者**：yanx
- **适用版本**：`1.2.0`
- **下载**：[下载](https://raw.githubusercontent.com/ModinMobileSTS/SlaytheAmethystPlayerModCatalogue/main/mods/YuAiBloodMusic/%E6%AE%8B%E8%A1%80%E6%92%AD%E6%94%BE%E4%BF%AE%E5%A4%8D%E4%B8%8E%E9%9F%B3%E9%87%8F%E6%BB%91%E6%9D%A1-yanx/amethyst.ai.patch.yuaibloodmusic.patch-1795428133829-46b6c6c0.jar)

---

## acaciamod

### 安卡希雅Mod全内容解锁

解锁安卡希雅Mod的全部条件解锁内容：启动时把婚纱/泳装/地雷装三套衣柜服装的解锁标记写入 Mod 配置，并把全部 30 张卡的签名卡面在 SignatureLib 中解锁并启用，由此同时解锁 12 张卡的 Extreme 变体与全部 30 个签名挑战（批量解锁不弹成就提示）。

- **补丁版本**：`1.0.1`
- **作者**：fltr
- **适用版本**：`0.9.0`
- **下载**：[下载](https://raw.githubusercontent.com/ModinMobileSTS/SlaytheAmethystPlayerModCatalogue/main/mods/acaciamod/%E5%AE%89%E5%8D%A1%E5%B8%8C%E9%9B%85Mod%E5%85%A8%E5%86%85%E5%AE%B9%E8%A7%A3%E9%94%81-fltr/amethyst.ai.patch.acaciamod.patch-1798801353227-dbc6ce59.jar)

---

## allcardsupgraded

### 开局遗物自选与三蛋修复

在 mod 设置面板里自选开局遗物（自绘底板 \+ 稀有度筛选 \+ 12×4 图标网格 \+ 翻页/清空/启用开关，配置写入 startRelics\.ini），开局第 0 层发放所选遗物并从遗物池移除；同时修复父 mod 三蛋逻辑（跳过 grantEggsAndUpgradeStartingDeck，只在开局发放、hasRelic 去重、全池清理）。兼容性加固：起始牌组升级改为快照遍历并逐张 try/catch，避免部分 mod 卡牌在 upgrade\(\) 中改动卡组导致的 ConcurrentModificationException；遗物发放与遗物清单枚举同样改为快照 \+ 单项容错。

- **补丁版本**：`0.7.0`
- **作者**：yanx
- **适用版本**：`1.0.5`
- **下载**：[下载](https://raw.githubusercontent.com/ModinMobileSTS/SlaytheAmethystPlayerModCatalogue/main/mods/allcardsupgraded/%E5%BC%80%E5%B1%80%E9%81%97%E7%89%A9%E8%87%AA%E9%80%89%E4%B8%8E%E4%B8%89%E8%9B%8B%E4%BF%AE%E5%A4%8D-yanx/amethyst.ai.patch.allcardsupgraded.patch-1794761964489-b1688790.jar)

---

## anniv6

### 尖塔生态 中文补完与修正

为 Spire Biomes（anniv6）简体中文补充遗漏并修正错误的本地化文本：补上缺失的卡牌升级描述与统计标签、修正未翻译的遗物计数器/怪物名称/界面标签，并补上缺失的兼容补丁界面文本（仅覆盖 zhs，不改动其他语言，也不影响英文）。

- **补丁版本**：`0.1.0`
- **作者**：csc001
- **适用版本**：`1.6.4`
- **下载**：[下载](https://raw.githubusercontent.com/ModinMobileSTS/SlaytheAmethystPlayerModCatalogue/main/mods/anniv6/%E5%B0%96%E5%A1%94%E7%94%9F%E6%80%81%20%E4%B8%AD%E6%96%87%E8%A1%A5%E5%AE%8C%E4%B8%8E%E4%BF%AE%E6%AD%A3-csc001/amethyst.ai.patch.anniv6.patch-1797646146339-81a41475.jar)

---

## anniv7

### 尖塔咖啡厅汉化

将尖塔咖啡厅（Spire Cafe）完整汉化为简体中文（含对话、卡牌、遗物、事件、关键词与 Missingno 乱码文本）。本次修复玩家可见文本中的多余标记：清除中文对话里的 \[\#颜色\] 与 \[\] 残留；用游戏原生的词首颜色标记恢复「黏糊糊的」「完美」「混沌/不谐」等词的着色；清除对话中会原样显示的星号（改为中文括号与直接拟声）；修正斯派克史莱姆、蛇蜥酒保等处会导致 \~ 或 \#b 露出字符的写法。

- **补丁版本**：`0.6.0`
- **作者**：水母2号
- **适用版本**：`1.3.1`
- **下载**：[下载](https://raw.githubusercontent.com/ModinMobileSTS/SlaytheAmethystPlayerModCatalogue/main/mods/anniv7/%E5%B0%96%E5%A1%94%E5%92%96%E5%95%A1%E5%8E%85%E6%B1%89%E5%8C%96-%E6%B0%B4%E6%AF%8D2%E5%8F%B7/amethyst.ai.patch.anniv7.patch-1794666714568-7c71ea40.jar)

### 尖塔咖啡厅进入崩溃修复

修复 Spire Cafe 进入咖啡厅房间时崩溃的问题：修正生态化身顾客在可用生物群系少于 3 个时 rollBiomes 的列表越界异常，并为房间生成流程增加容错——已看记录为空时重建、canSpawn 抛异常时视为不可出现、候选列表被过滤空时逐级放宽、互动对象构造失败时改用同类型可用对象、名字/作者缺失不再抛异常、商人商店生成失败不再中断进入。

- **补丁版本**：`0.1.2`
- **作者**：T3Getty
- **适用版本**：`1.3.1`
- **下载**：[下载](https://raw.githubusercontent.com/ModinMobileSTS/SlaytheAmethystPlayerModCatalogue/main/mods/anniv7/%E5%B0%96%E5%A1%94%E5%92%96%E5%95%A1%E5%8E%85%E8%BF%9B%E5%85%A5%E5%B4%A9%E6%BA%83%E4%BF%AE%E5%A4%8D-T3Getty/amethyst.ai.patch.anniv7.patch-1795401953659-7100e947.jar)

---

## anniv8

### Spire Quests 存档进度与藏宝图标记修复

修复 Spire Quests 两个与读档相关的问题：1\) 黄金赌注（BalatroQuest）的「击败8场盲注战斗」进度存在静态变量里，退出重进后归零——改为把进度写入存档并在读档后恢复，同一节点只计一次；2\) 藏宝图（TreasureMapQuest）的标记在任务对象重建时丢失起始节点，导致读档后 X 标记跑到随机休息处或不再出现——标记前改用任务自身保存的起始节点重新计算，并在本幕前方已无可达休息处时不再刷出该任务。

- **补丁版本**：`1.0.0`
- **作者**：lution
- **适用版本**：`1.1.5`
- **下载**：[下载](https://raw.githubusercontent.com/ModinMobileSTS/SlaytheAmethystPlayerModCatalogue/main/mods/anniv8/Spire%20Quests%20%E5%AD%98%E6%A1%A3%E8%BF%9B%E5%BA%A6%E4%B8%8E%E8%97%8F%E5%AE%9D%E5%9B%BE%E6%A0%87%E8%AE%B0%E4%BF%AE%E5%A4%8D-lution/amethyst.ai.patch.anniv8.patch-1794476013660-193ba5b9.jar)

### Spire Quests 触屏放弃任务

让 Spire Quests 的「放弃任务」在触屏上可用：原版要求打开任务板后，在已激活任务条目上持续按住鼠标右键 2 秒才会放弃；触屏只能产生左键/触摸事件，因此无法完成。补丁在 QuestUI\.update 执行期间把「按住任务条目」的触摸手势临时映射为右键按下/保持/松开状态，长按 2 秒即可放弃任务，仍保留原版的红色渐变倒计时与松手取消，且不会让同帧其它代码看到伪造的右键；调试模式下不生效。

- **补丁版本**：`1.0.0`
- **作者**：lution
- **适用版本**：`1.1.5`
- **下载**：[下载](https://raw.githubusercontent.com/ModinMobileSTS/SlaytheAmethystPlayerModCatalogue/main/mods/anniv8/Spire%20Quests%20%E8%A7%A6%E5%B1%8F%E6%94%BE%E5%BC%83%E4%BB%BB%E5%8A%A1-lution/amethyst.ai.patch.anniv8.patch-1797132200441-7a266b4a.jar)

### 任务遗物文本与任务栏排版修复

修复 Bundle of Energy/Bundlecore 任务遗物（黏滑圆顶礼帽、镀金之剑）描述中的英文内部关键词为中文，并补充“具现”关键词；同时保留 Spire Quests 任务栏行距、任务间距与底板调整及 anniv8 中文内部键修复。

- **补丁版本**：`0.2.0`
- **作者**：csc001
- **适用版本**：`1.1.5`
- **下载**：[下载](https://raw.githubusercontent.com/ModinMobileSTS/SlaytheAmethystPlayerModCatalogue/main/mods/anniv8/%E4%BB%BB%E5%8A%A1%E9%81%97%E7%89%A9%E6%96%87%E6%9C%AC%E4%B8%8E%E4%BB%BB%E5%8A%A1%E6%A0%8F%E6%8E%92%E7%89%88%E4%BF%AE%E5%A4%8D-csc001/amethyst.ai.patch.anniv8.patch-1797650377814-00dc4855.jar)

---

## annualmember

### 会员卡领取选择

年度大会员原本在开局自动发放遗物「会员卡」，现改为每局开始时在涅奥房间弹出「领取／不领取」提示：选择领取才获得会员卡，选择不领取则不发放；开始时先拦截原自动发放，按选择结果处理，不影响之后的正常游玩。

- **补丁版本**：`1.0.5`
- **作者**：ZAQOU
- **适用版本**：`1.0.0`
- **下载**：[下载](https://raw.githubusercontent.com/ModinMobileSTS/SlaytheAmethystPlayerModCatalogue/main/mods/annualmember/%E4%BC%9A%E5%91%98%E5%8D%A1%E9%A2%86%E5%8F%96%E9%80%89%E6%8B%A9-ZAQOU/amethyst.ai.patch.annualmember.patch-1794748653587-a9578988.jar)

---

## apotheosisagent

### Apotheosis 铁甲战士离线决策助手

按原始事件协议提取数字参数，排除固定文案数字并读取设计师实际费用和数量；升级纠偏收紧至铁甲防御，战斗与删牌人工调整明确标示并保留原模型评分；清理临时重放代码，保留事件与纠偏回归及模型就绪日志。

- **补丁版本**：`0.12.30`
- **作者**：wunne
- **适用版本**：`0.1.0`
- **下载**：[下载](https://raw.githubusercontent.com/ModinMobileSTS/SlaytheAmethystPlayerModCatalogue/main/mods/apotheosisagent/Apotheosis%20%E9%93%81%E7%94%B2%E6%88%98%E5%A3%AB%E7%A6%BB%E7%BA%BF%E5%86%B3%E7%AD%96%E5%8A%A9%E6%89%8B-wunne/amethyst.ai.patch.apotheosisagent.patch-1797780554656-a6120a61.jar)

---

## aristocrat

### 加速卡牌失效修复

StSLib 弹窗加速修复

修复加速模组（Superfastnnode 等倍增 deltaTime）下 StS Lib 弹窗选择类卡牌（如大金库）选择无效果的问题。

- **补丁版本**：`1.0.5`
- **作者**：24
- **适用版本**：`1.0.5`
- **下载**：[下载](https://raw.githubusercontent.com/ModinMobileSTS/SlaytheAmethystPlayerModCatalogue/main/mods/aristocrat/%E5%8A%A0%E9%80%9F%E5%8D%A1%E7%89%8C%E5%A4%B1%E6%95%88%E4%BF%AE%E5%A4%8D-24/amethyst.ai.patch.aristocrat.patch-1793315821082-9a3ddbe7.jar)

---

## ascensionmod

### Ascension Reborn 汉化补丁

Ascension Reborn（进阶重制）简体中文汉化：补齐模组中仍为英文的自定义进阶界面按钮、短进阶/负进阶说明、遗物文本、重命名弹窗标题，并修复自定义模式&quot;纯净&quot;词条的翻译缺失。

- **补丁版本**：`1.0.0`
- **作者**：apricityx
- **适用版本**：`2.9.0`
- **下载**：[下载](https://raw.githubusercontent.com/ModinMobileSTS/SlaytheAmethystPlayerModCatalogue/main/mods/ascensionmod/Ascension%20Reborn%20%E6%B1%89%E5%8C%96%E8%A1%A5%E4%B8%81-apricityx/catalogue-7a08ab17eee21122b71abe9b.jar)

---

## aspiration

### Aspiration 英文残留汉化

补译 Aspiration 模组仍为英文的可见文本：将游戏内模组徽章简介“A mod, boyo\.”汉化为“一个模组，老兄。”。

- **补丁版本**：`0.1.0`
- **作者**：csc001
- **适用版本**：`1.9.6`
- **下载**：[下载](https://raw.githubusercontent.com/ModinMobileSTS/SlaytheAmethystPlayerModCatalogue/main/mods/aspiration/Aspiration%20%E8%8B%B1%E6%96%87%E6%AE%8B%E7%95%99%E6%B1%89%E5%8C%96-csc001/amethyst.ai.patch.aspiration.patch-1797641100263-6a9b10c1.jar)

---

## blackshop

### 黑店战斗选择界面卡死修复

修复黑店模组商人战斗（第20次点击买不起的商品触发）中使用攻击/技能/能力/无色药水、他山之石/发现等选牌界面，以及指定丢弃/指定消耗等手牌选择界面时游戏卡死的问题。根因：ShopkeeperFight\.start\(\) 将 AbstractDungeon\.previousScreen 设为非 null 的 CurrentScreen\.NONE，导致原版关闭界面流程不再复位 isScreenUp，战斗中的动作队列与玩家输入被永久跳过。补丁在 start\(\) 成功后把该哨兵值归一化为 null。

- **补丁版本**：`1.0.0`
- **作者**：yuyefengyang
- **适用版本**：`1.2.5`
- **下载**：[下载](https://raw.githubusercontent.com/ModinMobileSTS/SlaytheAmethystPlayerModCatalogue/main/mods/blackshop/%E9%BB%91%E5%BA%97%E6%88%98%E6%96%97%E9%80%89%E6%8B%A9%E7%95%8C%E9%9D%A2%E5%8D%A1%E6%AD%BB%E4%BF%AE%E5%A4%8D-yuyefengyang/amethyst.ai.patch.blackshop.patch-1798612005228-b31b42f2.jar)

---

## blademaster

### 刃舞者中文本地化

为 The Bladedancer: Reforged（blademaster）补充简体中文本地化：新增 zhs 的卡牌/能力/遗物/药水/角色/界面/关键词文本并注册中文关键词，同时在中文语言下修正模组硬编码英文（终结技需求提示、引导词条拼接、姿态名称、模组徽章）。

- **补丁版本**：`1.0.0`
- **作者**：玄羽
- **适用版本**：`1.0.14`
- **下载**：[下载](https://raw.githubusercontent.com/ModinMobileSTS/SlaytheAmethystPlayerModCatalogue/main/mods/blademaster/%E5%88%83%E8%88%9E%E8%80%85%E4%B8%AD%E6%96%87%E6%9C%AC%E5%9C%B0%E5%8C%96-%E7%8E%84%E7%BE%BD/amethyst.ai.patch.blademaster.patch-1798646088698-2b6148aa.jar)

---

## bloodstains

### Bloodstains 血迹卡汉化

Bloodstains 新增的「血迹」卡牌（致敬《黑暗之魂》系列）此前只有英文文本，现补充简体/繁体中文：卡名「血迹」与描述（虚无、获得金币、消耗），以及地图节点提示「此处保留着你上一次冒险中失去的 X 金币」和模组设置项「金币取回比例」。文本在父模组加载英文字符串之后写入游戏的本地化表，因此优先显示；并按游戏语言只加载简体或繁体一份，避免两者互相覆盖（旧版补丁同时加载，繁体总是盖掉简体）。

- **补丁版本**：`1.0.0`
- **作者**：apricityx
- **适用版本**：`1.1.0`
- **下载**：[下载](https://raw.githubusercontent.com/ModinMobileSTS/SlaytheAmethystPlayerModCatalogue/main/mods/bloodstains/Bloodstains%20%E8%A1%80%E8%BF%B9%E5%8D%A1%E6%B1%89%E5%8C%96-apricityx/amethyst.ai.patch.bloodstains.patch-1793414372835-120a9a7d.jar)

---

## buffinspect

### Buff面板拖动滚动

为 Buff 详情面板补上手机端操作：在面板列表区域按住并上下拖动即可滚动，拖动距离按行高换算成滚动行数；右上角提示文本改为「拖动或滚轮滚动 · 点面板外关闭」。原有滚轮滚动、点击外部/ESC/右键关闭与关闭按钮逻辑保持不变。

- **补丁版本**：`1.0.0`
- **作者**：Yemingxi
- **适用版本**：`1.0.1`
- **下载**：[下载](https://raw.githubusercontent.com/ModinMobileSTS/SlaytheAmethystPlayerModCatalogue/main/mods/buffinspect/Buff%E9%9D%A2%E6%9D%BF%E6%8B%96%E5%8A%A8%E6%BB%9A%E5%8A%A8-Yemingxi/amethyst.ai.patch.buffinspect.patch-1796192219639-b8a5b7e0.jar)

---

## bundle\_of\_content

### Bundle Of Content 中文本地化补全

补全 Bundle Of Content 的简体中文文本：全部 60 件遗物的名称、风味文字与效果描述重译为中文并按当前英文版本校正，关键词的标题与说明一并译为中文（创作者致敬类关键词保留原名）。在原模组加载完自带文本后再覆盖，由此修正原中文文件中仍为英文或已过时的条目。

- **补丁版本**：`1.0.0`
- **作者**：csc001
- **适用版本**：`4.0.15`
- **下载**：[下载](https://raw.githubusercontent.com/ModinMobileSTS/SlaytheAmethystPlayerModCatalogue/main/mods/bundle_of_content/Bundle%20Of%20Content%20%E4%B8%AD%E6%96%87%E6%9C%AC%E5%9C%B0%E5%8C%96%E8%A1%A5%E5%85%A8-csc001/amethyst.ai.patch.bundle_of_content.patch-1794224955296-4e0ec5b5.jar)

---

## bundle\_of\_energy

### Bundle Of Energy 汉化

为 Bundle Of Energy 提供简体中文文本：56 件遗物的名称/简介/风味文本、诅咒牌“皮革鞭”、能力“反活力/能量流失”、3 个创作者关键词说明，以及模组简介。仅在游戏语言为简体中文时覆盖原英文文本，其他语言保持原样。

- **补丁版本**：`1.0.1`
- **作者**：csc001
- **适用版本**：`2.2.3`
- **下载**：[下载](https://raw.githubusercontent.com/ModinMobileSTS/SlaytheAmethystPlayerModCatalogue/main/mods/bundle_of_energy/Bundle%20Of%20Energy%20%E6%B1%89%E5%8C%96-csc001/amethyst.ai.patch.bundle_of_energy.patch-1795259270750-ee371f64.jar)

### Bundle Of Energy 汉化

为 Bundle Of Energy 提供简体中文文本（56 件遗物、卡牌“皮革鞭”、能力“反活力/能量流失”、模组简介），仅简体中文下覆盖英文。本次新增：3 个创作者关键词补中文名（酥脆炒饭 / 海洋秘火术士 / 银幕卡纳斯图斯）并从 Keywords\.json 载入中文关键词说明，3 件遗物（西比尔毛绒玩偶、甜美树苗、愤怒图腾）描述里的英文关键词 token 改为中文。

- **补丁版本**：`1.1.0`
- **作者**：csc0010
- **适用版本**：`2.2.3`
- **下载**：[下载](https://raw.githubusercontent.com/ModinMobileSTS/SlaytheAmethystPlayerModCatalogue/main/mods/bundle_of_energy/Bundle%20Of%20Energy%20%E6%B1%89%E5%8C%96-csc0010/amethyst.ai.patch.bundle_of_energy.patch-1797648836300-833f9fcf.jar)

---

## bundle\_of\_food

### Bundle Of Food 中文本地化

为 Bundle Of Food 5\.2\.3 提供完整且与英文版对齐的简体中文本地化，覆盖 44 个遗物的名称、描述与风味文本，补全缺失的 PowerID 词条，并更新 4 个自定义关键词、休息处烹饪选项与怪物文本，修正旧版中文中过时的数值和机制描述。

- **补丁版本**：`1.0.0`
- **作者**：csc001
- **适用版本**：`5.2.3`
- **下载**：[下载](https://raw.githubusercontent.com/ModinMobileSTS/SlaytheAmethystPlayerModCatalogue/main/mods/bundle_of_food/Bundle%20Of%20Food%20%E4%B8%AD%E6%96%87%E6%9C%AC%E5%9C%B0%E5%8C%96-csc001/amethyst.ai.patch.bundle_of_food.patch-1797642244499-3dc4ae04.jar)

### Bundle Of Food 遗物无法选中修复

修复 boss 宝箱遗物选择界面中模组遗物无法选中的问题。原因是 bundlecore 在该界面追加的第四个（任务）遗物会复用同一实例，而 AbstractRelic\.spawn 只复位 isObtained、不复位 isDone；实例一旦被获得过，重新显示时引擎按“已获得”分支处理，点按只会打开遗物详情弹窗。补丁在 BossRelicSelectScreen\.open 结束时把界面内所有遗物的 isDone / isObtained 复位，使其恢复可选中与确认获得。

- **补丁版本**：`1.0.0`
- **作者**：lution
- **适用版本**：`5.2.3`
- **下载**：[下载](https://raw.githubusercontent.com/ModinMobileSTS/SlaytheAmethystPlayerModCatalogue/main/mods/bundle_of_food/Bundle%20Of%20Food%20%E9%81%97%E7%89%A9%E6%97%A0%E6%B3%95%E9%80%89%E4%B8%AD%E4%BF%AE%E5%A4%8D-lution/amethyst.ai.patch.bundle_of_food.patch-1794974802216-7c02b268.jar)

### 掐表限时时长放宽

bundlecore 的「掐表」状态会在玩家回合开始若干秒后强制结束回合（冠军 boss 的限时阶段等技能会施加）。补丁把该秒数上限放大为原来的 100 倍：在掐表状态每帧结算前，把它内部的时限字段重设为状态层数的 100 倍，使回合不再按几十秒被强制结束。状态图标的层数显示及其它状态均不受影响。

- **补丁版本**：`1.0.0`
- **作者**：lution
- **适用版本**：`5.2.3`
- **下载**：[下载](https://raw.githubusercontent.com/ModinMobileSTS/SlaytheAmethystPlayerModCatalogue/main/mods/bundle_of_food/%E6%8E%90%E8%A1%A8%E9%99%90%E6%97%B6%E6%97%B6%E9%95%BF%E6%94%BE%E5%AE%BD-lution/amethyst.ai.patch.bundle_of_food.patch-1796278051484-ab934bd1.jar)

---

## bundle\_of\_potions

### Bundle Of Potions 中文本地化补全

补全并修正 Bundle Of Potions 的简体中文本地化：覆盖 74 种药剂的名称、描述与风味文本中的未翻译或过时内容（如英文残留、过时的数值描述、缺失的效果说明），并翻译“充满力量的罐子”的选择界面提示文本。

- **补丁版本**：`1.0.0`
- **作者**：csc001
- **适用版本**：`4.1.1`
- **下载**：[下载](https://raw.githubusercontent.com/ModinMobileSTS/SlaytheAmethystPlayerModCatalogue/main/mods/bundle_of_potions/Bundle%20Of%20Potions%20%E4%B8%AD%E6%96%87%E6%9C%AC%E5%9C%B0%E5%8C%96%E8%A1%A5%E5%85%A8-csc001/amethyst.ai.patch.bundle_of_potions.patch-1797642927340-2ab35be5.jar)

---

## bundlecore

### Bundle Of Bundles 中文汉化

为 Bundle Of Bundles \(bundlecore\) 9\.3\.2 补齐简体中文本地化。原模组在 zhs 下部分文本回退英文且个别数组长度与英文不一致；本补丁在游戏语言为简体中文时重新加载完整中文的卡牌、遗物、能力、药水、充能球、怪物、UI、教程与关键词文本，覆盖同名 ID，并补回被英文覆盖的原版「黑暗核心」遗物文本。

- **补丁版本**：`1.0.0`
- **作者**：csc001
- **适用版本**：`9.3.2`
- **下载**：[下载](https://raw.githubusercontent.com/ModinMobileSTS/SlaytheAmethystPlayerModCatalogue/main/mods/bundlecore/Bundle%20Of%20Bundles%20%E4%B8%AD%E6%96%87%E6%B1%89%E5%8C%96-csc001/amethyst.ai.patch.bundlecore.patch-1797644399893-f2cf0113.jar)

---

## card\-forge

### Card Forge 汉化与铸卡界面

为 Card Forge 提供中文汉化（遗物名、风味文字、描述、选卡提示），并重写雷神之锤的铸卡界面：卡牌固定格位不再抖动，可按角色卡包筛选（默认当前角色），右侧竖条可长按拖动、两端 ▲▼ 翻页；已移除搜索输入功能。

- **补丁版本**：`1.6.0`
- **作者**：dhdkfkfkf
- **适用版本**：`1.4`
- **下载**：[下载](https://raw.githubusercontent.com/ModinMobileSTS/SlaytheAmethystPlayerModCatalogue/main/mods/card-forge/Card%20Forge%20%E6%B1%89%E5%8C%96%E4%B8%8E%E9%93%B8%E5%8D%A1%E7%95%8C%E9%9D%A2-dhdkfkfkf/amethyst.ai.patch.card-forge.patch-1794619003678-3033c233.jar)

---

## cardrefresh

### 刷新次数重复计数修复

修复存在两组卡牌奖励时，反复点击「跳过」再点开另一组奖励卡牌会无限累加刷新次数的问题：改为按奖励条目（RewardItem）去重，同一次奖励组只计 1 次刷新机会。

- **补丁版本**：`0.1.0`
- **作者**：麦
- **适用版本**：`0.3.0`
- **下载**：[下载](https://raw.githubusercontent.com/ModinMobileSTS/SlaytheAmethystPlayerModCatalogue/main/mods/cardrefresh/%E5%88%B7%E6%96%B0%E6%AC%A1%E6%95%B0%E9%87%8D%E5%A4%8D%E8%AE%A1%E6%95%B0%E4%BF%AE%E5%A4%8D-%E9%BA%A6/amethyst.ai.patch.cardrefresh.patch-1797255797362-45890dff.jar)

### 卡牌刷新单卡模式

•修复了sl之后，刷新次数不会还原的问题

•增加单卡刷新模式

- **补丁版本**：`1.4.0`
- **作者**：yanx
- **适用版本**：`0.3.0`
- **下载**：[下载](https://raw.githubusercontent.com/ModinMobileSTS/SlaytheAmethystPlayerModCatalogue/main/mods/cardrefresh/%E5%8D%A1%E7%89%8C%E5%88%B7%E6%96%B0%E5%8D%95%E5%8D%A1%E6%A8%A1%E5%BC%8F-yanx/amethyst.ai.patch.cardrefresh.patch-1794577030315-27d056f8.jar)

---

## challengethespire

### 挑战高塔补丁

解决sl后无法进入下一个房间，sl后出现其他怪物的问题

- **补丁版本**：`0.6.1`
- **作者**：T3Getty
- **适用版本**：`1.6.0`
- **下载**：[下载](https://raw.githubusercontent.com/ModinMobileSTS/SlaytheAmethystPlayerModCatalogue/main/mods/challengethespire/%E6%8C%91%E6%88%98%E9%AB%98%E5%A1%94%E8%A1%A5%E4%B8%81-T3Getty/amethyst.ai.patch.challengethespire.patch-1795417222011-0ae4c157.jar)

---

## chronomuncher

### 时序·信徒中文补丁

为 The Disciple 提供全量中文本地化。覆盖卡牌、遗物、复刻品、事件、关键词、力量、药水与界面文本，并修复能量图标渲染与悬浮提示翻译。当时序已至，信徒终临此刻。

- **补丁版本**：`3.7.1`
- **作者**：24
- **适用版本**：`2.0`
- **下载**：[下载](https://raw.githubusercontent.com/ModinMobileSTS/SlaytheAmethystPlayerModCatalogue/main/mods/chronomuncher/%E6%97%B6%E5%BA%8F%C2%B7%E4%BF%A1%E5%BE%92%E4%B8%AD%E6%96%87%E8%A1%A5%E4%B8%81-24/amethyst.ai.patch.chronomuncher.patch-1793399884157-536381f1.jar)

---

## coloredmap

### 兼容更大的UI

图标着色修复

- **补丁版本**：`0.3.0`
- **作者**：mmxd
- **适用版本**：`2.4.1`
- **下载**：[下载](https://raw.githubusercontent.com/ModinMobileSTS/SlaytheAmethystPlayerModCatalogue/main/mods/coloredmap/%E5%85%BC%E5%AE%B9%E6%9B%B4%E5%A4%A7%E7%9A%84UI-mmxd/amethyst.ai.patch.coloredmap.patch-1796808900070-54713c22.jar)

---

## com\.dsaita\.NavSys

### NavSys 优选路线

增加了意义不明的功能

- **补丁版本**：`1.13.5`
- **作者**：yanx
- **适用版本**：`1.1.0`
- **下载**：[下载](https://raw.githubusercontent.com/ModinMobileSTS/SlaytheAmethystPlayerModCatalogue/main/mods/com.dsaita.NavSys/NavSys%20%E4%BC%98%E9%80%89%E8%B7%AF%E7%BA%BF-yanx/amethyst.ai.patch.com.dsaita.navsys.patch-1794815217126-ed53f487.jar)

---

## downfall

### 崩坠史莱姆凝滞能量球等栏位bug修复

修复 Downfall 内置 Slimebound 的废料史莱姆球（ScrapOozeSlime）在球还没渲染出特效就被唤起时，cleanUpVFX 对空特效对象调用 finish\(\) 造成的空指针闪退；同一处缺陷也存在于冠军史莱姆球（ChampSlime），一并修复。补丁给这两个方法加了空值保护：特效对象不存在时跳过清理（已存在的特效照常结束），从而不再抛异常；Downfall 中同类写法（CultistSlime / SlowingSlime）已有判空，未做改动。

- **补丁版本**：`1.0.0`
- **作者**：123
- **适用版本**：`6.0.20`
- **下载**：[下载](https://raw.githubusercontent.com/ModinMobileSTS/SlaytheAmethystPlayerModCatalogue/main/mods/downfall/%E5%B4%A9%E5%9D%A0%E5%8F%B2%E8%8E%B1%E5%A7%86%E5%87%9D%E6%BB%9E%E8%83%BD%E9%87%8F%E7%90%83%E7%AD%89%E6%A0%8F%E4%BD%8Dbug%E4%BF%AE%E5%A4%8D-123/catalogue-c52a37e8798b05b2a8c701d7.jar)

### 崩坠扩展

保留2\.0\.0宝石与遗物数值。正常启动不自动执行伤害、交互和插槽回归测试，避免测试音效、震屏及伤害粒子遗留。开局遗物队列排除小火把火焰与光晕粒子；记录最终离开请求，待奖励批次捕获、逐件发放和选牌完成后打开地图；支持空批次释放延后地图及读取涅奥最终对话恢复队列；保护打孔器与宝石枪选牌结果不被涅奥奖励逻辑误用。已移除临时沙箱开房和点击控制命令。

- **补丁版本**：`2.0.3`
- **作者**：dtl
- **适用版本**：`6.0.20`
- **下载**：[下载](https://raw.githubusercontent.com/ModinMobileSTS/SlaytheAmethystPlayerModCatalogue/main/mods/downfall/%E5%B4%A9%E5%9D%A0%E6%89%A9%E5%B1%95-dtl/amethyst.ai.patch.downfall.patch-1796290165565-2e03f51b.jar)

### 崩坠联机兼容修复

修复联机游玩崩坠（Downfall）时的三个问题：1\) 大厅勾选“崩坠地图”后地图不翻转、不进入崩坠流程：在开局与地图生成前把大厅设置（勾选框或自定义模组“崩坠”）同步到 Downfall 的 evilMode，绕过被汉化补丁替换掉的大厅出发按钮；2\) 翻转地图节点错位：地图生成结束时检测联机模组的节点抖动同步是否覆盖了 Downfall 给节点加的 400\*scale 上移量，被覆盖则补回并重建连线点阵；3\) 逃跑商人血量错乱与心脏商店看不到队友/无法交易：商人改用“剩余血量比例”在两个客户端间保持一致，保留崩坠“残血继承”的反制玩法，避免 400/800、0 血开打；商店与篝火中把“同一地图格子”队友的房间阶段编号对齐到本地（崩坠心脏商店会让编号多加，导致先到与后到两台机器编号不一致），使队友人物与交易名单恢复，坐标、幕、幕内计数一概不改、战斗不生效。

- **补丁版本**：`1.4.0`
- **作者**：xieks3
- **适用版本**：`6.0.20`
- **下载**：[下载](https://raw.githubusercontent.com/ModinMobileSTS/SlaytheAmethystPlayerModCatalogue/main/mods/downfall/%E5%B4%A9%E5%9D%A0%E8%81%94%E6%9C%BA%E5%85%BC%E5%AE%B9%E4%BF%AE%E5%A4%8D-xieks3/catalogue-97b6b87babe1f35071d67747.jar)

### 崩坠遗物补丁

为 Downfall 新增附属遗物「巫师长袍」：稀有品阶，每回合开始时获得 3 点崩坠原生「法力」（地精法师的 Gremlin:Wiz 状态，与法师杖、巫师帽、法力词条联动），在遗物自身回合开始阶段给予，第一回合也会触发。以共享方式注册，所有角色可携带，方便联机开局遗物配置；带中英文本地化，贴图沿用崩坠已有的斗篷遗物。

- **补丁版本**：`1.2.0`
- **作者**：123
- **适用版本**：`6.0.20`
- **下载**：[下载](https://raw.githubusercontent.com/ModinMobileSTS/SlaytheAmethystPlayerModCatalogue/main/mods/downfall/%E5%B4%A9%E5%9D%A0%E9%81%97%E7%89%A9%E8%A1%A5%E4%B8%81-123/catalogue-d2e61ac85aac60cd2819c215.jar)

### 针对骨妹mod的崩坠遗物提示空指针修复

修复崩坠幽魂外质\(Hecktoplasm\)等遗物在 Boss 宝箱生成时因关键词表 parentWord 缺键导致 TipHelper\.capitalize 空指针闪退：启动时补齐 parentWord 缺失记录，并把 AbstractRelic\.initializeTips 中对关键词表的查表替换为空安全版本（兜住启动后才写入的关键词，如死灵法师模组写入的&quot;灵魂&quot;）。同时为收藏家临时生命药水补上缺失的本地化关键词别名\(expansioncontent:temp\_hp\)，消除其提示文本报错。

- **补丁版本**：`0.1.1`
- **作者**：念
- **适用版本**：`9.9.6`
- **下载**：[下载](https://raw.githubusercontent.com/ModinMobileSTS/SlaytheAmethystPlayerModCatalogue/main/mods/downfall/%E9%92%88%E5%AF%B9%E9%AA%A8%E5%A6%B9mod%E7%9A%84%E5%B4%A9%E5%9D%A0%E9%81%97%E7%89%A9%E6%8F%90%E7%A4%BA%E7%A9%BA%E6%8C%87%E9%92%88%E4%BF%AE%E5%A4%8D-%E5%BF%B5/amethyst.ai.patch.downfall.patch-1797176049826-45447212.jar)

---

## duelistmod

### 决斗者模组卡牌中文化

为 Duelist Mod 提供简体中文本地化（卡牌/能力/遗物/药水/宝珠/事件/关键词/小贴士均已覆盖）；修复艾克佐迪亚部件列表片段丢失半角逗号导致战斗开始时 ExodiaPower\.updateDescription 抛 StringIndexOutOfBoundsException 崩溃的问题，并为 UI 译文增加结构字符（逗号、NL）保留校验。

- **补丁版本**：`0.6.3`
- **作者**：Robin
- **适用版本**：`4.2.0`
- **下载**：[下载](https://raw.githubusercontent.com/ModinMobileSTS/SlaytheAmethystPlayerModCatalogue/main/mods/duelistmod/%E5%86%B3%E6%96%97%E8%80%85%E6%A8%A1%E7%BB%84%E5%8D%A1%E7%89%8C%E4%B8%AD%E6%96%87%E5%8C%96-Robin/amethyst.ai.patch.duelistmod.patch-1798200210338-6597a523.jar)

---

## estaliaspire1

### 艾斯塔利亚修复补丁

修复主菜单重复百科按钮（科技入口固定为“艾丝科技”并去重）、六条关键词说明在手牌/卡组/百科/预览中显示；百科顶部保留唯一的“浅蓝色”艾丝标签（修正绘制时读取不存在的方法参数导致标签消失的问题），左侧不再重复显示该标签，其余模组标签连续排序；模组设置面板保持父模组原样。

- **补丁版本**：`0.9.2`
- **作者**：ice
- **适用版本**：`1.2.20`
- **下载**：[下载](https://raw.githubusercontent.com/ModinMobileSTS/SlaytheAmethystPlayerModCatalogue/main/mods/estaliaspire1/%E8%89%BE%E6%96%AF%E5%A1%94%E5%88%A9%E4%BA%9A%E4%BF%AE%E5%A4%8D%E8%A1%A5%E4%B8%81-ice/amethyst.ai.patch.estaliaspire1.patch-1794759961567-c42b8c4c.jar)

---

## falconer

### 驯鹰人中文本地化

为 Falconer（驯鹰人）模组补充简体中文本地化：卡牌、能力、遗物、药水、关键词、角色文本，以及 3 张牌的“无法打出”提示与模组徽章说明。

- **补丁版本**：`1.0.1`
- **作者**：玄羽
- **适用版本**：`0.84`
- **下载**：[下载](https://raw.githubusercontent.com/ModinMobileSTS/SlaytheAmethystPlayerModCatalogue/main/mods/falconer/%E9%A9%AF%E9%B9%B0%E4%BA%BA%E4%B8%AD%E6%96%87%E6%9C%AC%E5%9C%B0%E5%8C%96-%E7%8E%84%E7%BE%BD/amethyst.ai.patch.falconer.patch-1798131423119-37676177.jar)

---

## fnh

### 恐惧与饥饿神明牌加强

Fear And Hunger 神明牌数值平衡（不改变心眼需求与描述文本，只改数值，卡面数字自动同步）。水上行走：每个心眼的格挡由 5 降为 4。蜂刺：费用退回 2 费、伤害 1→2、中毒 3→4（每次命中已中毒敌人返还的心眼可直接抵扣其它牌费用，1 费版本无法平衡）。燃烧：降为 1 费、全体伤害/灼伤退回原值 8/6；灼烧大地：降为 1 费、每回合灼伤退回原值 3；水蛭虹吸：每种负面状态伤害由 6 降为 5；引火术：每心眼伤害 4→6、灼伤 3→4；朗基努斯打击：伤害 17→22。其它神明牌维持原加强值。

- **补丁版本**：`1.3.0`
- **作者**：lution
- **适用版本**：`0.0.1`
- **下载**：[下载](https://raw.githubusercontent.com/ModinMobileSTS/SlaytheAmethystPlayerModCatalogue/main/mods/fnh/%E6%81%90%E6%83%A7%E4%B8%8E%E9%A5%A5%E9%A5%BF%E7%A5%9E%E6%98%8E%E7%89%8C%E5%8A%A0%E5%BC%BA-lution/amethyst.ai.patch.fnh.patch-1794549458046-8d328fac.jar)

### 恐惧与饥饿音乐按角色限定

Fear And Hunger 模组原本无条件替换全部游戏音乐（主菜单、三层楼、商店、神龛、精英、Boss、心之绽、终幕与片尾），游玩其他角色时也会播放其音乐。本补丁在原模组的两个音乐替换补丁前抢先判定：只有在游玩恐惧与饥饿自建角色（或该角色为当前选中角色）时才使用其音乐，其他情况直接采用游戏原版音乐。模组自带的音效只会由它自己的卡牌、怪物、遗物等触发，不存在全局替换，因此无需改动。

- **补丁版本**：`1.0.0`
- **作者**：lution
- **适用版本**：`0.0.1`
- **下载**：[下载](https://raw.githubusercontent.com/ModinMobileSTS/SlaytheAmethystPlayerModCatalogue/main/mods/fnh/%E6%81%90%E6%83%A7%E4%B8%8E%E9%A5%A5%E9%A5%BF%E9%9F%B3%E4%B9%90%E6%8C%89%E8%A7%92%E8%89%B2%E9%99%90%E5%AE%9A-lution/amethyst.ai.patch.fnh.patch-1794047405169-716e9cb7.jar)

### 恐惧与饥饿高阶植物学加强

高阶植物学是能力牌，但它加成的植物牌全是一次性消耗牌，能力生效后常常无牌可用。本补丁为该能力新增效果：每回合开始时随机将 1 张已消耗的植物牌或【熟知灌丛】放入抽牌堆，升级后最多 2 张，消耗牌堆中没有这类牌时不发动；卡面文本同步新增该效果说明（基础版与升级版分别显示 1 张 / 最多 2 张）。

- **补丁版本**：`1.0.0`
- **作者**：lution
- **适用版本**：`0.0.1`
- **下载**：[下载](https://raw.githubusercontent.com/ModinMobileSTS/SlaytheAmethystPlayerModCatalogue/main/mods/fnh/%E6%81%90%E6%83%A7%E4%B8%8E%E9%A5%A5%E9%A5%BF%E9%AB%98%E9%98%B6%E6%A4%8D%E7%89%A9%E5%AD%A6%E5%8A%A0%E5%BC%BA-lution/amethyst.ai.patch.fnh.patch-1794673371934-48ef3dd7.jar)

---

## fuZhouMod

### 圣主卡死现场抓取

卡死只能强杀时游戏写不出日志，本补丁内置看门狗自动记录现场。输出位置：主文件为游戏 logs 目录下的 fuzhou\-watchdog\.log，可随启动器「导出日志」一起打包；同时在游戏根目录留一份 fuzhou\-watchdog\.txt 备份，文件开头写明两条绝对路径与用法。主线程停滞 3 秒即记录内存、房间、玩家生命与能力、手牌、动作队列、怪物与线程栈；每 10 秒一行【存活】便于判断主线程是否还在跑；文件超 8MB 自动轮换。

- **补丁版本**：`0.3.0`
- **作者**：dhdkfkfkf
- **适用版本**：`1.2.9`
- **下载**：[下载](https://raw.githubusercontent.com/ModinMobileSTS/SlaytheAmethystPlayerModCatalogue/main/mods/fuZhouMod/%E5%9C%A3%E4%B8%BB%E5%8D%A1%E6%AD%BB%E7%8E%B0%E5%9C%BA%E6%8A%93%E5%8F%96-dhdkfkfkf/amethyst.ai.patch.fuzhoumod.patch-1794510181124-ae2439b0.jar)

### 圣主受击卡死修复

修复圣主受击时的卡死。根因是 GuFu（古夫）mod 的 luShi\.luShi\.onAttackAssit\(\) 用一个不推进下标的 while 循环找挡伤随从，遇到既不是随从也不是空槽的充能球（圣主的面具占槽）会永久循环，导致主线程彻底卡死、只能强杀。补丁不改 GuFu 也不改圣主：在 BaseMod 派发玩家受伤钩子前后，按原循环的判定顺序做一次无害推演，只在这次派发必然死循环或下标越界时，把毒住循环的球临时替换为空槽，派发结束立即原样还原；正常情况不做任何改动。不修改任何数值与其它逻辑。

- **补丁版本**：`0.1.0`
- **作者**：dhdkfkfkf
- **适用版本**：`1.2.9`
- **下载**：[下载](https://raw.githubusercontent.com/ModinMobileSTS/SlaytheAmethystPlayerModCatalogue/main/mods/fuZhouMod/%E5%9C%A3%E4%B8%BB%E5%8F%97%E5%87%BB%E5%8D%A1%E6%AD%BB%E4%BF%AE%E5%A4%8D-dhdkfkfkf/amethyst.ai.patch.fuzhoumod.patch-1794511969797-4188cd95.jar)

### 圣主贴图泄漏修复

修复圣主待机动画的贴图泄漏：disableIdleAnimation\(\) 只把 idleFrames 置空，20 张 517x572 的待机帧纹理（约 22MB）从不释放，鼠符咒被老爹封印后返还时会重新加载一整套，反复循环持续占用显存。现改为置空前先释放旧帧纹理；同时 loadIdleFrames\(\) 发现帧数组含无效项时，先释放残留帧再重新加载，避免一直复用坏数组。不涉及任何玩法数值。

- **补丁版本**：`0.1.2`
- **作者**：dhdkfkfkf
- **适用版本**：`1.2.9`
- **下载**：[下载](https://raw.githubusercontent.com/ModinMobileSTS/SlaytheAmethystPlayerModCatalogue/main/mods/fuZhouMod/%E5%9C%A3%E4%B8%BB%E8%B4%B4%E5%9B%BE%E6%B3%84%E6%BC%8F%E4%BF%AE%E5%A4%8D-dhdkfkfkf/amethyst.ai.patch.fuzhoumod.patch-1794507323585-b2a6a9e3.jar)

---

## gianthead

### 三生万物打出崩溃修复

修复 bigheadmod 卡牌「三生万物」\(gianthead:Triad\_Creates\_All\) 打出时因 CardLibrary\.getCopy 返回 null 导致的 NullPointerException：改为直接复制牌堆中的实体卡牌（makeStatEquivalentCopy），兼容未在卡牌库注册的第三方卡牌（如 Downfall 遗物宝石枪生成的 guardian:GemstoneGunCard）。

- **补丁版本**：`0.1.0`
- **作者**：八云蓝
- **适用版本**：`0.1.1`
- **下载**：[下载](https://raw.githubusercontent.com/ModinMobileSTS/SlaytheAmethystPlayerModCatalogue/main/mods/gianthead/%E4%B8%89%E7%94%9F%E4%B8%87%E7%89%A9%E6%89%93%E5%87%BA%E5%B4%A9%E6%BA%83%E4%BF%AE%E5%A4%8D-%E5%85%AB%E4%BA%91%E8%93%9D/amethyst.ai.patch.gianthead.patch-1797904409767-15b3e322.jar)

---

## hextechrunes

### 海克斯崩坠模式兼容

修复 Downfall（崩坠）Evil Mode 下海克斯强化完全不出现的问题：崩坠模式用 HeartEvent 替代 Neow 事件，原模组只在 NeowEvent 按钮结算时给出第1幕选择、第2\\/3幕依赖地图起始判定，因此三幕都拿不到海克斯。补丁改为在每幕地图起始（未选第一个房间时）统一补触发一次海克斯选择界面，并按幕次\\/档位权重抽取，同时加入“每幕只弹一次”的互斥，避免与原模组自带的触发重复弹出。另外抽卡池改为优先通用\\/本职业海克斯，候选不足 3 个时用其他职业海克斯补足，保证崩坠角色也有完整 3 选 1。

- **补丁版本**：`0.2.1`
- **作者**：八云蓝
- **适用版本**：`0.1.0`
- **下载**：[下载](https://raw.githubusercontent.com/ModinMobileSTS/SlaytheAmethystPlayerModCatalogue/main/mods/hextechrunes/%E6%B5%B7%E5%85%8B%E6%96%AF%E5%B4%A9%E5%9D%A0%E6%A8%A1%E5%BC%8F%E5%85%BC%E5%AE%B9-%E5%85%AB%E4%BA%91%E8%93%9D/amethyst.ai.patch.hextechrunes.patch-1796493078556-a48703fa.jar)

---

## hubris

### 香料成瘾重做

重做香料：首次获得最大生命\-12，仅每回合\+1能量；此后每层按轮换在战斗开始给效果——1力1敏（\-6最大生命）→3临时生命\+1金属化（\-8）→1再生（\-8）循环叠加。首次触底（代价扣到21）是唯一一次免费层数；触底后普通途径不再出现香料，只能靠篝火用药水制作（必须付清最大生命代价，否则按钮不可用）。每场战斗胜利后提升最大生命：普通\+2、精英/Boss\+4。触底后最大生命≤30时，每场战斗开始加入1张固有、保留的死灵诅咒；最大生命&gt;30时移除，再降到≤30会重新出现。篝火制作为额外行动、不消耗篝火行动，药水越稀有额外获得随机遗物概率越高（20%/40%/70%）。同时保证香料只保留一件、读档不重复获得层数。

- **补丁版本**：`0.6.0`
- **作者**：yanx
- **适用版本**：`0.25.1`
- **下载**：[下载](https://raw.githubusercontent.com/ModinMobileSTS/SlaytheAmethystPlayerModCatalogue/main/mods/hubris/%E9%A6%99%E6%96%99%E6%88%90%E7%98%BE%E9%87%8D%E5%81%9A-yanx/amethyst.ai.patch.hubris.patch-1795067061143-aa9a5c12.jar)

---

## intentgraph

### 意图状态机选牌屏蔽

按规则控制 Intent Graph 意图状态机的显示：未选中卡牌时鼠标悬停敌人才显示；卡牌处于选中、拖拽、瞄准或打出状态时悬停敌人不显示；另外一次悬停必须是从未选牌状态重新移入敌人，指针停在敌人身上（如触屏丢牌后指针残留）不会自动弹出状态机。

- **补丁版本**：`1.1.0`
- **作者**：溯夢
- **适用版本**：`1.1.15`
- **下载**：[下载](https://raw.githubusercontent.com/ModinMobileSTS/SlaytheAmethystPlayerModCatalogue/main/mods/intentgraph/%E6%84%8F%E5%9B%BE%E7%8A%B6%E6%80%81%E6%9C%BA%E9%80%89%E7%89%8C%E5%B1%8F%E8%94%BD-%E6%BA%AF%E5%A4%A2/amethyst.ai.patch.intentgraph.patch-1795861516797-ad3ecd81.jar)

### 未收录怪物意图自动推导

问题：Intent Graph 只对 intents JSON 收录的怪物显示意图图（含 mod 怪物），未收录的怪物悬停时没有任何信息。改动：①父模组因缺少该怪物数据而提前返回时，由补丁在同样位置按同样的面板样式绘制“自动推导”图；②每回合采样怪物的 nextMove/意图/伤害，学习状态与“当前行动→下一步”的转移次数，同种怪物跨战斗共享样本；③面板显示最近行动链（带箭头）、当前意图（含伤害与多段次数）与下一步可能分支（实测百分比），无数据时显示未知占位与观察提示；④面板宽度按标题与提示文字自适应；⑤mod 通过 @SpireEnum 添加的自定义意图按名称/关键字回退到原版图标，避免父模组的枚举 switch 越界。

- **补丁版本**：`0.1.1`
- **作者**：yanx
- **适用版本**：`1.1.15`
- **下载**：[下载](https://raw.githubusercontent.com/ModinMobileSTS/SlaytheAmethystPlayerModCatalogue/main/mods/intentgraph/%E6%9C%AA%E6%94%B6%E5%BD%95%E6%80%AA%E7%89%A9%E6%84%8F%E5%9B%BE%E8%87%AA%E5%8A%A8%E6%8E%A8%E5%AF%BC-yanx/amethyst.ai.patch.intentgraph.patch-1796984294606-2a32d3b8.jar)

---

## invincible\-one

### Bingo UI 溢出修复

调整了 Bingo 的 UI，防止溢出，并调整 Bingo 遗物为左键触发。

- **补丁版本**：`1.1.2`
- **作者**：apricityx
- **适用版本**：`1.2.1`
- **下载**：[下载](https://raw.githubusercontent.com/ModinMobileSTS/SlaytheAmethystPlayerModCatalogue/main/mods/invincible-one/Bingo%20UI%20%E6%BA%A2%E5%87%BA%E4%BF%AE%E5%A4%8D-apricityx/amethyst.ai.patch.invincible-one.patch-1792491621264-07095165.jar)

---

## jesterMod

### JesterMod 简体中文汉化

JesterMod 的简体中文汉化。修正卡牌与遗物文本渲染：小丑专属词条（回收、难以捉摸、掩埋、弹回）不再显示 jestermod: 前缀，可高亮并显示说明；格挡、虚弱、易伤、脆弱、力量、敏捷、消耗、固有、虚无、保留等词条改为官方中文的独立分词写法；「精神分裂」的彩色词按各自颜色显示，不再露出 \[\]、\# 与色值；\[E\] 独立分词，卡牌与「猛男护腕」等遗物正常显示小丑能量图案；「无法打出」改用官方词条名「不能被打出」。

- **补丁版本**：`1.2.0`
- **作者**：水母2号
- **适用版本**：`0.11.0`
- **下载**：[下载](https://raw.githubusercontent.com/ModinMobileSTS/SlaytheAmethystPlayerModCatalogue/main/mods/jesterMod/JesterMod%20%E7%AE%80%E4%BD%93%E4%B8%AD%E6%96%87%E6%B1%89%E5%8C%96-%E6%B0%B4%E6%AF%8D2%E5%8F%B7/amethyst.ai.patch.jestermod.patch-1790501872770-dd223493.jar)

---

## kaguya\_silent

### Kaguya R18差分开关

修复原mod在loadConfig中强制把nsfw写成false且不读取配置的问题：在loadConfig后从独立配置kaguya\_silent\_r18恢复nsfw（默认开启），并在mod设置面板新增「R18差分」开关（带提示标签：检测到/未检测到R18素材），切换后立即持久化并刷新选人动画与营火场景。修复Android上类的CodeSource为空导致素材根目录退回不存在的相对路径的问题（改为从类资源URL定位父mod旁边的KaguyaSilent\_assets）。当素材缺少R18或R18\+猫耳组合目录时，选人动画、战斗/商店/营火立绘与营火场景自动回退到最接近的可用差分。

- **补丁版本**：`0.4.0`
- **作者**：fleur
- **适用版本**：`0.62.0`
- **下载**：[下载](https://raw.githubusercontent.com/ModinMobileSTS/SlaytheAmethystPlayerModCatalogue/main/mods/kaguya_silent/Kaguya%20R18%E5%B7%AE%E5%88%86%E5%BC%80%E5%85%B3-fleur/amethyst.ai.patch.kaguya_silent.patch-1798167746969-3555cf58.jar)

### 开启R18差分开关

原 mod 的 loadConfig\(\) 把 nsfw 强制写成 false，配置文件里的值从不读取，设置面板也没有 R18 开关，导致 R18 差分（选项界面动画、战斗/商店/营火立绘、营火场景）永远无法启用。补丁在 loadConfig 之后按独立配置恢复 nsfw（默认开启），并在 mod 设置面板新增「R18 差分」开关，切换后立即持久化并刷新选人动画与营火场景。

- **补丁版本**：`0.1.0`
- **作者**：missu
- **适用版本**：`0.61.0`
- **下载**：[下载](https://raw.githubusercontent.com/ModinMobileSTS/SlaytheAmethystPlayerModCatalogue/main/mods/kaguya_silent/%E5%BC%80%E5%90%AFR18%E5%B7%AE%E5%88%86%E5%BC%80%E5%85%B3-missu/amethyst.ai.patch.kaguya_silent.patch-1796915557684-9580fb40.jar)

---

## leagueChars

### League Chars 中文本地化补全

补全 League Chars 的简体中文本地化：补齐亚索（12 张）与金克丝（12 张）全部卡牌及多兰法强开局、混乱风暴衍生牌文本；补齐缺失的 10 条能力文本并修正 CriticalStrikeChancePower 错误键名；补全遗物（浪客之道、罪恶快感）、角色（亚索、金克丝）、事件、充能球与药剂文本；修正卡牌残留英文与无尽之刃/能量引爆升级描述；并补注册 8 个中文关键词，使卡牌描述中的关键词正确高亮与显示提示。

- **补丁版本**：`0.1.0`
- **作者**：玄羽
- **适用版本**：`3.0.4`
- **下载**：[下载](https://raw.githubusercontent.com/ModinMobileSTS/SlaytheAmethystPlayerModCatalogue/main/mods/leagueChars/League%20Chars%20%E4%B8%AD%E6%96%87%E6%9C%AC%E5%9C%B0%E5%8C%96%E8%A1%A5%E5%85%A8-%E7%8E%84%E7%BE%BD/amethyst.ai.patch.leaguechars.patch-1798024431433-d0cb2628.jar)

---

## legendarypotions

### 传奇药水中文化

汉化 Legendary Potions 的界面文本并修正提示排版；修复 Loadout 添加女巫遗物时因奖励界面冲突卡死的问题，在该场景下直接发放对应的传奇药水。

- **补丁版本**：`1.0.3`
- **作者**：ice
- **适用版本**：`1.1.0`
- **下载**：[下载](https://raw.githubusercontent.com/ModinMobileSTS/SlaytheAmethystPlayerModCatalogue/main/mods/legendarypotions/%E4%BC%A0%E5%A5%87%E8%8D%AF%E6%B0%B4%E4%B8%AD%E6%96%87%E5%8C%96-ice/amethyst.ai.patch.legendarypotions.patch-1794888408067-a38766b9.jar)

---

## loadout

### Loadout 右上角大按钮

将 Loadout 模组游戏内左侧边缘的竖向标签按钮改为右上角（顶栏图标下方）中等大小方形按钮：替换为更大的方形触控判定框（116 基准像素，可视 96），停靠位置改到右上角、隐藏时滑出屏幕右缘，物品栏仍在左侧展开；用程序生成的圆角方形底图与原有箭头重新绘制按钮（保留循环彩色描边、悬停放大，支持左右键点击）。

- **补丁版本**：`0.1.0`
- **作者**：Nibbles
- **适用版本**：`1.2.4`
- **下载**：[下载](https://raw.githubusercontent.com/ModinMobileSTS/SlaytheAmethystPlayerModCatalogue/main/mods/loadout/Loadout%20%E5%8F%B3%E4%B8%8A%E8%A7%92%E5%A4%A7%E6%8C%89%E9%92%AE-Nibbles/amethyst.ai.patch.loadout.patch-1798823684351-2a85ab00.jar)

### Loadout模组卡牌打补丁修复

修复 Loadout 对 mod 卡牌动态打补丁时异常被吞、日志刷出数千条 Error patching 的问题：前缀接管 CardClassPatcher\.run，构造器/upgrade/头像三步各自容错；upgrade 与 getPortraitImage 改为沿继承链查找（不再只用 getDeclaredMethod）；头像插入改为空值安全；真实异常带堆栈输出并打印每批统计。

- **补丁版本**：`0.1.1`
- **作者**：Yemingxi
- **适用版本**：`1.2.4`
- **下载**：[下载](https://raw.githubusercontent.com/ModinMobileSTS/SlaytheAmethystPlayerModCatalogue/main/mods/loadout/Loadout%E6%A8%A1%E7%BB%84%E5%8D%A1%E7%89%8C%E6%89%93%E8%A1%A5%E4%B8%81%E4%BF%AE%E5%A4%8D-Yemingxi/amethyst.ai.patch.loadout.patch-1796187657936-f4a127cb.jar)

### 能力选择与秒杀功能修复

合并 Loadout 模组的两组修复。一、能力选择界面：在 LoadoutMod\.createStuffLists 之后以及 PowerSelectScreen 构造之前过滤 powersToDisplay，剔除所有非原版（非 com\.megacrit\.cardcrawl\.\*）能力与缺少可用 powerStrings 的能力，避免反射读取 powerStrings 失败导致 NPE/NoSuchField 刷屏与界面卡死。二、秒杀功能：AbstractSelectScreen\.close 后检测被顶掉的战斗奖励界面状态并用原版 CombatRewardScreen\.reopen 恢复，修复点秒杀确认后本关奖励页面消失；TildeKey\.onLoad 后强制关闭秒杀开关并同步界面开关，避免读档后继续秒杀后续怪物；TildeKey\.killAllMonsters 仅在战斗进行中生效，关闭开关时清除队列中尚未执行的 InstantKillAction；MonsterGroup\.haveMonstersEscaped 空列表视为未逃跑，恢复金币与药水奖励。

- **补丁版本**：`0.3.0`
- **作者**：念
- **适用版本**：`1.2.4`
- **下载**：[下载](https://raw.githubusercontent.com/ModinMobileSTS/SlaytheAmethystPlayerModCatalogue/main/mods/loadout/%E8%83%BD%E5%8A%9B%E9%80%89%E6%8B%A9%E4%B8%8E%E7%A7%92%E6%9D%80%E5%8A%9F%E8%83%BD%E4%BF%AE%E5%A4%8D-%E5%BF%B5/amethyst.ai.patch.loadout.patch-1797240473124-1dc5a1a2.jar)

### 能力选择仅显示原版能力（减少因此引起的报错）

修复 Loadout 能力选择界面因反射读取其他模组能力的 powerStrings 静态字段失败（NullPointerException / NoSuchFieldException 成串刷屏、界面卡顿卡死）的问题。两处过滤：1\) 在 LoadoutMod\.createStuffLists 生成能力列表后立即剔除所有非原版（非 com\.megacrit\.cardcrawl\.\*）能力及缺少可用 powerStrings 的能力；2\) 在 PowerSelectScreen 构造前再次清理，覆盖其他模组通过 BaseMod\.addPower 在开局/卡包加载时后注册的能力。最终能力选择界面只列出可正常显示的原版能力。

- **补丁版本**：`0.2.0`
- **作者**：念
- **适用版本**：`1.2.4`
- **下载**：[下载](https://raw.githubusercontent.com/ModinMobileSTS/SlaytheAmethystPlayerModCatalogue/main/mods/loadout/%E8%83%BD%E5%8A%9B%E9%80%89%E6%8B%A9%E4%BB%85%E6%98%BE%E7%A4%BA%E5%8E%9F%E7%89%88%E8%83%BD%E5%8A%9B%EF%BC%88%E5%87%8F%E5%B0%91%E5%9B%A0%E6%AD%A4%E5%BC%95%E8%B5%B7%E7%9A%84%E6%8A%A5%E9%94%99%EF%BC%89-%E5%BF%B5/amethyst.ai.patch.loadout.patch-1797134776667-f7012746.jar)

---

## luo\_longmap

### 长路尖塔 跨模组兼容

让长路尖塔与 ActLikeIt 替代幕（幻想乡 / 圣巢）及崩坠恶人模式共存。1\) 幕判定扩展：ActLikeIt 注册的替代幕按幕序号 1/2/3 套用长路的三幕规则（层数、节点权重、固定宝箱、连续房间设置），替代幕下不再重复加长地图高度与滚动上限。2\) 崩坠恶人模式真正兼容：先确保地图已被崩坠翻转（补丁顺序可能让翻转被跳过），再按翻转后的方向分配房间（旅行起点为普通敌人、BOSS 前一行为篝火、宝箱层按行数镜像分布，连续精英/商店判定改用翻转后的父节点）；同时把「幕末行」判定改为翻转后的 y，使 BOSS 图标可以正常点击、存档路线复原正确。全部用非初始化式可选反射实现，未安装对应 mod 时行为与原来一致。

- **补丁版本**：`2.0.1`
- **作者**：aaa厂长滑稽
- **适用版本**：`1.0.0`
- **下载**：[下载](https://raw.githubusercontent.com/ModinMobileSTS/SlaytheAmethystPlayerModCatalogue/main/mods/luo_longmap/%E9%95%BF%E8%B7%AF%E5%B0%96%E5%A1%94%20%E8%B7%A8%E6%A8%A1%E7%BB%84%E5%85%BC%E5%AE%B9-aaa%E5%8E%82%E9%95%BF%E6%BB%91%E7%A8%BD/amethyst.ai.patch.luo_longmap.patch-1798167621503-5f02042b.jar)

---

## minigames

### Spire Arcade 中文翻译

为 Spire Arcade（minigames）模组新增简体中文本地化：新增 zhs 的 eventStrings\.json 与 uiStrings\.json 全部翻译，并通过补丁让模组在中文语言环境下读取 zhs 字符串文件。

- **补丁版本**：`0.1.0`
- **作者**：csc001
- **适用版本**：`1.0.0`
- **下载**：[下载](https://raw.githubusercontent.com/ModinMobileSTS/SlaytheAmethystPlayerModCatalogue/main/mods/minigames/Spire%20Arcade%20%E4%B8%AD%E6%96%87%E7%BF%BB%E8%AF%91-csc001/amethyst.ai.patch.minigames.patch-1797646765876-e2fd89d1.jar)

---

## mintskinlewdthespire

### 修复局内角色模型不显示

修复开启“启用角色模型”后对局中仍显示原版角色模型的问题。① Together in Spire 内置的 Skindex 皮肤系统会在进入对局后自动套用每个角色的默认 Base 皮肤（骨架正是原版 images/characters/\*/idle/skeleton\.\*），把 mint 皮肤 mod 加载好的皮肤骨架换回原版；补丁每帧检查玩家骨架，发现被换回原版（Spine 3\.4\.02）就重新加载 mint 皮肤骨架，玩家主动选择的其它 Skindex 皮肤不受影响。② mint 皮肤 mod 在 BaseMod PostInitialize 才读取开关，而四个角色早已在 CardCrawlGame\.create\(\) 的 CharacterManager 中构造完毕；补丁在 create\(\) 开头预读同一份 SpireConfig 开关。

- **补丁版本**：`0.4.2`
- **作者**：Loonababy♡
- **适用版本**：`0.4.5`
- **下载**：[下载](https://raw.githubusercontent.com/ModinMobileSTS/SlaytheAmethystPlayerModCatalogue/main/mods/mintskinlewdthespire/%E4%BF%AE%E5%A4%8D%E5%B1%80%E5%86%85%E8%A7%92%E8%89%B2%E6%A8%A1%E5%9E%8B%E4%B8%8D%E6%98%BE%E7%A4%BA-Loonababy%E2%99%A1/amethyst.ai.patch.mintskinlewdthespire.patch-1797256148099-d9bf0e76.jar)

### 涅奥与角色模型开关

为 mint尖塔瑟瑟皮肤mod 增加可选开关：①涅奥美化开关（默认开启）；②战士/猎人/机器人/观者四个职业的模型开关（默认开启，需配合原 mod 的「启用角色模型」总开关使用）。关闭某个职业后，该职业的 mint 模型不再替换，可正常使用其他皮肤 mod。（关闭某个职业后，需要退出重新启动）

- **补丁版本**：`0.2.0`
- **作者**：bierqizhi
- **适用版本**：`0.4.5`
- **下载**：[下载](https://raw.githubusercontent.com/ModinMobileSTS/SlaytheAmethystPlayerModCatalogue/main/mods/mintskinlewdthespire/%E6%B6%85%E5%A5%A5%E4%B8%8E%E8%A7%92%E8%89%B2%E6%A8%A1%E5%9E%8B%E5%BC%80%E5%85%B3-bierqizhi/amethyst.ai.patch.mintskinlewdthespire.patch-1797887803478-fedae711.jar)

---

## modkatya

### 关闭所有公孙少mod卡面遮挡物

关闭卡图的舞龙小狮子

- **补丁版本**：`0.1.0`
- **作者**：ice
- **适用版本**：`1.0.1`
- **下载**：[下载](https://raw.githubusercontent.com/ModinMobileSTS/SlaytheAmethystPlayerModCatalogue/main/mods/modkatya/%E5%85%B3%E9%97%AD%E6%89%80%E6%9C%89%E5%85%AC%E5%AD%99%E5%B0%91mod%E5%8D%A1%E9%9D%A2%E9%81%AE%E6%8C%A1%E7%89%A9-ice/amethyst.ai.patch.modkatya.patch-1797144722084-a5f16828.jar)

---

## morerelics

### More Relics 简体中文汉化

修复中文说明显示不完整的问题：中文渲染按空格切词，词首为 \[ 的片段会被整段丢弃，因此锡手镯、鸟类标本、纯洁印记、辅助轮中的 \[E\] 能量符号会让“获得”之后的文字全部消失，现改为“\#b1 点能量”；同时修正位移斗篷 \#y 颜色标记位置（此前会显示成字面 \#y 格挡）、折线图百分号重复、营火改为休息处。仍仅在选择简体中文时生效。

- **补丁版本**：`1.0.2`
- **作者**：lution
- **适用版本**：`1.0.1`
- **下载**：[下载](https://raw.githubusercontent.com/ModinMobileSTS/SlaytheAmethystPlayerModCatalogue/main/mods/morerelics/More%20Relics%20%E7%AE%80%E4%BD%93%E4%B8%AD%E6%96%87%E6%B1%89%E5%8C%96-lution/amethyst.ai.patch.morerelics.patch-1794148218902-9e5804b6.jar)

---

## natsu

### 纳苏：未被遗忘者中文

汉化卡牌、角色、遗物、力量与机制关键词；简体中文选人界面和百科大全中的角色

- **补丁版本**：`0.4.6`
- **作者**：ice
- **适用版本**：`0.2.8`
- **下载**：[下载](https://raw.githubusercontent.com/ModinMobileSTS/SlaytheAmethystPlayerModCatalogue/main/mods/natsu/%E7%BA%B3%E8%8B%8F%EF%BC%9A%E6%9C%AA%E8%A2%AB%E9%81%97%E5%BF%98%E8%80%85%E4%B8%AD%E6%96%87-ice/amethyst.ai.patch.natsu.patch-1794898105193-90fcde20.jar)

---

## ninja

### 欧内死手特效

给蕾忍mod 的「我夺取心脏」加专属斩杀演出：前冲、破空音效与震屏、暗红速度线、红色拖影，敌人死亡瞬间炸开血滴并在地面留下按模型体积等比放大的静态血迹；同时补齐补丁元数据（mts\_version、credits），修正社区一键上传时报 Missing metadata fields 的问题。

- **补丁版本**：`1.0.2`
- **作者**：145141
- **适用版本**：`1.7.1`
- **下载**：[下载](https://raw.githubusercontent.com/ModinMobileSTS/SlaytheAmethystPlayerModCatalogue/main/mods/ninja/%E6%AC%A7%E5%86%85%E6%AD%BB%E6%89%8B%E7%89%B9%E6%95%88-145141/amethyst.ai.patch.ninja.patch-1793708455455-c63a5506.jar)

---

## omnipotence

### 全能模组中文翻译补丁

将 Omnipotence 模组的卡牌名称与描述汉化为简体中文（卡牌&quot;全能&quot;：本场战斗升级所有牌、战斗中创建卡牌时升级该牌）。修复先前汉化不生效：改为在父模组加载字符串后强制注入中文，无论游戏语言设置如何都显示中文。

- **补丁版本**：`1.3.0`
- **作者**：枫陵
- **适用版本**：`1.0.0`
- **下载**：[下载](https://raw.githubusercontent.com/ModinMobileSTS/SlaytheAmethystPlayerModCatalogue/main/mods/omnipotence/%E5%85%A8%E8%83%BD%E6%A8%A1%E7%BB%84%E4%B8%AD%E6%96%87%E7%BF%BB%E8%AF%91%E8%A1%A5%E4%B8%81-%E6%9E%AB%E9%99%B5/amethyst.ai.patch.omnipotence.patch-1793525606054-68d0882b.jar)

---

## orison

### 手牌刻印悬浮说明

手牌刻印悬浮说明（Orison Quicklook）

为 Orison 刻印模组补充的纯显示向补丁：不用打开牌组查看卡牌，战斗中就能读到刻印效果。



功能

\- 战斗中悬停（触屏为点按/按住）手牌，卡牌旁出现刻印说明面板（名称 \+ 图标 \+ 完整效果 \+ 剩余次数）

\- 数值取自当前实例，配合「四月礼赞」翻倍、自定义配置数值均正确显示

\- 一张牌有多个刻印时逐条堆叠；某条刻印数据异常只跳过该条，不影响其余显示

\- 左侧空间不足时自动改到右侧，并自动避开屏幕边缘，不会压住右侧的原版关键词提示



不变的部分

\- 牌组、单卡大图、选牌、卡牌奖励界面仍使用原版提示；其他模组为该牌添加的提示照常显示

\- 不修改刻印数值、掉落、事件等任何玩法逻辑



其他

\- 面板布局有缓存，仅在悬停卡牌或刻印变化时重新计算，对帧率几乎无影响



依赖：Orison（刻印模组，已适配 4\.0\.0）、BaseMod、StSLib

- **补丁版本**：`1.2.1`
- **作者**：KSM大王
- **适用版本**：`4.0.0`
- **下载**：[下载](https://raw.githubusercontent.com/ModinMobileSTS/SlaytheAmethystPlayerModCatalogue/main/mods/orison/%E6%89%8B%E7%89%8C%E5%88%BB%E5%8D%B0%E6%82%AC%E6%B5%AE%E8%AF%B4%E6%98%8E-KSM%E5%A4%A7%E7%8E%8B/amethyst.ai.patch.orison.patch-1798172216017-ee8f661d.jar)

---

## ottoMod

### otto弱牌数值加强

加强ottoMod中偏弱的推轮、怒气、能力与高费牌。推轮/高费：国玉的战争3费且推轮14次，全力冲刺每点能量推轮翻倍，召唤彩字推轮4次，冲刺衍生物推轮2次（无限冲刺随之增强），冰即是刀3费13格挡，就打铸币2费，Kon 3费\(升级2费\)，白银低分狗与吉吉国外卖员降费。怒气：不是急眼了怒气6→9层、炼化2→4层、试图把我激怒4→6层、四字真言5层、开大4层、大石碎胸口额外怒气5且下回合格挡16、理性复盘每层6格挡可重复4次、脑门纹急每次获得怒气推轮3次、哇袄！改为3倍怒气生命损失，并把写死的怒气数值同步到卡面文字。另：睡眠棍哥回复12、稳健棍伤害6。

- **补丁版本**：`1.1.0`
- **作者**：lution
- **适用版本**：`0.0.1-beta`
- **下载**：[下载](https://raw.githubusercontent.com/ModinMobileSTS/SlaytheAmethystPlayerModCatalogue/main/mods/ottoMod/otto%E5%BC%B1%E7%89%8C%E6%95%B0%E5%80%BC%E5%8A%A0%E5%BC%BA-lution/amethyst.ai.patch.ottomod.patch-1794507950016-5c7e920a.jar)

### 德州之夜加强

加强ottoMod稀有技能牌德州之夜：获得金币由25（升级30）提高到75（升级120），并把卡面&quot;首次抽到时保留一回合&quot;的描述改为与实现一致的&quot;保留&quot;；升级后同步写入新数值与新描述。

- **补丁版本**：`1.0.0`
- **作者**：lution
- **适用版本**：`0.0.1-beta`
- **下载**：[下载](https://raw.githubusercontent.com/ModinMobileSTS/SlaytheAmethystPlayerModCatalogue/main/mods/ottoMod/%E5%BE%B7%E5%B7%9E%E4%B9%8B%E5%A4%9C%E5%8A%A0%E5%BC%BA-lution/amethyst.ai.patch.ottomod.patch-1796368677670-a0942ba9.jar)

---

## payToFire

### 付费火堆营火选项修复

修复付费火堆在触摸确认流程下营火选项失效、以及递增计费与实际扣费不一致的问题。1\) 选项失效：启动器触摸二次确认兼容层把营火选项的 useOption 推迟到确认按钮，而 BaseMod 的营火后处理回调仍在首次点击时触发，模组随即禁用全部选项并熄灭火焰，使待确认状态被取消、休息/锻造等效果从未执行。2\) 计费：模组的次数在点击点火时就自增（此时尚未扣钱），使用休息/锻造时又自增一次，导致首次点火显示 15 却扣 50、每轮涨价两步、界面价格与金币检查都落后于实际扣费。现改为次数只在一次点火真正付款完成后 \+1，并立即刷新点火选项的显示价格与可用状态，使显示价格、金币检查与实际扣费一致。

- **补丁版本**：`0.2.0`
- **作者**：lution
- **适用版本**：`0.1.7`
- **下载**：[下载](https://raw.githubusercontent.com/ModinMobileSTS/SlaytheAmethystPlayerModCatalogue/main/mods/payToFire/%E4%BB%98%E8%B4%B9%E7%81%AB%E5%A0%86%E8%90%A5%E7%81%AB%E9%80%89%E9%A1%B9%E4%BF%AE%E5%A4%8D-lution/amethyst.ai.patch.paytofire.patch-1793977101105-dd2db156.jar)

---

## pinacolada\-fabricate

### 自制角色管理器

为 Fabricate 增加“自制角色”功能：主菜单自定义面板新增“自制角色”管理界面（也可用控制台命令 customchar 管理），可新建/改名/删除最多 4 个自制角色并保存到 custom/characters/custom\_characters\.json；重启后每个自制角色以独立卡色（对应 LibraryType 与玩家职业）注册到选人界面，接入模组自带的属性、初始卡组与遗物、卡池、升阶能力与外观皮肤编辑器；内置该卡色的“打击/防御”两张普通卡（其余卡牌由自定义卡牌编辑器制作），核心套装价值上限 60，并对空卡池做兜底避免报错。

- **补丁版本**：`0.4.0`
- **作者**：T3Getty
- **适用版本**：`4.3.2`
- **下载**：[下载](https://raw.githubusercontent.com/ModinMobileSTS/SlaytheAmethystPlayerModCatalogue/main/mods/pinacolada-fabricate/%E8%87%AA%E5%88%B6%E8%A7%92%E8%89%B2%E7%AE%A1%E7%90%86%E5%99%A8-T3Getty/amethyst.ai.patch.pinacolada-fabricate.patch-1797930340869-3136f9e4.jar)

---

## rankupcard

### Starter Rank Up Relic

修复了仅为原版角色，自动添加三合遗物模组的bug

现在所有其他mod角色也会自动装备该遗物

- **补丁版本**：`1.3.0`
- **作者**：yanx
- **适用版本**：`1.0.0`
- **下载**：[下载](https://raw.githubusercontent.com/ModinMobileSTS/SlaytheAmethystPlayerModCatalogue/main/mods/rankupcard/Starter%20Rank%20Up%20Relic-yanx/amethyst.ai.patch.rankupcard.patch-1793234089739-d7b6579d.jar)

---

## shadowpriest

### 暗影牧师中文化

为「Xal&\#x27;atath, the Shadow Priest」提供简体中文文本：卡牌、遗物、角色、关键词、能力提示与疯狂条，在游戏语言为简体中文时生效。

- **补丁版本**：`1.0.1`
- **作者**：Judas
- **适用版本**：`1.0.1`
- **下载**：[下载](https://raw.githubusercontent.com/ModinMobileSTS/SlaytheAmethystPlayerModCatalogue/main/mods/shadowpriest/%E6%9A%97%E5%BD%B1%E7%89%A7%E5%B8%88%E4%B8%AD%E6%96%87%E5%8C%96-Judas/amethyst.ai.patch.shadowpriest.patch-1794586649482-a73f46c9.jar)

### 汉化补丁修复

修复影牧师卡牌图鉴中查看升级版/重新打开单卡查看时闪退。根因：单卡大图来自 MOD 共享缓存的纹理，原版 SingleCardViewPopup\.close\(\) 会释放它，之后再次渲染同一张卡抛出 Texture has been disposed。补丁在 close\(\) 时对影牧师卡牌保留该大图（用类名前缀判断，避免依赖父 MOD 类），并拦截对影牧师卡牌纹理的其它释放；绘制前若发现纹理已被释放则跳过该次切换，避免再次整局闪退并写入诊断日志。其它卡牌行为不变。

- **补丁版本**：`0.5.2`
- **作者**：Judas
- **适用版本**：`1.0.1`
- **下载**：[下载](https://raw.githubusercontent.com/ModinMobileSTS/SlaytheAmethystPlayerModCatalogue/main/mods/shadowpriest/%E6%B1%89%E5%8C%96%E8%A1%A5%E4%B8%81%E4%BF%AE%E5%A4%8D-Judas/amethyst.ai.patch.shadowpriest.patch-1794635702544-2349ddac.jar)

---

## shadowverse\_maps

### 影之诗锁30帧

只把游戏帧率上限锁到 30 FPS；不改贴图、不改分辨率、不改特效。

- **补丁版本**：`0.12.0`
- **作者**：oooo
- **适用版本**：`0.1.4`
- **下载**：[下载](https://raw.githubusercontent.com/ModinMobileSTS/SlaytheAmethystPlayerModCatalogue/main/mods/shadowverse_maps/%E5%BD%B1%E4%B9%8B%E8%AF%97%E9%94%8130%E5%B8%A7-oooo/amethyst.ai.patch.shadowverse_maps.patch-1795415962905-85af01d2.jar)

---

## shadowversemod

### Shadowverse 简体中文本地化

Shadowverse Mod 仅提供英文/日文文本，中文环境下全部回退为英文。本补丁内嵌完整简体中文文本（440 张卡牌、77 条能力、5 件遗物、角色与界面文本、14 条关键词），在 BaseMod 字符串/关键词订阅阶段覆盖加载，并把三处硬编码的英文选牌提示改为中文（配合原版「选择一张牌来」前缀）；日语环境保持原样。

- **补丁版本**：`0.1.2`
- **作者**：玄羽
- **适用版本**：`0.9.1`
- **下载**：[下载](https://raw.githubusercontent.com/ModinMobileSTS/SlaytheAmethystPlayerModCatalogue/main/mods/shadowversemod/Shadowverse%20%E7%AE%80%E4%BD%93%E4%B8%AD%E6%96%87%E6%9C%AC%E5%9C%B0%E5%8C%96-%E7%8E%84%E7%BE%BD/amethyst.ai.patch.shadowversemod.patch-1798634401420-bf6b8d30.jar)

---

## simplemap

### Simple Map 崩坠地图适配

修复 Simple Map 与崩坠（Downfall）反派模式翻图地图不兼容。开启地图收缩且崩坠处于反派模式时，在 generateMap / generateSpecialMap 完成后按收缩网格重排节点并把进度轴镜像（起始行在左、Boss 侧在右），直接写入绝对偏移以抹掉崩坠给节点叠加的 400\*scale 平移，并重建全部连线的几何；同时固定 Boss 图标与点击框到收缩布局的 Boss 位置，绕过崩坠与父模组在 renderBossIcon、Hitbox\.move 上的改写顺序冲突，避免图标画到屏幕外或点不到 Boss。

- **补丁版本**：`0.1.0`
- **作者**：apricityx
- **适用版本**：`0.0.6`
- **下载**：[下载](https://raw.githubusercontent.com/ModinMobileSTS/SlaytheAmethystPlayerModCatalogue/main/mods/simplemap/Simple%20Map%20%E5%B4%A9%E5%9D%A0%E5%9C%B0%E5%9B%BE%E9%80%82%E9%85%8D-apricityx/amethyst.ai.patch.simplemap.patch-1794147939680-fdaa0bbe.jar)

### 横版地图图标与连线优化

解决 Simple Map 横版（缩小）地图上房间图标过大、连线过细难以判断连通性的问题：按房间间距自适应缩小房间图标并弱化大小脉冲；在开启“直线路径”时用明显加粗的高亮连线绘制房间之间的连接（普通连接浅灰、当前可前往亮蓝、已走过灰蓝）；为精英（红）、火堆（橙）、宝箱（金）、事件（紫）、商店（青绿）房间图标加上区分色，未连通房间自动压暗。

- **补丁版本**：`0.2.0`
- **作者**：念
- **适用版本**：`0.0.6`
- **下载**：[下载](https://raw.githubusercontent.com/ModinMobileSTS/SlaytheAmethystPlayerModCatalogue/main/mods/simplemap/%E6%A8%AA%E7%89%88%E5%9C%B0%E5%9B%BE%E5%9B%BE%E6%A0%87%E4%B8%8E%E8%BF%9E%E7%BA%BF%E4%BC%98%E5%8C%96-%E5%BF%B5/amethyst.ai.patch.simplemap.patch-1797241236438-5b77f1d0.jar)

### 横版地图紫音兼容

修复 Simple Map 横版地图与紫音模组地图界面的冲突：重算紫音连线所需的坐标/长度/角度并在打开地图时再校正，节点连线恢复正常；横版模式下把紫音的上窄下宽透视投影换成与矩形横版布局一致的平投影，避免最下方节点跑出屏幕，并让 Boss 连线指向右端 Boss 图标；在横版 Boss 位置补绘 Boss 图标，并在原版点击判定前对齐判定区与悬停状态，使 Boss 可悬停可点击。

- **补丁版本**：`1.2.0`
- **作者**：Yemingxi
- **适用版本**：`0.0.6`
- **下载**：[下载](https://raw.githubusercontent.com/ModinMobileSTS/SlaytheAmethystPlayerModCatalogue/main/mods/simplemap/%E6%A8%AA%E7%89%88%E5%9C%B0%E5%9B%BE%E7%B4%AB%E9%9F%B3%E5%85%BC%E5%AE%B9-Yemingxi/amethyst.ai.patch.simplemap.patch-1795885421497-720a8c5d.jar)

---

## skulmod

### 小骨中文补丁

补全 Skul 模组的简体中文内容，修正卡牌动态增强说明，并汉化小骨介绍与其设置面板的徽章提示。

- **补丁版本**：`1.0.5`
- **作者**：ice
- **适用版本**：`2.2.1`
- **下载**：[下载](https://raw.githubusercontent.com/ModinMobileSTS/SlaytheAmethystPlayerModCatalogue/main/mods/skulmod/%E5%B0%8F%E9%AA%A8%E4%B8%AD%E6%96%87%E8%A1%A5%E4%B8%81-ice/amethyst.ai.patch.skulmod.patch-1795016207747-aabb8a1a.jar)

---

## slaytheperktree

### 技能树移动端适配

修复 Slay the Perk Tree 技能树界面在移动端无法平移、也无法退出的问题：单指拖动平移视图，点击天赋购买，新增「点击：移除」模式用于移除一级，右上角新增「关闭」按钮并支持返回键关闭，底部操作提示改为触屏说明。界面左上角另加「加成：开启/暂停」开关（状态会保存），暂停后该模组的初始生命/金币/药水、战斗开始能力与额外卡牌奖励、金币加成、击杀回血、额外遗物选项均暂不生效，经验与技能点仍照常获得。

- **补丁版本**：`1.0.0`
- **作者**：lution
- **适用版本**：`1.2.2`
- **下载**：[下载](https://raw.githubusercontent.com/ModinMobileSTS/SlaytheAmethystPlayerModCatalogue/main/mods/slaytheperktree/%E6%8A%80%E8%83%BD%E6%A0%91%E7%A7%BB%E5%8A%A8%E7%AB%AF%E9%80%82%E9%85%8D-lution/amethyst.ai.patch.slaytheperktree.patch-1794360197161-0042d6ca.jar)

### 添加主菜单技能树入口和左键拖动

主菜单添加技能树入口并新增左键按住拖动平移技能树视图

- **补丁版本**：`2.1.0`
- **作者**：apricityx
- **适用版本**：`1.2.2`
- **下载**：[下载](https://raw.githubusercontent.com/ModinMobileSTS/SlaytheAmethystPlayerModCatalogue/main/mods/slaytheperktree/%E6%B7%BB%E5%8A%A0%E4%B8%BB%E8%8F%9C%E5%8D%95%E6%8A%80%E8%83%BD%E6%A0%91%E5%85%A5%E5%8F%A3%E5%92%8C%E5%B7%A6%E9%94%AE%E6%8B%96%E5%8A%A8-apricityx/amethyst.ai.patch.slaytheperktree.patch-1792835635529-438a3205.jar)

---

## spicyShops

### Spicy Shops 词缀与折扣遗物出现率提升

提高 Spicy Shops 商店里带词缀卡牌、带词缀药水、附带诅咒遗物与不可辨识遗物的出现概率与数量上限：词缀卡牌每店由 1\-4 张提高到 2\-5 张；带词缀药水每瓶概率由 25% 提高到 50% 并保底至少 1 瓶（最多 4 瓶全带）；附带诅咒与不可辨识的遗物每店上限由 1 个提高到 2 个，出现概率由 33% 提高到约 66%。同时修正一店里出现多个不可辨识遗物时提示文本只能还原一个的问题。

- **补丁版本**：`0.1.0`
- **作者**：lution
- **适用版本**：`1.2.4`
- **下载**：[下载](https://raw.githubusercontent.com/ModinMobileSTS/SlaytheAmethystPlayerModCatalogue/main/mods/spicyShops/Spicy%20Shops%20%E8%AF%8D%E7%BC%80%E4%B8%8E%E6%8A%98%E6%89%A3%E9%81%97%E7%89%A9%E5%87%BA%E7%8E%B0%E7%8E%87%E6%8F%90%E5%8D%87-lution/amethyst.ai.patch.spicyshops.patch-1797825824063-ac6ead9c.jar)

### Spicy Shops 遗物折扣与栏位调整

调整 Spicy Shops 的遗物折扣、卡牌词缀与药水价格：诅咒遗物价格为原价 5%、不可辨识遗物 20%、药水栏位遗物改为购买时获得一个药水栏位且由减 200 改为加价 100（含提示文本）；词缀“保留/固有/再洗入”改为原价、“废品”免费、“魔术数字”为 0\.75 倍且升级会降低魔术数字时免费；为“格挡”“伤害”“魔术数字”“费用 \+1”这些原本没有说明的词缀补上卡牌描述文本；浓缩药水 1\.2 倍、充裕药水 1\.5 倍，并保留原版 ±5% 的随机价格浮动。

- **补丁版本**：`0.2.1`
- **作者**：lution
- **适用版本**：`1.2.4`
- **下载**：[下载](https://raw.githubusercontent.com/ModinMobileSTS/SlaytheAmethystPlayerModCatalogue/main/mods/spicyShops/Spicy%20Shops%20%E9%81%97%E7%89%A9%E6%8A%98%E6%89%A3%E4%B8%8E%E6%A0%8F%E4%BD%8D%E8%B0%83%E6%95%B4-lution/amethyst.ai.patch.spicyshops.patch-1796409039731-9babf10c.jar)

---

## spire\-pilot

### 尖塔领航 · 安卓兼容修复

修复 Spire Pilot 在 Android 上的可用性问题：1\) 启动早期把 user\.home 指向不可写目录（Android 上为 null 或 &quot;/&quot;）时，重定向到可写目录，让 solver\.log 与 settings\.txt 能真正落盘；2\) postInitialize 后若 HUD 面板处于隐藏状态则强制置为可见；3\) 战斗内若父 Mod 面板没能显示（渲染异常或相位门拦截），在屏幕右侧画一个兜底条，显示 fail/gate/mode 诊断与失败原因，并提供「计算」「自动出牌」「关掉」按钮。父 Mod 面板正常时兜底条不显示。

- **补丁版本**：`0.1.0`
- **作者**：Znnp\.m
- **适用版本**：`2.0.7`
- **下载**：[下载](https://raw.githubusercontent.com/ModinMobileSTS/SlaytheAmethystPlayerModCatalogue/main/mods/spire-pilot/%E5%B0%96%E5%A1%94%E9%A2%86%E8%88%AA%20%C2%B7%20%E5%AE%89%E5%8D%93%E5%85%BC%E5%AE%B9%E4%BF%AE%E5%A4%8D-Znnp.m/amethyst.ai.patch.spire-pilot.patch-1797383929748-0914258b.jar)

---

## spireTogether

### Skindex全皮肤解锁

解锁 Skindex 皮肤系统中全部角色皮肤：模组加载时打开 Skindex 自带的 SkindexDev\.unlockAll 开关，并在 OwnableItem\.canUse 处对所有角色皮肤直接返回已解锁。效果为角色与皮肤自定义界面不再显示 LOCKED、可直接设为默认皮肤，Neow 衣柜左右箭头可轮换出全部皮肤。仅运行时放行，不写入玩家解锁存档。

- **补丁版本**：`1.0.0`
- **作者**：apricityx
- **适用版本**：`6.4.20`
- **下载**：[下载](https://raw.githubusercontent.com/ModinMobileSTS/SlaytheAmethystPlayerModCatalogue/main/mods/spireTogether/Skindex%E5%85%A8%E7%9A%AE%E8%82%A4%E8%A7%A3%E9%94%81-apricityx/amethyst.ai.patch.spiretogether.patch-1794016797685-8cfa4e44.jar)

### 阵亡观战与聊天栏自动隐藏

解决两个联机体验问题。①阵亡后画面变黑白、看不清战斗：主机自定义设置里新增「阵亡后观战」（默认开）与「阵亡黑白滤镜」（默认关）选项，开启观战后恢复显示怪物意图图标、意图伤害数值与攻击特效、第一层战斗背景、自身手牌、顶部生命值与战斗面板（结束回合按钮仍隐藏、不可操作），关闭滤镜后画面不再灰度化。②左下角聊天栏常驻挡视野且无法关闭：聊天框新增关闭按钮，收到聊天消息时自动显示约 6 秒后自动隐藏，聊天输入 20 秒无输入自动关闭，并把原「Press TAB to open chat」常驻提示条换成小巧的「聊天」按钮（点击打开聊天，手机端自动弹出键盘）。

- **补丁版本**：`1.1.0`
- **作者**：咸鱼哥
- **适用版本**：`6.4.20`
- **下载**：[下载](https://raw.githubusercontent.com/ModinMobileSTS/SlaytheAmethystPlayerModCatalogue/main/mods/spireTogether/%E9%98%B5%E4%BA%A1%E8%A7%82%E6%88%98%E4%B8%8E%E8%81%8A%E5%A4%A9%E6%A0%8F%E8%87%AA%E5%8A%A8%E9%9A%90%E8%97%8F-%E5%92%B8%E9%B1%BC%E5%93%A5/amethyst.ai.patch.spiretogether.patch-1796383477150-90d11437.jar)

---

## spiresurvivors

### 移动摇杆控制

为移动端做了个临时摇杆

：可能会弃用：

- **补丁版本**：`0.2.2`
- **作者**：yanx
- **适用版本**：`0.4.0`
- **下载**：[下载](https://raw.githubusercontent.com/ModinMobileSTS/SlaytheAmethystPlayerModCatalogue/main/mods/spiresurvivors/%E7%A7%BB%E5%8A%A8%E6%91%87%E6%9D%86%E6%8E%A7%E5%88%B6-yanx/amethyst.ai.patch.spiresurvivors.patch-1798817898030-a3461688.jar)

---

## sts\-metrics

### 紫音模组兼容

修复了紫音模组不显示抓取率的问题。

- **补丁版本**：`1.2.0`
- **作者**：apricityx
- **适用版本**：`0.1.3`
- **下载**：[下载](https://raw.githubusercontent.com/ModinMobileSTS/SlaytheAmethystPlayerModCatalogue/main/mods/sts-metrics/%E7%B4%AB%E9%9F%B3%E6%A8%A1%E7%BB%84%E5%85%BC%E5%AE%B9-apricityx/amethyst.ai.patch.sts-metrics.patch-1792774005194-72779d35.jar)

---

## stscustomrelics

### 自定义遗物中文本地化

为 Custom Relics Mod 的 5 个遗物补充简体中文文本：游戏语言为简体中文时，在父模组注册英文文本后追加中文名称、风味文本与描述，并覆盖 5 个遗物硬编码返回英文的 getUpdatedDescription，使遗物名与描述均为中文；其它语言保持原英文。

- **补丁版本**：`1.0.0`
- **作者**：lution
- **适用版本**：`1.0.0`
- **下载**：[下载](https://raw.githubusercontent.com/ModinMobileSTS/SlaytheAmethystPlayerModCatalogue/main/mods/stscustomrelics/%E8%87%AA%E5%AE%9A%E4%B9%89%E9%81%97%E7%89%A9%E4%B8%AD%E6%96%87%E6%9C%AC%E5%9C%B0%E5%8C%96-lution/amethyst.ai.patch.stscustomrelics.patch-1794148677130-921d7dd0.jar)

---

## thebwomphmod

### The Bwomph 汉化

为 The Bwomph Mod 提供简体中文本地化：翻译全部卡牌名称/描述/风味文本、能力文本、遗物文本、角色选择与心脏/吸血鬼文本、波姆与胸罩图标提示、“无法打出”提示，并注册中文关键词（波姆、胸罩）。

- **补丁版本**：`1.0.1`
- **作者**：guideng
- **适用版本**：`0.2.3`
- **下载**：[下载](https://raw.githubusercontent.com/ModinMobileSTS/SlaytheAmethystPlayerModCatalogue/main/mods/thebwomphmod/The%20Bwomph%20%E6%B1%89%E5%8C%96-guideng/amethyst.ai.patch.thebwomphmod.patch-1796616556917-93a69401.jar)

---

## toomanyorbs

### 太多充能球 中文本地化

为 Too many orbs（toomanyorbs）补全简体中文本地化：新增 9 个 zhs 文本资源（20 张卡牌、10 种充能球、7 个能力、2 件遗物 \+ 11 个模组关键字，以及角色/事件/药水/界面模板文本），并重定向模组自身的 localizationPath 使中文环境下加载这些文本与中文关键字；另把 Cloud 充能球描述里硬编码的英文 &quot;None&quot; 在中文下显示为 &quot;无&quot;。

- **补丁版本**：`1.0.1`
- **作者**：玄羽
- **适用版本**：`0.0.1`
- **下载**：[下载](https://raw.githubusercontent.com/ModinMobileSTS/SlaytheAmethystPlayerModCatalogue/main/mods/toomanyorbs/%E5%A4%AA%E5%A4%9A%E5%85%85%E8%83%BD%E7%90%83%20%E4%B8%AD%E6%96%87%E6%9C%AC%E5%9C%B0%E5%8C%96-%E7%8E%84%E7%BE%BD/amethyst.ai.patch.toomanyorbs.patch-1798558052563-aaae1da2.jar)

---

## umapyoi

### The Uma 中文本地化

为《The Uma》提供完整简体中文文本，并修复中文卡面显示问题：卡牌/遗物/能力/药水/事件全量译文；保留日式心情术语（绝好调/好调/普通/不调/绝不调），心情关键字概率为 1/4；订正卡名 G00 1st\.F∞、赤色王牌、蓝蔷薇追猎者；在构建卡面描述前清除紧贴中文文字或标点的 umapyoi:/stslib: 前缀，并在描述行上再做一次兜底清洗，使监督、腿部骨折、三条七、传承永存等卡不再显示原始 ID；把裸中文关键字补登记进关键字表以保留金色高亮与悬浮说明；修复动态变量紧贴中文标点时显示成 umapyoi:m2 等裸文本的问题；遗物文本里的 \#yumapyoi:心情 改为 \#y心情。

- **补丁版本**：`1.1.1`
- **作者**：八幡海鈴
- **适用版本**：`1.1.0`
- **下载**：[下载](https://raw.githubusercontent.com/ModinMobileSTS/SlaytheAmethystPlayerModCatalogue/main/mods/umapyoi/The%20Uma%20%E4%B8%AD%E6%96%87%E6%9C%AC%E5%9C%B0%E5%8C%96-%E5%85%AB%E5%B9%A1%E6%B5%B7%E9%88%B4/amethyst.ai.patch.umapyoi.patch-1793277282963-bc68e946.jar)
<!-- MOD_LIST_END -->
