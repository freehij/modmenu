package io.github.freehij.screen;

import io.github.freehij.util.Compat;
import io.github.freehij.ModMenu;
import io.github.freehij.loader.Loader;
import net.minecraft.client.Minecraft;
import net.minecraft.client.gui.GuiGraphics;
import net.minecraft.client.gui.GuiGraphicsExtractor;
import net.minecraft.client.gui.components.Button;
import net.minecraft.client.gui.components.ObjectSelectionList;
import net.minecraft.client.gui.components.StringWidget;
import net.minecraft.client.gui.screens.Screen;
import net.minecraft.network.chat.Component;

import java.nio.file.Paths;

public class ModMenuScreen extends Screen {
    static ModList list;
    public static Button configButton;

    public ModMenuScreen() {
        super(Component.literal("Mod Menu"));
    }

    @Override
    protected void init() {
        list = new ModList(Minecraft.getInstance(), 320, this.height - 86);
        list.setPosition(this.width / 2 - 150, 33);
        for (Loader.ModInfo modInfo : Loader.getMods()) {
            list.addEntry(new ModList.ModEntry(modInfo));
        }
        this.addRenderableWidget(list);
        configButton = Button.builder(Component.literal("Config"), _ -> openConfig())
                .bounds(this.width / 2 - 150, this.height - 37, 155, 20)
                .build();
        configButton.active = false;
        this.addRenderableWidget(configButton);
        this.addRenderableWidget(Button.builder(Component.literal("Done"), _ -> Compat.setScreen(null))
                .bounds(this.width / 2 + 15, this.height - 37, 155, 20)
                .build());
        this.addRenderableWidget(Button.builder(Component.literal("D"),
                        _ -> Compat.open(Paths.get("mods")))
                .bounds(this.width / 2 - 160 - 22, this.height - 37, 20, 20)
                .build());
        Component label = Component.literal("§7Mod Menu " + ModMenu.version);
        this.addRenderableWidget(new StringWidget(2, this.height - 10, this.font.width(label), 9, label, this.font));
    }

    public static void openConfig() {
        String modId = list.getSelected().modInfo.id();
        Runnable customConfig = ModMenu.getCustomConfig(modId);
        if (customConfig != null) {
            customConfig.run();
        } else {
            Compat.open(Paths.get("config", modId + ".properties"));
        }
    }

    protected static class ModList extends ObjectSelectionList<ModList.ModEntry> {
        public ModList(Minecraft minecraft, int width, int height) {
            super(minecraft, width, height, 0, 14);
        }

        @Override
        public void setSelected(ModEntry selected) {
            super.setSelected(selected);
            configButton.active = selected != null && ModMenu.definedConfig(selected.modInfo.id());
        }

        @Override
        public int addEntry(ModList.ModEntry entry) {
            return super.addEntry(entry);
        }

        protected static class ModEntry extends ObjectSelectionList.Entry<ModEntry> {
            public final Loader.ModInfo modInfo;
            final String text;

            public ModEntry(Loader.ModInfo modInfo) {
                this.modInfo = modInfo;
                this.text = modInfo.name() + " " + modInfo.version() + " §8by " + modInfo.creator();
            }

            @Override
            public Component getNarration() {
                return Component.literal(this.text);
            }

            @Override
            public void extractContent(GuiGraphicsExtractor graphics, boolean hovered) {
                graphics.text(Minecraft.getInstance().font, this.text, this.getX() + 3, this.getY() + 3, -1);
            }

            public void extractContent(GuiGraphicsExtractor graphics, int mouseX, int mouseY, boolean hovered, float delta) {
                extractContent(graphics, hovered);
            }

            public void renderContent(GuiGraphics graphics, int mouseX, int mouseY, boolean hovered, float delta) {
                graphics.drawString(Minecraft.getInstance().font, this.text, this.getX() + 3, this.getY() + 3, -1);
            }
        }
    }
}
