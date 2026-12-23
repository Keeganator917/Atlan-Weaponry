package keeganator.atlanweaponry.util;

import com.mojang.serialization.MapCodec;
import net.minecraft.core.Registry;
import net.minecraft.core.registries.BuiltInRegistries;
import net.minecraft.resources.Identifier;
import net.minecraft.world.entity.Entity;
import net.minecraft.world.entity.LivingEntity;
import net.minecraft.world.entity.projectile.Projectile;
import net.minecraft.world.level.storage.loot.LootContext;
import net.minecraft.world.level.storage.loot.parameters.LootContextParams;
import net.minecraft.world.level.storage.loot.predicates.LootItemCondition;

public record HasPoseidonsBlessingCondition() implements LootItemCondition {
    private static final Identifier EFFECT_ID = Identifier.fromNamespaceAndPath("atlanweaponry", "poseidons_blessing");

    public static final MapCodec<HasPoseidonsBlessingCondition> MAP_CODEC =
            MapCodec.unit(new HasPoseidonsBlessingCondition());

    public static void register() {
        Registry.register(BuiltInRegistries.LOOT_CONDITION_TYPE, Identifier.fromNamespaceAndPath("atlanweaponry", "has_poseidons_blessing"), MAP_CODEC);
    }

    @Override
    public MapCodec<HasPoseidonsBlessingCondition> codec() {
        return MAP_CODEC;
    }

    @Override
    public boolean test(LootContext context) {
        Entity attacker = context.getOptionalParameter(LootContextParams.ATTACKING_ENTITY);

        if (attacker == null
                && context.getOptionalParameter(LootContextParams.THIS_ENTITY) instanceof Projectile projectile) {
            attacker = projectile.getOwner();
        }

        return attacker instanceof LivingEntity living && BuiltInRegistries.MOB_EFFECT.get(EFFECT_ID).map(living::hasEffect).orElse(false);
    }
}