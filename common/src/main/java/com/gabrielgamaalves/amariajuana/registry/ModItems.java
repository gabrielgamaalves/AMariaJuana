package com.gabrielgamaalves.amariajuana.registry;

import java.util.function.Function;
import java.util.function.Supplier;

import com.gabrielgamaalves.amariajuana.AMariaJuana;
import com.gabrielgamaalves.amariajuana.item.CraftingToolItem;
import com.gabrielgamaalves.amariajuana.item.JointItem;

import dev.architectury.registry.CreativeTabRegistry;
import dev.architectury.registry.registries.DeferredRegister;
import dev.architectury.registry.registries.RegistrySupplier;

import net.minecraft.core.registries.Registries;
import net.minecraft.world.food.FoodProperties;
import net.minecraft.world.item.CreativeModeTabs;
import net.minecraft.world.item.Item;

public final class ModItems {
    public static final DeferredRegister<Item> ITEMS =
            DeferredRegister.create(AMariaJuana.MOD_ID, Registries.ITEM);

    public static final RegistrySupplier<Item> CANNABIS_SEED =
            register("cannabis_seed");
    public static final RegistrySupplier<Item> CANNABIS_BUD =
            register("cannabis_bud");
//    public static final RegistrySupplier<Item> CANNABIS_BUD_2 =
//            register("cannabis_bud_2");

    public static final RegistrySupplier<Item> CANNABIS_DECARBED_FLOWER =
            register("cannabis_decarbed_bud");
    public static final RegistrySupplier<Item> CANNABIS_GROUND_FLOWER =
            register("cannabis_ground_flower");
    public static final RegistrySupplier<Item> CANNABUTTER =
            register("cannabutter");

    public static final RegistrySupplier<Item> CANNABIS_BROWNIE =
            registerCustom("cannabis_brownie",
                    () -> new Item.Properties().food(
                            new FoodProperties.Builder()
                                    .nutrition(6)
                                    .saturationModifier(0.6F)
                                    .build()),
                    Item::new);

    public static final RegistrySupplier<Item> GRINDER =
            registerCustom("grinder",
                    () -> new Item.Properties()
                            .durability(30),
                    CraftingToolItem::new);

    public static final RegistrySupplier<Item> JOINT =
            registerCustom("joint",
                    () -> new Item.Properties()
                            .durability(JointItem.MAX_USES),
                    JointItem::new);

    private ModItems() {
    }

    private static RegistrySupplier<Item> register(String name) {
        return register(name, Item.Properties::new);
    }

    private static RegistrySupplier<Item> register(String name, Supplier<Item.Properties> properties) {
        return ITEMS.register(name, () -> new Item(properties.get()));
    }

    private static RegistrySupplier<Item> registerCustom(
            String name,
            Supplier<Item.Properties> properties,
            Function<Item.Properties, Item> factory) {
        return ITEMS.register(name, () -> factory.apply(properties.get()));
    }

    public static void register() {
        ITEMS.register();

        CreativeTabRegistry.append(CreativeModeTabs.INGREDIENTS,
                CANNABIS_SEED,
                CANNABIS_BUD,
                CANNABIS_DECARBED_FLOWER,
                CANNABIS_GROUND_FLOWER,
                CANNABUTTER,
                CANNABIS_BROWNIE,
                GRINDER,
                JOINT
        );
    }
}
