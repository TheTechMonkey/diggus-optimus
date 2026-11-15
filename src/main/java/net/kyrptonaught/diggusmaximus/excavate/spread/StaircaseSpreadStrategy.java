package net.kyrptonaught.diggusmaximus.excavate.spread;

import net.minecraft.core.Direction;
import net.minecraft.core.Vec3i;

import java.util.List;

/** A one-block-wide staircase with four blocks of vertical clearance. */
public class StaircaseSpreadStrategy implements ISpreadStrategy {
    private final boolean ascending;

    public StaircaseSpreadStrategy(boolean ascending) {
        this.ascending = ascending;
    }

    @Override
    public List<Vec3i> getNextSpreadCores(Direction hitFace, Direction playerFacing) {
        Direction horizontal = playerFacing.getAxis().isHorizontal() ? playerFacing : hitFace.getOpposite();
        if (!horizontal.getAxis().isHorizontal()) {
            horizontal = Direction.NORTH;
        }
        Vec3i forward = horizontal.getUnitVec3i();
        return List.of(new Vec3i(forward.getX(), ascending ? 1 : -1, forward.getZ()));
    }

    @Override
    public List<Vec3i> getExtraBlocks(Direction hitFace) {
        return ascending
            ? List.of(new Vec3i(0, -1, 0), new Vec3i(0, 1, 0), new Vec3i(0, 2, 0))
            : List.of(new Vec3i(0, -2, 0), new Vec3i(0, -1, 0), new Vec3i(0, 1, 0));
    }

    @Override
    public boolean canContinueSpread(boolean coreMined, int extraBlocksMined, int extraBlockCount) {
        return coreMined && extraBlocksMined == extraBlockCount;
    }
}
