package com.meepoffaith.sketched;


import com.google.gson.GsonBuilder;
import me.shedaniel.autoconfig.AutoConfig;
import me.shedaniel.autoconfig.ConfigData;
import me.shedaniel.autoconfig.annotation.Config;
import me.shedaniel.autoconfig.annotation.ConfigEntry;
import me.shedaniel.autoconfig.serializer.GsonConfigSerializer;
import me.shedaniel.autoconfig.serializer.PartitioningSerializer;
import net.minecraft.resources.ResourceLocation;

@Config(name = SketchedHexes.MOD_ID)
@Config.Gui.Background("hexcasting:textures/entity/scroll_ancient_medium.png")
public class SketchedHexesConfig extends PartitioningSerializer.GlobalData {
    @ConfigEntry.Category("client")
    @ConfigEntry.Gui.TransitiveObject
    public final Client client = new Client();

    public static SketchedHexesConfig setup() {
        var gson = new GsonBuilder()
            .setPrettyPrinting()
            .registerTypeAdapter(ResourceLocation.class, new ResourceLocation.Serializer())
            .create();
        AutoConfig.register(SketchedHexesConfig.class, PartitioningSerializer.wrap((cfg, clazz) ->
            new GsonConfigSerializer<>(cfg, clazz, gson)));

        return AutoConfig.getConfigHolder(SketchedHexesConfig.class).getConfig();
    }

    private interface ClientConfigAccess{
        boolean straightLines();
        boolean sketchBook();
        boolean sketchTooltip();
        boolean sketchScrolls();
        boolean sketchStaff();

        boolean DEFAULT_STRAIGHT_LINES = false;
        boolean DEFAULT_SKETCH_BOOK = true;
        boolean DEFAULT_SKETCH_TOOLTIP = true;
        boolean DEFAULT_SKETCH_SCROLLS = true;
        boolean DEFAULT_SKETCH_STAFF = false;
    }

    @Config(name = "client")
    public static final class Client implements ClientConfigAccess, ConfigData{
        @ConfigEntry.Gui.NoTooltip
        @ConfigEntry.Gui.RequiresRestart // Since points are cached, a full restart is needed.
        private boolean straight_lines = DEFAULT_STRAIGHT_LINES;
        @ConfigEntry.Gui.NoTooltip
        private boolean sketch_book = DEFAULT_SKETCH_BOOK;
        @ConfigEntry.Gui.NoTooltip
        private boolean sketch_tooltip = DEFAULT_SKETCH_TOOLTIP;
        @ConfigEntry.Gui.NoTooltip
        private boolean sketch_scrolls = DEFAULT_SKETCH_SCROLLS;
        @ConfigEntry.Gui.Tooltip
        private boolean sketch_staff = DEFAULT_SKETCH_STAFF;

        public boolean straightLines(){
            return straight_lines;
        }

        public boolean sketchBook(){
            return sketch_book;
        }

        public boolean sketchTooltip(){
            return sketch_tooltip;
        }

        public boolean sketchScrolls(){
            return sketch_scrolls;
        }

        public boolean sketchStaff(){
            return sketch_staff;
        }
    }
}
