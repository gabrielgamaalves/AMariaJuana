package com.gabrielgamaalves.amariajuana.item;

import com.gabrielgamaalves.amariajuana.data.SmokeSavedData;

import net.minecraft.core.particles.ParticleTypes;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.server.level.ServerPlayer;

import net.minecraft.world.InteractionHand;
import net.minecraft.world.InteractionResultHolder;
import net.minecraft.world.entity.EquipmentSlot;
import net.minecraft.world.entity.LivingEntity;
import net.minecraft.world.entity.player.Player;

import net.minecraft.world.item.Item;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.item.UseAnim;

import net.minecraft.world.level.Level;
import net.minecraft.world.phys.Vec3;

public class JointItem extends Item {
    public static final int MAX_USES = 20;

    public static final int USE_DURATION = 20;
    private static final int COOLDOWN_TICKS = 20;

    private static final int SMOKE_MIN = 3;
    private static final int SMOKE_MAX = 12;

    public JointItem(Item.Properties properties) {
        super(properties);
    }

    @Override
    public InteractionResultHolder<ItemStack> use(Level level, Player player, InteractionHand hand) {
        player.startUsingItem(hand);
        return InteractionResultHolder.consume(player.getItemInHand(hand));
    }

    @Override
    public int getUseDuration(ItemStack stack, LivingEntity entity) {
        return USE_DURATION;
    }

    @Override
    public UseAnim getUseAnimation(ItemStack stack) {
        return UseAnim.TOOT_HORN;
    }

    @Override
    public void releaseUsing(ItemStack stack, Level level, LivingEntity entity, int timeLeft) {
        int ticks = USE_DURATION - timeLeft;
        if (ticks <= 0) {
            return;
        }

        boolean complete = ticks > (USE_DURATION / 3);

        puff(level, entity, ticks);
        finishPull(stack, entity, complete);
    }

    @Override
    public ItemStack finishUsingItem(ItemStack stack, Level level, LivingEntity entity) {
        puff(level, entity, USE_DURATION);
        finishPull(stack, entity, true);

        return stack;
    }

    private static void finishPull(ItemStack stack, LivingEntity entity, boolean complete) {
        if (entity instanceof Player player) {
            player.getCooldowns().addCooldown(stack.getItem(), COOLDOWN_TICKS);
        }

        EquipmentSlot slot = entity.getUsedItemHand() == InteractionHand.MAIN_HAND
                ? EquipmentSlot.MAINHAND
                : EquipmentSlot.OFFHAND;

        if (complete) {
            stack.hurtAndBreak(1, entity, slot);
//            if (entity instanceof ServerPlayer player) {
//                SmokeSavedData.recordPuff(player);
//
//                int puffsInLast30Seconds = SmokeSavedData.getPuffsInLastSeconds(player, 30);
//                int intensityHigh = SmokeSavedData.getIntensityHigh(player);
//
//                if (puffsInLast30Seconds == 4 && intensityHigh == 0) { /** Inicio do efeito */
//                    SmokeSavedData.setIntensityHigh(player, 1);
//                }
//            }
        }

//        if (entity instanceof ServerPlayer player) {
//            System.out.println("Puffs nos ultimos 30s: " + SmokeSavedData.getPuffsInLastSeconds(player, 30));
//        }
    }

    private static void puff(Level level, LivingEntity entity, int ticks) {
        if (!(level instanceof ServerLevel server) || ticks <= 0) {
            return;
        }

        float charge = Math.min(1.0F, ticks / (float) USE_DURATION);
        int count = SMOKE_MIN + Math.round((SMOKE_MAX - SMOKE_MIN) * charge);

        Vec3 look = entity.getViewVector(1.0F);
        double x = entity.getX() + look.x * 0.35;
        double y = entity.getEyeY() - 0.1 + look.y * 0.35;
        double z = entity.getZ() + look.z * 0.35;

        server.sendParticles(ParticleTypes.CAMPFIRE_COSY_SMOKE,
                x, y, z, count, 0.1, 0.1, 0.1, 0.01);
    }
}
