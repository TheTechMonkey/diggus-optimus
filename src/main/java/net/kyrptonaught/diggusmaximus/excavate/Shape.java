package net.kyrptonaught.diggusmaximus.excavate;

import me.shedaniel.clothconfig2.gui.entries.SelectionListEntry;
import net.kyrptonaught.diggusmaximus.ModConstants;
import net.kyrptonaught.diggusmaximus.excavate.spread.*;
import net.minecraft.core.Direction;
import net.minecraft.core.Vec3i;

import java.util.List;

public enum Shape implements SelectionListEntry.Translatable {
    NONE(ModConstants.SHAPE_NONE, new NoShapeSpreadStrategy()),
    HORIZONTAL_LAYER(ModConstants.SHAPE_HORIZONTAL_LAYER, new HorizontalLayerSpreadStrategy()),
    LAYER(ModConstants.SHAPE_LAYER, new LayerSpreadStrategy()),
    HOLE(ModConstants.SHAPE_HOLE, new HoleSpreadStrategy()),
    ONE_BY_TWO(ModConstants.SHAPE_ONE_BY_TWO, new OneByTwoSpreadStrategy()),
    ONE_BY_TWO_TUNNEL(ModConstants.SHAPE_ONE_BY_TWO_TUNNEL, new OneByTwoTunnelSpreadStrategy()),
    THREE_BY_THREE(ModConstants.SHAPE_THREE_BY_THREE, new ThreeByThreeSpreadStrategy()),
    THREE_BY_THREE_TUNNEL(ModConstants.SHAPE_THREE_BY_THREE_TUNNEL, new ThreeByThreeTunnelSpreadStrategy()),
    STAIRCASE_UP(ModConstants.SHAPE_STAIRCASE_UP, new StaircaseSpreadStrategy(true)),
    STAIRCASE_DOWN(ModConstants.SHAPE_STAIRCASE_DOWN, new StaircaseSpreadStrategy(false)),
    ;

    private final String name;

    private final ISpreadStrategy spreadStrategy;

    Shape(String name, ISpreadStrategy spreadStrategy) {
        this.name = name;
        this.spreadStrategy = spreadStrategy;
    }

    @Override
    public String getKey() {
        return name;
    }

    public String getName() {
        return name;
    }

    public ISpreadStrategy getSpreadStrategy() {
        return spreadStrategy;
    }

    public Shape prev() {
        return prev(this);
    }

    public Shape next() {
        return next(this);
    }

    public static Shape prev(Shape shape) {
        var shapes = values();
        return shapes[(shape.ordinal() + shapes.length - 1) % shapes.length];
    }

    public static Shape next(Shape shape) {
        var shapes = values();
        return shapes[(shape.ordinal() + 1) % shapes.length];
    }
}
