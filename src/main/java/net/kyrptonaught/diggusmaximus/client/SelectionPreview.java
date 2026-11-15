package net.kyrptonaught.diggusmaximus.client;

import net.kyrptonaught.diggusmaximus.config.ConfigHelper;
import net.kyrptonaught.diggusmaximus.excavate.ExcavateHelper;
import net.kyrptonaught.diggusmaximus.excavate.Shape;
import net.kyrptonaught.diggusmaximus.util.HolderHelper;
import net.minecraft.client.Minecraft;
import net.minecraft.core.BlockPos;
import net.minecraft.core.Direction;
import net.minecraft.world.phys.BlockHitResult;
import net.minecraft.world.phys.HitResult;

import java.util.ArrayDeque;
import java.util.HashSet;
import java.util.Set;

/** Pure client-side simulation of the server's selection, used only for highlighting. */
public final class SelectionPreview {
    private SelectionPreview() {
    }

    public static Set<BlockPos> compute(Minecraft minecraft) {
        var config = ConfigHelper.getConfig();
        boolean excavationActive = config.client.invertActivation ^ DiggusMaximusClient.EXCAVATE.isDown();
        if (!config.common.enabled || !config.client.showHighlights || !excavationActive
            || minecraft.level == null || minecraft.player == null) {
            return Set.of();
        }
        if (!(minecraft.hitResult instanceof BlockHitResult hit) || hit.getType() != HitResult.Type.BLOCK) {
            return Set.of();
        }

        BlockPos origin = hit.getBlockPos();
        var original = minecraft.level.getBlockState(origin);
        if (!ExcavateHelper.isBreakableBlock(original)) {
            return Set.of();
        }

        Shape shape = config.client.selectedShape;
        int maxBlocks = Math.max(1, Math.min(config.client.personalMaxMinedBlocks, DiggusMaximusClient.getServerMaxBlocks()));
        int maxDistance = Math.max(1, Math.min(config.client.personalMaxMineDistance, DiggusMaximusClient.getServerMaxDistance()));
        Direction facing = shape == Shape.STAIRCASE_UP || shape == Shape.STAIRCASE_DOWN
            ? minecraft.player.getDirection()
            : minecraft.player.getNearestViewDirection();
        var originalHolder = HolderHelper.get(original.getBlock());

        Set<BlockPos> selected = new HashSet<>();
        Set<BlockPos> visitedCores = new HashSet<>();
        var cores = new ArrayDeque<BlockPos>();
        selected.add(origin.immutable());
        cores.add(origin.immutable());

        while (!cores.isEmpty() && selected.size() < maxBlocks) {
            BlockPos core = cores.removeFirst();
            if (!visitedCores.add(core)) {
                continue;
            }

            boolean coreMined = core.equals(origin) || addIfValid(minecraft, selected, core, origin, original,
                originalHolder, shape, maxBlocks, maxDistance);
            int extrasMined = 0;
            var extras = shape.getSpreadStrategy().getExtraBlocks(hit.getDirection());
            if (coreMined) {
                for (var offset : extras) {
                    if (addIfValid(minecraft, selected, core.offset(offset), origin, original, originalHolder,
                        shape, maxBlocks, maxDistance)) {
                        extrasMined++;
                    }
                }
            }

            if (!shape.getSpreadStrategy().canContinueSpread(coreMined, extrasMined, extras.size())) {
                continue;
            }
            for (var offset : shape.getSpreadStrategy().getNextSpreadCores(hit.getDirection(), facing)) {
                BlockPos next = core.offset(offset).immutable();
                if (!visitedCores.contains(next)) {
                    cores.addLast(next);
                }
            }
        }
        return Set.copyOf(selected);
    }

    private static boolean addIfValid(Minecraft minecraft, Set<BlockPos> selected, BlockPos pos, BlockPos origin,
                                      net.minecraft.world.level.block.state.BlockState original,
                                      net.minecraft.core.Holder<net.minecraft.world.level.block.Block> originalHolder,
                                      Shape shape, int maxBlocks, int maxDistance) {
        if (selected.size() >= maxBlocks || selected.contains(pos)
            || !ExcavateHelper.isWithinDistance(origin, pos, maxDistance)
            || !ExcavateHelper.isBlockLoaded(minecraft.level, pos)) {
            return false;
        }
        var target = minecraft.level.getBlockState(pos);
        var targetHolder = HolderHelper.get(target.getBlock());
        if (ExcavateHelper.isBlockDisallowed(targetHolder) || !ExcavateHelper.isBreakableBlock(target)
            || !ExcavateHelper.isSameBlock(original, originalHolder, target, targetHolder, shape != Shape.NONE)) {
            return false;
        }
        selected.add(pos.immutable());
        return true;
    }
}
