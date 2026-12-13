package anniv8fix;

import basemod.abstracts.CustomSavable;

/**
 * Run-scoped save field that stores the persisted progress of the BalatroQuest ("黄金赌注") counter.
 * Serialised as "count|x:y:x:y;..." (act:nodeX:nodeY) so already counted blind nodes survive a reload.
 */
public class BalatroProgressSave implements CustomSavable<String> {

    @Override
    public String onSave() {
        return BalatroProgress.serialize();
    }

    @Override
    public void onLoad(String data) {
        BalatroProgress.deserialize(data);
    }
}
