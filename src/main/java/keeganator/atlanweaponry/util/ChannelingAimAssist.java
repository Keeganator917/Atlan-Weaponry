package keeganator.atlanweaponry.util;

import keeganator.atlanweaponry.AtlanWeaponryConfig;
import net.minecraft.world.entity.LivingEntity;
import net.minecraft.world.entity.OwnableEntity;
import net.minecraft.world.entity.decoration.ArmorStand;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.entity.projectile.arrow.AbstractArrow;
import net.minecraft.world.item.enchantment.Enchantments;
import net.minecraft.world.phys.Vec3;

public class ChannelingAimAssist {

    private static final double RANGE = AtlanWeaponryConfig.get().aimAssistRange;
    private static final double MIN_DOT = 0.94;
    private static final double STRENGTH = AtlanWeaponryConfig.get().aimAssistStrength;

    public static void tick(AbstractArrow projectile, boolean finishedFlying) {
        if (projectile.level().isClientSide() || !AtlanWeaponryConfig.get().channelingAimAssist) return;
        if (finishedFlying || projectile.isNoPhysics()) return;
        if (!(projectile.getOwner() instanceof Player owner)) return;

        boolean hasChanneling = projectile.getWeaponItem().getEnchantments().keySet().stream()
                .anyMatch(enchantment -> enchantment.is(Enchantments.CHANNELING));
        if (!hasChanneling) return;

        Vec3 velocity = projectile.getDeltaMovement();
        double speed = velocity.length();
        if (speed < 0.5) return;
        Vec3 direction = velocity.normalize();

        Vec3 bestDirection = null;
        double bestDot = MIN_DOT;
        for (LivingEntity target : projectile.level().getEntitiesOfClass(LivingEntity.class,
                projectile.getBoundingBox().inflate(RANGE), entity -> canTarget(owner, entity))) {
            Vec3 toTarget = target.getBoundingBox().getCenter().subtract(projectile.position());
            if (toTarget.length() > RANGE) continue;

            Vec3 targetDirection = toTarget.normalize();
            double dot = direction.dot(targetDirection);
            if (dot > bestDot && target.hasLineOfSight(projectile)) {
                bestDot = dot;
                bestDirection = targetDirection;
            }
        }
        if (bestDirection == null) return;

        Vec3 steered = direction.add(bestDirection.subtract(direction).scale(STRENGTH)).normalize();
        projectile.setDeltaMovement(steered.scale(speed));
        projectile.syncVelocity = true;
    }

    private static boolean canTarget(Player owner, LivingEntity target) {
        if (target == owner || !target.isAlive() || target.isSpectator() || target.isInvisible()) return false;
        if (target instanceof ArmorStand || owner.isAlliedTo(target)) return false;
        if (target instanceof OwnableEntity pet && pet.getOwner() == owner) return false;
        if (target instanceof Player other) return !other.isCreative() && owner.canHarmPlayer(other);
        return true;
    }

}
