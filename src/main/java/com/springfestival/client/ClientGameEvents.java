package com.springfestival.client;

import com.springfestival.SpringFestivalMod;
import com.springfestival.firework.SparklerItem;
import net.minecraft.client.Minecraft;
import net.minecraft.client.multiplayer.ClientLevel;
import net.minecraft.world.entity.HumanoidArm;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.phys.Vec3;
import net.neoforged.api.distmarker.Dist;
import net.neoforged.bus.api.SubscribeEvent;
import net.neoforged.fml.common.EventBusSubscriber;
import net.neoforged.neoforge.client.event.ClientTickEvent;

@EventBusSubscriber(modid = SpringFestivalMod.MOD_ID, value = Dist.CLIENT)
public final class ClientGameEvents {
    private ClientGameEvents() {}

    @SubscribeEvent
    public static void onClientTick(ClientTickEvent.Post event) {
        Minecraft mc = Minecraft.getInstance();
        ClientLevel level = mc.level;
        if (level == null || mc.isPaused()) {
            return;
        }
        Player local = mc.player;
        if (local == null) {
            return;
        }

        for (Player player : level.players()) {
            if (player.distanceToSqr(local) > 48.0 * 48.0) {
                continue;
            }
            boolean isFirstPersonLocal = (player == local) && mc.options.getCameraType().isFirstPerson();
            emitIfLit(player, player.getMainHandItem(), player.getMainArm(), isFirstPersonLocal, false);
            emitIfLit(player, player.getOffhandItem(), player.getMainArm().getOpposite(), isFirstPersonLocal, true);
        }
    }

    private static void emitIfLit(Player player, ItemStack stack, HumanoidArm arm, boolean firstPerson, boolean offhand) {
        if (!(stack.getItem() instanceof SparklerItem sparkler) || !SparklerItem.isLit(stack)) {
            return;
        }
        double sideSign = (arm == HumanoidArm.RIGHT) ? 1.0 : -1.0;
        Vec3 tip;
        if (firstPerson) {
            Vec3 eye = player.getEyePosition();
            Vec3 forward = player.getLookAngle().normalize();
            Vec3 right = forward.cross(new Vec3(0, 1, 0));
            if (right.lengthSqr() < 1e-4) {
                right = new Vec3(1, 0, 0);
            } else {
                right = right.normalize();
            }
            Vec3 up = right.cross(forward).normalize();
            double swing = Math.sin(player.getAttackAnim(1.0F) * Math.PI);
            tip = eye.add(forward.scale(0.68 - swing * 0.14))
                    .add(right.scale(sideSign * (0.31 - swing * 0.18)))
                    .add(up.scale(-0.08 + swing * 0.12));
        } else {
            double yawRad = Math.toRadians(player.yBodyRot);
            Vec3 fwd = new Vec3(-Math.sin(yawRad), 0, Math.cos(yawRad));
            Vec3 right = new Vec3(-Math.cos(yawRad), 0, -Math.sin(yawRad));
            double baseHeight = player.isCrouching() ? 1.05 : 1.25;
            tip = player.position()
                    .add(0, baseHeight, 0)
                    .add(fwd.scale(0.58))
                    .add(right.scale(sideSign * 0.36));
        }
        ClientParticleHandler.spawnSparklerTip(tip.x, tip.y, tip.z, sparkler.getVariant(), firstPerson ? 8 : 6, firstPerson ? 0.95F : 1.05F);
    }
}
