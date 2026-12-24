package net.astralya.hexalia.item.custom;

import java.util.List;
import java.util.Set;
import net.astralya.hexalia.component.ModComponents;
import net.astralya.hexalia.component.item.IdolBinding;
import net.astralya.hexalia.gameplay.enchantedplant.WaylockField;
import net.astralya.hexalia.item.ModItems;
import net.minecraft.ChatFormatting;
import net.minecraft.core.particles.ParticleTypes;
import net.minecraft.network.chat.Component;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.server.level.ServerPlayer;
import net.minecraft.sounds.SoundEvents;
import net.minecraft.sounds.SoundSource;
import net.minecraft.world.InteractionHand;
import net.minecraft.world.InteractionResult;
import net.minecraft.world.InteractionResultHolder;
import net.minecraft.world.entity.LivingEntity;
import net.minecraft.world.entity.Pose;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.item.Item;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.item.ItemUtils;
import net.minecraft.world.item.TooltipFlag;
import net.minecraft.world.level.Level;
import net.minecraft.world.phys.Vec3;

public final class PlayerIdolItem extends Item {
  public PlayerIdolItem(Properties properties) {
    super(properties);
  }

  @Override
  public boolean isFoil(ItemStack stack) {
    return stack.has(ModComponents.IDOL_BINDING.get());
  }

  @Override
  public void appendHoverText(
      ItemStack stack, TooltipContext context, List<Component> tooltip, TooltipFlag flag) {
    IdolBinding binding = stack.get(ModComponents.IDOL_BINDING.get());
    if (binding != null) {
      tooltip.add(
          Component.translatable(
                  "tooltip.hexalia.idol_binding",
                  Component.literal(binding.name()).withStyle(ChatFormatting.GOLD))
              .withStyle(ChatFormatting.GRAY));
    }
  }

  @Override
  public InteractionResult interactLivingEntity(
      ItemStack stack, Player player, LivingEntity target, InteractionHand hand) {
    if (!stack.is(ModItems.SILK_IDOL.get())
        || !player.isShiftKeyDown()
        || !(target instanceof Player other)
        || target == player
        || !target.isAlive()
        || stack.has(ModComponents.IDOL_BINDING.get())) {
      return InteractionResult.PASS;
    }
    if (player.level() instanceof ServerLevel level) {
      // Creative interactions can supply a copy of the held stack.
      ItemStack held = player.getItemInHand(hand);
      ItemStack idol = held.getCount() == 1 ? held : held.split(1);
      idol.set(
          ModComponents.IDOL_BINDING.get(),
          new IdolBinding(other.getUUID(), other.getGameProfile().getName()));
      if (idol != held) player.getInventory().placeItemBackInInventory(idol);
      level.sendParticles(
          ParticleTypes.ENCHANT,
          target.getX(),
          target.getY(0.6),
          target.getZ(),
          8,
          0.3,
          0.4,
          0.3,
          0.3);
      level.playSound(
          null,
          target.blockPosition(),
          SoundEvents.AMETHYST_BLOCK_CHIME,
          SoundSource.PLAYERS,
          0.5F,
          1.3F);
    }
    return InteractionResult.sidedSuccess(player.level().isClientSide);
  }

  @Override
  public InteractionResultHolder<ItemStack> use(Level level, Player player, InteractionHand hand) {
    ItemStack stack = player.getItemInHand(hand);
    if (!stack.is(ModItems.WARPING_IDOL.get())) return InteractionResultHolder.pass(stack);
    if (!(player instanceof ServerPlayer user)) return InteractionResultHolder.success(stack);

    ServerLevel server = user.serverLevel();
    IdolBinding binding = stack.get(ModComponents.IDOL_BINDING.get());
    if (binding == null) return fail(user, stack, "message.hexalia.idol_unbound");
    ServerPlayer target = server.getServer().getPlayerList().getPlayer(binding.uuid());
    if (target == null || target.hasDisconnected() || !target.isAlive() || target.isRemoved()) {
      return fail(user, stack, "message.hexalia.idol_unavailable");
    }
    if (target.level() != server) return fail(user, stack, "message.hexalia.idol_dimension");

    Vec3 destination = WaylockField.safeLanding(server, user, target.blockPosition());
    Vec3 origin = user.position();
    if (destination == null || !teleport(server, user, origin, destination)) {
      return fail(user, stack, "message.hexalia.idol_unsafe");
    }

    user.resetFallDistance();
    server.sendParticles(
        ParticleTypes.PORTAL, origin.x, origin.y + 1, origin.z, 24, 0.3, 0.5, 0.3, 0.4);
    server.sendParticles(
        ParticleTypes.PORTAL, user.getX(), user.getY(0.5), user.getZ(), 24, 0.3, 0.5, 0.3, 0.4);
    server.playSound(
        null, user.blockPosition(), SoundEvents.ENDERMAN_TELEPORT, SoundSource.PLAYERS, 1.0F, 1.0F);
    if (user.getAbilities().instabuild) return InteractionResultHolder.consume(stack);
    ItemStack silkIdol = new ItemStack(ModItems.SILK_IDOL.get());
    silkIdol.set(ModComponents.IDOL_BINDING.get(), binding);
    return InteractionResultHolder.consume(ItemUtils.createFilledResult(stack, user, silkIdol));
  }

  private static boolean teleport(ServerLevel level, ServerPlayer user, Vec3 origin, Vec3 pos) {
    if (origin.equals(pos)) return false;
    // A crawling or swimming player may stand up immediately after arriving.
    if (user.getPose() != Pose.STANDING
        && !level.noCollision(user, user.getDimensions(Pose.STANDING).makeBoundingBox(pos))) {
      return false;
    }
    return user.teleportTo(level, pos.x, pos.y, pos.z, Set.of(), user.getYRot(), user.getXRot())
        && user.level() == level
        && user.position().distanceToSqr(pos) < 1.0E-6;
  }

  private static InteractionResultHolder<ItemStack> fail(
      Player player, ItemStack stack, String key) {
    player.displayClientMessage(Component.translatable(key), true);
    return InteractionResultHolder.fail(stack);
  }
}
