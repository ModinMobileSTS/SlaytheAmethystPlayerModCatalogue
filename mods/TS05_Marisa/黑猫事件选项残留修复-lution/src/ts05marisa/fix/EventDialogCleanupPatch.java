package ts05marisa.fix;

import com.evacipated.cardcrawl.modthespire.lib.SpirePatch2;
import com.evacipated.cardcrawl.modthespire.lib.SpirePostfixPatch;
import com.evacipated.cardcrawl.modthespire.lib.SpirePrefixPatch;
import com.megacrit.cardcrawl.dungeons.AbstractDungeon;
import com.megacrit.cardcrawl.events.AbstractEvent;
import com.megacrit.cardcrawl.events.AbstractImageEvent;
import com.megacrit.cardcrawl.events.RoomEventDialog;
import com.megacrit.cardcrawl.random.Random;
import com.megacrit.cardcrawl.rooms.EventRoom;

/**
 * 魔理沙模组的 MarisaModEventPatch.GetEventPatch 会在 AbstractDungeon.getEvent 返回后，
 * 把已经构造好的事件实例（黑猫事件 / 蘑菇事件）丢弃并重新抽取一个事件。
 * 但已经构造的事件在构造器里就把自己的选项按钮写进了游戏全局共享的
 * RoomEventDialog.optionList（静态字段），丢弃实例并不会撤销这些按钮。
 * 于是真正的房间事件显示时，被丢弃事件的选项仍然留在列表里一起渲染，
 * 而且 LargeDialogOptionButton 的纵坐标计算直接使用这个共享列表的长度，
 * 导致真正事件的选项整体位移、排版错乱甚至跑出屏幕。
 *
 * 修复：游戏本来就假定「抽取事件时选项列表为空」，所以在每次抽取事件之前清空残留选项，
 * 让被丢弃事件在重掷前留下的按钮不会带进真正的事件里。
 */
public class EventDialogCleanupPatch {

    @SpirePatch2(clz = AbstractDungeon.class, method = "getEvent", paramtypez = {Random.class})
    public static class ClearStaleOptionsBeforeRoll {

        @SpirePrefixPatch
        public static void Prefix() {
            if (!RoomEventDialog.optionList.isEmpty()) {
                RoomEventDialog.optionList.clear();
            }
            RoomEventDialog.waitForInput = true;
        }
    }

    /**
     * 兜底：房间事件是图像类事件时，房间对话列表里不应该有任何按钮
     * （图像事件的选项放在自己的 imageEventText 里）。
     * 如果残留了别的（被丢弃的房间类事件）的按钮，这里一并清掉，
     * 并把共享的事件类型修正回 IMAGE，避免选项套用房间事件的排版公式。
     */
    @SpirePatch2(clz = EventRoom.class, method = "onPlayerEntry", paramtypez = {})
    public static class ImageEventRoomCleanup {

        @SpirePostfixPatch
        public static void Postfix(EventRoom __instance) {
            AbstractEvent event = __instance.event;
            if (!(event instanceof AbstractImageEvent)) {
                return;
            }
            if (!RoomEventDialog.optionList.isEmpty()) {
                RoomEventDialog.optionList.clear();
            }
            if (AbstractEvent.type != AbstractEvent.EventType.IMAGE) {
                AbstractEvent.type = AbstractEvent.EventType.IMAGE;
            }
        }
    }
}
