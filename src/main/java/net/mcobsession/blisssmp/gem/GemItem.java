package net.mcobsession.blisssmp.gem;

import net.minecraft.item.Item;

public class GemItem extends Item {

    private final Gem gem;

    public GemItem(Gem gem, Settings settings) {
        super(settings);
        this.gem = gem;
    }

    public Gem getGem() {
        return gem;
    }
}
