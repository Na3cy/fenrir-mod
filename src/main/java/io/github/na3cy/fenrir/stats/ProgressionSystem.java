package io.github.na3cy.fenrir.stats;

import com.mojang.brigadier.arguments.IntegerArgumentType;
import com.mojang.brigadier.builder.LiteralArgumentBuilder;
import com.mojang.serialization.Codec;
import com.mojang.serialization.codecs.RecordCodecBuilder;
import java.util.Locale;
import net.fabricmc.fabric.api.attachment.v1.AttachmentRegistry;
import net.fabricmc.fabric.api.attachment.v1.AttachmentType;
import net.fabricmc.fabric.api.attachment.v1.AttachmentSyncPredicate;
import net.fabricmc.fabric.api.command.v2.CommandRegistrationCallback;
import net.fabricmc.fabric.api.entity.event.v1.ServerEntityCombatEvents;
import net.fabricmc.fabric.api.entity.event.v1.ServerPlayerEvents;
import net.fabricmc.fabric.api.networking.v1.ServerPlayConnectionEvents;
import net.minecraft.commands.CommandSourceStack;
import net.minecraft.commands.Commands;
import net.minecraft.commands.arguments.EntityArgument;
import net.minecraft.core.Holder;
import net.minecraft.network.chat.Component;
import net.minecraft.network.codec.ByteBufCodecs;
import net.minecraft.resources.ResourceLocation;
import net.minecraft.server.level.ServerPlayer;
import net.minecraft.world.entity.ai.attributes.Attribute;
import net.minecraft.world.entity.ai.attributes.AttributeInstance;
import net.minecraft.world.entity.ai.attributes.AttributeModifier;
import net.minecraft.world.entity.ai.attributes.Attributes;
import net.minecraft.world.entity.monster.Enemy;
import net.minecraft.world.entity.player.Player;

public final class ProgressionSystem {
    private static final Codec<Integer> NON_NEGATIVE = Codec.intRange(0, Integer.MAX_VALUE);
    private static final Codec<Progression> CODEC = RecordCodecBuilder.create(instance -> instance.group(
            Codec.intRange(1, Integer.MAX_VALUE).fieldOf("level").forGetter(Progression::level),
            NON_NEGATIVE.fieldOf("xp").forGetter(Progression::xp),
            NON_NEGATIVE.fieldOf("points").forGetter(Progression::points),
            NON_NEGATIVE.fieldOf("might").forGetter(Progression::might),
            NON_NEGATIVE.fieldOf("agility").forGetter(Progression::agility),
            NON_NEGATIVE.fieldOf("perception").forGetter(Progression::perception),
            NON_NEGATIVE.fieldOf("intellect").forGetter(Progression::intellect),
            NON_NEGATIVE.fieldOf("vitality").forGetter(Progression::vitality)
    ).apply(instance, Progression::new));

    private static final AttachmentType<Progression> STATE = AttachmentRegistry.create(id("progression"), builder -> builder
            .persistent(CODEC).initializer(() -> Progression.START).copyOnDeath()
            .syncWith(ByteBufCodecs.fromCodecWithRegistries(CODEC), AttachmentSyncPredicate.targetOnly()));

    private ProgressionSystem() {}

    public static Progression current(Player player) {
        return player.getAttachedOrElse(STATE, Progression.START);
    }

    public static void register() {
        ProgressionConfig config = ProgressionConfig.load();
        ServerPlayConnectionEvents.JOIN.register((handler, sender, server) -> apply(handler.player, config));
        ServerPlayerEvents.AFTER_RESPAWN.register((oldPlayer, newPlayer, alive) -> apply(newPlayer, config));
        ServerEntityCombatEvents.AFTER_KILLED_OTHER_ENTITY.register((world, attacker, killed, damage) -> {
            if (attacker instanceof ServerPlayer player && killed instanceof Enemy) {
                award(player, config.xpPerHostileKill(), config);
            }
        });
        CommandRegistrationCallback.EVENT.register((dispatcher, registry, environment) -> {
            LiteralArgumentBuilder<CommandSourceStack> root = Commands.literal("fenrir");
            root.then(Commands.literal("stats").executes(context -> {
                ServerPlayer player = context.getSource().getPlayerOrException();
                show(player, config);
                return 1;
            }));
            LiteralArgumentBuilder<CommandSourceStack> allocate = Commands.literal("allocate");
            for (Stat stat : Stat.values()) {
                allocate.then(Commands.literal(stat.name().toLowerCase(Locale.ROOT)).executes(context -> {
                    ServerPlayer player = context.getSource().getPlayerOrException();
                    Progression current = player.getAttachedOrCreate(STATE);
                    if (current.points() == 0) {
                        context.getSource().sendFailure(Component.literal("No unspent stat points."));
                        return 0;
                    }
                    player.setAttached(STATE, current.allocate(stat));
                    apply(player, config);
                    show(player, config);
                    return 1;
                }));
            }
            root.then(allocate);
            root.then(Commands.literal("grantxp").requires(source -> source.hasPermission(2))
                    .then(Commands.argument("player", EntityArgument.player())
                            .then(Commands.argument("amount", IntegerArgumentType.integer(1, 1_000_000)).executes(context -> {
                                ServerPlayer player = EntityArgument.getPlayer(context, "player");
                                award(player, IntegerArgumentType.getInteger(context, "amount"), config);
                                return 1;
                            }))));
            dispatcher.register(root);
        });
    }

    private static void award(ServerPlayer player, int amount, ProgressionConfig config) {
        Progression oldState = player.getAttachedOrCreate(STATE);
        Progression newState = oldState.gainXp(amount, config.xpPerLevel(), config.pointsPerLevel());
        player.setAttached(STATE, newState);
        if (newState.level() > oldState.level()) {
            player.sendSystemMessage(Component.literal("Mechanism: level " + newState.level() + "!"));
        }
    }

    private static void show(ServerPlayer player, ProgressionConfig config) {
        Progression state = player.getAttachedOrCreate(STATE);
        player.sendSystemMessage(Component.literal("Mechanism | Level " + state.level() + " | XP "
                + state.xp() + "/" + config.xpPerLevel() + " | Unspent points " + state.points()));
        for (Stat stat : Stat.values()) {
            player.sendSystemMessage(Component.literal(stat.name() + ": " + state.value(stat)));
        }
    }

    private static void apply(ServerPlayer player, ProgressionConfig config) {
        Progression state = player.getAttachedOrCreate(STATE);
        for (Stat stat : Stat.values()) {
            Holder<Attribute> attribute = switch (stat) {
                case MIGHT -> Attributes.ATTACK_DAMAGE;
                case AGILITY -> Attributes.MOVEMENT_SPEED;
                case PERCEPTION -> Attributes.ENTITY_INTERACTION_RANGE;
                case INTELLECT -> Attributes.LUCK;
                case VITALITY -> Attributes.MAX_HEALTH;
            };
            AttributeInstance instance = player.getAttribute(attribute);
            if (instance != null) {
                ResourceLocation modifierId = id("stat/" + stat.name().toLowerCase(Locale.ROOT));
                double bonus = state.value(stat) * config.bonuses().get(stat);
                instance.removeModifier(modifierId);
                if (bonus > 0) {
                    instance.addTransientModifier(new AttributeModifier(modifierId, bonus, AttributeModifier.Operation.ADD_VALUE));
                }
            }
        }
        if (player.getHealth() > player.getMaxHealth()) {
            player.setHealth(player.getMaxHealth());
        }
    }

    private static ResourceLocation id(String path) {
        return ResourceLocation.fromNamespaceAndPath("fenrir", path);
    }
}
