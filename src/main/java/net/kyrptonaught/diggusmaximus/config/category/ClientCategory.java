package net.kyrptonaught.diggusmaximus.config.category;

import me.shedaniel.autoconfig.ConfigData;
import me.shedaniel.autoconfig.annotation.Config;
import me.shedaniel.autoconfig.annotation.ConfigEntry;
import net.kyrptonaught.diggusmaximus.excavate.Shape;

@Config(name = "config_client")
public class ClientCategory implements ConfigData {

    @ConfigEntry.Gui.Tooltip
    @ConfigEntry.BoundedDiscrete(min = 1, max = 2048)
    public int personalMaxMinedBlocks = 2048;

    @ConfigEntry.Gui.Tooltip
    @ConfigEntry.BoundedDiscrete(min = 1, max = 128)
    public int personalMaxMineDistance = 128;

    @ConfigEntry.Gui.Tooltip
    public boolean showHighlights = true;

    @ConfigEntry.Gui.Tooltip
    @ConfigEntry.ColorPicker(allowAlpha = false)
    public int highlightForegroundColor = 0x55FFFF;

    @ConfigEntry.Gui.Tooltip
    @ConfigEntry.ColorPicker(allowAlpha = false)
    public int highlightSeeThroughColor = 0xF9FFFE;

    @ConfigEntry.Gui.Tooltip
    public boolean invertActivation = false;

    @ConfigEntry.Gui.Tooltip
    public boolean stopBeforeToolBroken = true;

    @ConfigEntry.Gui.Tooltip
    public boolean stopAfterToolBroken = true;

    @ConfigEntry.Gui.Tooltip
    @ConfigEntry.Gui.EnumHandler(
            option = ConfigEntry.Gui.EnumHandler.EnumDisplayOption.BUTTON
    )
    public Shape selectedShape = Shape.NONE;

    @ConfigEntry.Gui.CollapsibleObject
    public ShapeToggles enabledShapes = new ShapeToggles();

    public boolean isShapeEnabled(Shape shape) {
        return enabledShapes.isEnabled(shape);
    }

    public static class ShapeToggles {
        public boolean noShape = true;
        public boolean horizontalLayer = true;
        public boolean layer = true;
        public boolean hole = true;
        public boolean oneByTwo = true;
        public boolean oneByTwoTunnel = true;
        public boolean threeByThree = true;
        public boolean threeByThreeTunnel = true;
        public boolean staircaseUp = true;
        public boolean staircaseDown = true;

        public boolean isEnabled(Shape shape) {
            return switch (shape) {
                case NONE -> noShape;
                case HORIZONTAL_LAYER -> horizontalLayer;
                case LAYER -> layer;
                case HOLE -> hole;
                case ONE_BY_TWO -> oneByTwo;
                case ONE_BY_TWO_TUNNEL -> oneByTwoTunnel;
                case THREE_BY_THREE -> threeByThree;
                case THREE_BY_THREE_TUNNEL -> threeByThreeTunnel;
                case STAIRCASE_UP -> staircaseUp;
                case STAIRCASE_DOWN -> staircaseDown;
            };
        }
    }
}
