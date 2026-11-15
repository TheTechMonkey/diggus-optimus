package net.kyrptonaught.diggusmaximus.mixin;

import com.llamalad7.mixinextras.injector.wrapoperation.Operation;
import com.llamalad7.mixinextras.injector.wrapoperation.WrapOperation;
import net.kyrptonaught.diggusmaximus.bridge.PlayerEntityBridge;
import net.kyrptonaught.diggusmaximus.config.ConfigHelper;
import net.minecraft.server.level.ServerPlayer;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.core.BlockPos;
import net.minecraft.core.registries.Registries;
import net.minecraft.world.entity.Entity;
import net.minecraft.world.item.ItemInstance;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.item.enchantment.EnchantmentHelper;
import net.minecraft.world.item.enchantment.Enchantments;
import net.minecraft.world.level.block.Block;
import net.minecraft.world.level.block.Blocks;
import net.minecraft.world.level.block.entity.BlockEntity;
import net.minecraft.world.level.block.state.BlockState;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfoReturnable;

import java.util.ArrayList;
import java.util.List;

@Mixin(Block.class)
public class MixinBlock {
    @Inject(method = "getDrops(Lnet/minecraft/world/level/block/state/BlockState;Lnet/minecraft/server/level/ServerLevel;Lnet/minecraft/core/BlockPos;Lnet/minecraft/world/level/block/entity/BlockEntity;Lnet/minecraft/world/entity/Entity;Lnet/minecraft/world/item/ItemInstance;)Ljava/util/List;", at = @At("RETURN"), cancellable = true)
    private static void diggus$applyFortuneToAncientDebris(BlockState state, ServerLevel level, BlockPos pos,
                                                            BlockEntity blockEntity, Entity entity, ItemInstance tool,
                                                            CallbackInfoReturnable<List<ItemStack>> cir) {
        if (!ConfigHelper.getConfig().common.fortuneAncientDebris || !state.is(Blocks.ANCIENT_DEBRIS)) {
            return;
        }

        var enchantments = level.registryAccess().lookupOrThrow(Registries.ENCHANTMENT);
        int fortuneLevel = EnchantmentHelper.getItemEnchantmentLevel(
            enchantments.getOrThrow(Enchantments.FORTUNE), tool);
        if (fortuneLevel <= 0) {
            return;
        }

        // Match vanilla ore Fortune: multiplier = max(0, random(level + 2) - 1) + 1.
        int multiplier = Math.max(0, level.getRandom().nextInt(fortuneLevel + 2) - 1) + 1;
        if (multiplier == 1) {
            return;
        }

        List<ItemStack> drops = new ArrayList<>(cir.getReturnValue().size());
        for (ItemStack original : cir.getReturnValue()) {
            ItemStack drop = original.copy();
            if (drop.getItem() == Blocks.ANCIENT_DEBRIS.asItem()) {
                drop.setCount(drop.getCount() * multiplier);
            }
            drops.add(drop);
        }
        cir.setReturnValue(drops);
    }

    @WrapOperation(method = "playerDestroy", at = @At(value = "INVOKE", target = "Lnet/minecraft/server/level/ServerPlayer;causeFoodExhaustion(F)V"))
    private void diggus$wrapOperation$playerDestroy$causeFoodExhaustion(ServerPlayer instance, float amount, Operation<Void> original) {
        if (!((PlayerEntityBridge) instance).diggus$isExcavating()) {
            original.call(instance, amount);
            return;
        }
        var options = ConfigHelper.getConfig().common;
        if (!options.causePlayerExhaustion) {
            return;
        }
        original.call(instance, amount * options.exhaustionMultiplier);
    }
}
