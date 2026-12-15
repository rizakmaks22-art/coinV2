package com.example.coinbow;

import eu.pb4.polymer.core.api.item.PolymerItem;
import eu.pb4.polymer.resourcepack.api.PolymerResourcePackUtils;
import net.minecraft.resources.Identifier;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.server.level.ServerPlayer;
import net.minecraft.sounds.SoundEvents;
import net.minecraft.sounds.SoundSource;
import net.minecraft.world.InteractionHand;
import net.minecraft.world.InteractionResult;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.item.Item;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.item.Items;
import net.minecraft.world.level.Level;
import net.minecraft.world.phys.Vec3;
import net.fabricmc.fabric.api.networking.v1.context.PacketContext;

/**
 * Серверный предмет. Без ресурспака выглядит как золотой самородок,
 * с ресурспаком Polymer показывает свою текстуру.
 * ПКМ: бросить монетку. Shift + ПКМ: открыть окно выбора цели.
 */
public class CoinItem extends Item implements PolymerItem {
    public CoinItem(Properties properties) {
        super(properties);
    }

    @Override
    public Item getPolymerItem(ItemStack stack, PacketContext context) {
        return Items.GOLD_NUGGET;
    }

    @Override
    public Identifier getPolymerItemModel(ItemStack stack, PacketContext context) {
        return PolymerResourcePackUtils.hasMainPack(context) ? CoinBowMod.id("coin") : null;
    }

    @Override
    public InteractionResult use(Level level, Player player, InteractionHand hand) {
        if (!(level instanceof ServerLevel serverLevel)) {
            return InteractionResult.SUCCESS;
        }

        // Shift + ПКМ: окно выбора цели
        if (player.isShiftKeyDown() && player instanceof ServerPlayer serverPlayer) {
            TargetMenu.openMain(serverPlayer);
            return InteractionResult.SUCCESS;
        }

        ItemStack stack = player.getItemInHand(hand);
        CoinEntity coin = new CoinEntity(ModEntities.COIN, serverLevel);
        coin.setItem(stack.copyWithCount(1));
        coin.setOwner(player);
        coin.setPos(player.getX(), player.getEyeY() - 0.2, player.getZ());

        Vec3 look = player.getLookAngle();
        Vec3 move = player.getDeltaMovement();
        coin.setDeltaMovement(
                look.x * 0.2 + move.x,
                0.42 + move.y,
                look.z * 0.2 + move.z);

        serverLevel.addFreshEntity(coin);
        serverLevel.playSound(null, player.getX(), player.getY(), player.getZ(),
                SoundEvents.AMETHYST_BLOCK_CHIME, SoundSource.PLAYERS, 0.8f, 1.6f);

        // Монетка бесконечная: не расходуется
        return InteractionResult.SUCCESS;
    }
}
