package io.github.na3cy.fenrir.stats;

import java.util.Locale;
import net.minecraft.resources.ResourceLocation;
import net.minecraft.world.entity.ai.attributes.AttributeInstance;
import net.minecraft.world.entity.ai.attributes.AttributeModifier;

final class StatModifiers {
    private StatModifiers() {}

    static void apply(AttributeInstance instance, Stat stat, double bonus) {
        ResourceLocation modifierId = ResourceLocation.fromNamespaceAndPath("fenrir",
                "stat/" + stat.name().toLowerCase(Locale.ROOT));
        if (bonus > 0) {
            AttributeModifier modifier = new AttributeModifier(modifierId, bonus, AttributeModifier.Operation.ADD_VALUE);
            if (stat == Stat.VITALITY) {
                // Vanilla restores saved health before JOIN. Persist its maximum health bonus.
                instance.addOrReplacePermanentModifier(modifier);
            } else {
                instance.removeModifier(modifierId);
                instance.addTransientModifier(modifier);
            }
        } else {
            instance.removeModifier(modifierId);
        }
    }
}
