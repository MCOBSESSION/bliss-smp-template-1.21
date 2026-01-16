package net.mcobsession.blisssmp.registry;

import net.minecraft.item.Item;
import net.minecraft.registry.Registries;
import net.minecraft.registry.Registry;
import net.minecraft.util.Identifier;
import net.mcobsession.blisssmp.BlissSMP;
import net.mcobsession.blisssmp.item.PuffGemItem;

public class ModItems {

    public static final Item PUFF_GEM = register(
            "puff_gem",
            new PuffGemItem(new Item.Settings().maxCount(1)) // Use Item.Settings instead
    );

    private static Item register(String id, Item item) {
        return Registry.register(
                Registries.ITEM,
                Identifier.of(BlissSMP.MOD_ID, id),
                item
        );
    }

    public static void register() {}
}
