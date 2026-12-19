package com.bombamod;

import net.minecraft.client.gui.screen.Screen;
import net.minecraft.client.gui.widget.ButtonWidget;
import net.minecraft.text.Text;

/**
 * Proste GUI do zmiany koloru i stylu napisu "BOMBA 60..0" nad głową gracza.
 * Otwierane klawiszem ustawionym w Sterowanie -> BombaMod (domyślnie B).
 */
public class BombaConfigScreen extends Screen {

    private static final int[] COLORS = {
            0xFF5555, // czerwony
            0xFFAA00, // pomarańczowy
            0xFFFF55, // żółty
            0xFF55FF, // różowy
            0x55FFFF, // błękitny
            0xFFFFFF  // biały
    };
    private static final String[] COLOR_NAMES = {
            "Czerwony", "Pomarańczowy", "Żółty", "Różowy", "Błękitny", "Biały"
    };

    private int colorIndex;

    public BombaConfigScreen() {
        super(Text.literal("Ustawienia BombaMod"));
        this.colorIndex = indexOf(BombaConfig.textColor);
    }

    private static int indexOf(int color) {
        for (int i = 0; i < COLORS.length; i++) {
            if (COLORS[i] == color) {
                return i;
            }
        }
        return 0;
    }

    @Override
    protected void init() {
        int centerX = this.width / 2;
        int y = this.height / 2 - 40;

        this.addDrawableChild(ButtonWidget.builder(
                        Text.literal("Kolor napisu: " + COLOR_NAMES[colorIndex]),
                        btn -> {
                            colorIndex = (colorIndex + 1) % COLORS.length;
                            BombaConfig.textColor = COLORS[colorIndex];
                            btn.setMessage(Text.literal("Kolor napisu: " + COLOR_NAMES[colorIndex]));
                        })
                .dimensions(centerX - 100, y, 200, 20)
                .build());

        this.addDrawableChild(ButtonWidget.builder(
                        Text.literal("Pogrubienie: " + (BombaConfig.bold ? "WŁĄCZONE" : "wyłączone")),
                        btn -> {
                            BombaConfig.bold = !BombaConfig.bold;
                            btn.setMessage(Text.literal(
                                    "Pogrubienie: " + (BombaConfig.bold ? "WŁĄCZONE" : "wyłączone")));
                        })
                .dimensions(centerX - 100, y + 24, 200, 20)
                .build());

        this.addDrawableChild(ButtonWidget.builder(
                        Text.literal("Zapisz i zamknij"),
                        btn -> {
                            BombaConfig.save();
                            this.close();
                        })
                .dimensions(centerX - 100, y + 56, 200, 20)
                .build());
    }

    @Override
    public boolean shouldPause() {
        return false;
    }
}
