package net.astralya.hexalia.block;

import java.util.*;
import net.minecraft.core.BlockPos;
import net.minecraft.core.HolderLookup;
import net.minecraft.nbt.*;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.world.level.saveddata.SavedData;

/** Each dimension owns its index. Positions refer to lower halves only. */
public final class GatewayRegistry extends SavedData {
  record Group(UUID owner, int affinity) {}
  private final Map<Group, Set<BlockPos>> groups = new HashMap<>();
  private final Map<BlockPos, Group> positions = new HashMap<>();

  public static GatewayRegistry get(ServerLevel level) {
    return level.getDataStorage().computeIfAbsent(
        new Factory<>(GatewayRegistry::new, GatewayRegistry::load, null), "hexalia_veilroot_gateways");
  }

  public void register(BlockPos pos, UUID owner, int affinity) {
    Group group = new Group(owner, affinity);
    if (group.equals(positions.get(pos))) return;
    remove(pos);
    positions.put(pos.immutable(), group);
    groups.computeIfAbsent(group, ignored -> new HashSet<>()).add(pos.immutable());
    setDirty();
  }

  public void remove(BlockPos pos) {
    Group group = positions.remove(pos);
    if (group == null) return;
    Set<BlockPos> members = groups.get(group);
    members.remove(pos);
    if (members.isEmpty()) groups.remove(group);
    setDirty();
  }

  void removeIfMatching(BlockPos pos, UUID owner, int affinity) {
    if (new Group(owner, affinity).equals(positions.get(pos))) remove(pos);
  }

  List<BlockPos> members(UUID owner, int affinity) {
    return List.copyOf(groups.getOrDefault(new Group(owner, affinity), Set.of()));
  }

  private static GatewayRegistry load(CompoundTag data, HolderLookup.Provider registries) {
    GatewayRegistry registry = new GatewayRegistry();
    for (Tag entry : data.getList("Gateways", Tag.TAG_COMPOUND)) {
      CompoundTag tag = (CompoundTag) entry;
      registry.register(BlockPos.of(tag.getLong("Pos")), tag.getUUID("Owner"), tag.getInt("Affinity"));
    }
    return registry;
  }

  @Override
  public CompoundTag save(CompoundTag data, HolderLookup.Provider registries) {
    ListTag list = new ListTag();
    positions.forEach((pos, group) -> {
      CompoundTag tag = new CompoundTag();
      tag.putLong("Pos", pos.asLong());
      tag.putUUID("Owner", group.owner());
      tag.putInt("Affinity", group.affinity());
      list.add(tag);
    });
    data.put("Gateways", list);
    return data;
  }
}
