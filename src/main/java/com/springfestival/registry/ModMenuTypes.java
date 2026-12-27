package com.springfestival.registry;

import com.springfestival.SpringFestivalMod;
import com.springfestival.couplet.CoupletTableMenu;
import net.minecraft.core.registries.Registries;
import net.minecraft.world.inventory.MenuType;
import net.neoforged.neoforge.common.extensions.IMenuTypeExtension;
import net.neoforged.neoforge.registries.DeferredHolder;
import net.neoforged.neoforge.registries.DeferredRegister;

public final class ModMenuTypes {
    public static final DeferredRegister<MenuType<?>> MENUS =
            DeferredRegister.create(Registries.MENU, SpringFestivalMod.MOD_ID);

    public static final DeferredHolder<MenuType<?>, MenuType<CoupletTableMenu>> COUPLET_TABLE =
            MENUS.register("couplet_table", () -> IMenuTypeExtension.create(CoupletTableMenu::new));

    private ModMenuTypes() {}
}
