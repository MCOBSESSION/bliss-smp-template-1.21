package net.mcobsession.blisssmp.gem;

import net.mcobsession.blisssmp.gem.impl.PuffGem;
import net.minecraft.item.Item;
import net.mcobsession.blisssmp.item.PuffGemItem;
import net.mcobsession.blisssmp.registry.ModItems;

import java.util.HashMap;
import java.util.Map;
import java.util.Set;

public class GemRegistry {
    private static final Map<String, Gem> GEMS = new HashMap<>();
    private static final Map<String, Item> GEM_ITEMS = new HashMap<>();

    public static void registerGems() {
        // Register Puff Gem
        PuffGem puffGem = new PuffGem();
        registerGem(puffGem, ModItems.PUFF_GEM);

        // Register other gems here as you create them
    }

    private static void registerGem(Gem gem, Item item) {
        GEMS.put(gem.getId(), gem);
        GEM_ITEMS.put(gem.getId(), item);
    }

    public static Gem getGem(String gemId) {
        return GEMS.get(gemId.toLowerCase());
    }

    public static Item getItem(String gemId) {
        return GEM_ITEMS.get(gemId.toLowerCase());
    }

    public static Set<String> getGemIds() {
        return GEMS.keySet();
    }
}
