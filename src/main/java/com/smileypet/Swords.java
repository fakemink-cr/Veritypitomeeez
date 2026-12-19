package com.smileypet;

import net.minecraft.resources.Identifier;

/** Sword styles for the netherite sword. Index 0 is the normal model. */
public final class Swords {
    public static final String[][] LIST = {
            {"", "Обычный"},
            {"ember", "Уголёк"},
            {"void", "Бездна"},
            {"soul", "Жнец душ"},
            {"lava", "Тесак лавы"},
            {"katana", "Катана"},
            {"wing", "Крылья"},
            {"bone", "Кость"},
            {"rapier", "Рапира"},
            {"debris", "Древний"},
            {"warped", "Искажённый"},
            {"flame", "Пламя"},
            {"obsidian", "Обсидиан"},
            {"piglin", "Золотой"},
            {"fang", "Клык"},
    };
    /** True while the menu draws the normal sword as a preview. */
    public static boolean previewNormal;

    public static int selected() {
        return Math.floorMod(Math.round(Config.num("swords.sel", 0)), LIST.length);
    }

    public static boolean active() {
        return !previewNormal && selected() > 0;
    }

    public static Identifier model() {
        return Identifier.fromNamespaceAndPath("smileypet", "sword_" + LIST[selected()][0]);
    }
}
