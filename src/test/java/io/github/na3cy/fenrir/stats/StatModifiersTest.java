package io.github.na3cy.fenrir.stats;

import net.minecraft.SharedConstants;
import net.minecraft.core.RegistryAccess;
import net.minecraft.core.registries.BuiltInRegistries;
import net.minecraft.nbt.NbtOps;
import net.minecraft.resources.RegistryOps;
import net.minecraft.server.Bootstrap;
import net.minecraft.world.entity.ai.attributes.AttributeInstance;
import net.minecraft.world.entity.ai.attributes.AttributeMap;
import net.minecraft.world.entity.ai.attributes.AttributeSupplier;
import net.minecraft.world.entity.ai.attributes.Attributes;

/** Checks Minecraft's attribute save/load path without starting a game. */
public final class StatModifiersTest {
    private StatModifiersTest() {}

    public static void main(String[] args) {
        SharedConstants.tryDetectVersion();
        Bootstrap.bootStrap();

        AttributeSupplier defaults = AttributeSupplier.builder()
                .add(Attributes.MAX_HEALTH, 20.0).add(Attributes.ATTACK_DAMAGE, 1.0).build();
        AttributeMap beforeLogout = new AttributeMap(defaults);
        StatModifiers.apply(beforeLogout.getInstance(Attributes.MAX_HEALTH), Stat.VITALITY, 10.0);
        StatModifiers.apply(beforeLogout.getInstance(Attributes.ATTACK_DAMAGE), Stat.MIGHT, 0.25);
        check(beforeLogout.getValue(Attributes.MAX_HEALTH) == 30.0, "Vitality increases maximum health");

        // Vanilla loads packed attributes before restoring saved health and before JOIN.
        var ops = RegistryOps.create(NbtOps.INSTANCE, RegistryAccess.fromRegistryOfRegistries(BuiltInRegistries.REGISTRY));
        var saved = AttributeInstance.Packed.LIST_CODEC.encodeStart(ops, beforeLogout.pack()).getOrThrow();
        AttributeMap afterLogin = new AttributeMap(defaults);
        afterLogin.apply(AttributeInstance.Packed.LIST_CODEC.parse(ops, saved).getOrThrow());
        check(afterLogin.getValue(Attributes.MAX_HEALTH) == 30.0,
                "30 saved health must fit within maximum health before JOIN");
        check(afterLogin.getValue(Attributes.ATTACK_DAMAGE) == 1.0, "Might stays transient");

        AttributeInstance health = afterLogin.getInstance(Attributes.MAX_HEALTH);
        StatModifiers.apply(health, Stat.VITALITY, 10.0);
        check(health.getValue() == 30.0, "JOIN does not stack the saved Vitality bonus");
        StatModifiers.apply(health, Stat.VITALITY, 5.0);
        check(health.getValue() == 25.0, "changed bonus replaces the saved value");
        StatModifiers.apply(health, Stat.VITALITY, 0);
        AttributeMap afterReset = new AttributeMap(defaults);
        afterReset.apply(afterLogin.pack());
        check(afterReset.getValue(Attributes.MAX_HEALTH) == 20.0, "zero bonus clears persisted Vitality");
        System.out.println("Stat modifier checks passed");
    }

    private static void check(boolean result, String description) {
        if (!result) {
            throw new AssertionError(description);
        }
    }
}
