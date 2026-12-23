package fr.frostbreker.cavesandcliffs.event;

import fr.frostbreker.cavesandcliffs.entity.AxolotlEntity;
import net.minecraft.entity.Entity;
import net.minecraft.entity.ai.goal.NearestAttackableTargetGoal;
import net.minecraft.entity.monster.DrownedEntity;
import net.minecraft.entity.monster.GuardianEntity;
import net.minecraft.entity.projectile.PotionEntity;
import net.minecraft.potion.PotionUtils;
import net.minecraft.potion.Potions;
import net.minecraftforge.event.entity.EntityJoinWorldEvent;
import net.minecraftforge.event.entity.ProjectileImpactEvent;
import net.minecraftforge.eventbus.api.SubscribeEvent;

/** What vanilla mobs and potions do to axolotls. */
public final class MobEvents {
    private MobEvents() {
    }

    /** Drowned and guardians attack axolotls. */
    @SubscribeEvent
    public static void onJoin(EntityJoinWorldEvent event) {
        Entity entity = event.getEntity();
        if (event.getWorld().isClientSide) {
            return;
        }
        if (entity instanceof DrownedEntity) {
            DrownedEntity drowned = (DrownedEntity) entity;
            drowned.targetSelector.addGoal(3, new NearestAttackableTargetGoal<>(drowned, AxolotlEntity.class, true, false));
        } else if (entity instanceof GuardianEntity) {
            GuardianEntity guardian = (GuardianEntity) entity;
            guardian.targetSelector.addGoal(1, new NearestAttackableTargetGoal<>(guardian, AxolotlEntity.class, 10, true, false, target -> target.distanceToSqr(guardian) > 9.0D));
        }
    }

    /** A splash water bottle gives air to the axolotls around it. */
    @SubscribeEvent
    public static void onPotion(ProjectileImpactEvent event) {
        Entity entity = event.getEntity();
        if (entity.level.isClientSide || !(entity instanceof PotionEntity)) {
            return;
        }
        PotionEntity potion = (PotionEntity) entity;
        if (PotionUtils.getPotion(potion.getItem()) == Potions.WATER && PotionUtils.getMobEffects(potion.getItem()).isEmpty()) {
            for (AxolotlEntity axolotl : potion.level.getEntitiesOfClass(AxolotlEntity.class, potion.getBoundingBox().inflate(4.0D, 2.0D, 4.0D))) {
                axolotl.rehydrate();
            }
        }
    }
}
