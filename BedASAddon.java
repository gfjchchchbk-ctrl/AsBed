package com.bedas.addon;

import com.bedas.addon.modules.BedAuraAS;
import com.bedas.addon.modules.TleAS;
import meteordevelopment.meteorclient.addons.MeteorAddon;
import meteordevelopment.meteorclient.systems.modules.Category;
import meteordevelopment.meteorclient.systems.modules.Modules;
import meteordevelopment.meteorclient.systems.modules.Categories;

public class BedASAddon extends MeteorAddon {
    public static final Category CATEGORY = Categories.Misc;

    @Override
    public void onInitialize() {
        Modules.get().add(new BedAuraAS());
        Modules.get().add(new TleAS());
    }

    @Override
    public String getPackage() {
        return "com.bedas.addon";
    }
}
