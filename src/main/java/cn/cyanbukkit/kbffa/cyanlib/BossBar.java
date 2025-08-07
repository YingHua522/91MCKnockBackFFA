package cn.cyanbukkit.kbffa.cyanlib;

import net.minecraft.server.v1_8_R3.EntityWither;
import net.minecraft.server.v1_8_R3.PacketPlayOutEntityDestroy;
import net.minecraft.server.v1_8_R3.PacketPlayOutEntityMetadata;
import net.minecraft.server.v1_8_R3.PacketPlayOutEntityTeleport;
import net.minecraft.server.v1_8_R3.PacketPlayOutSpawnEntityLiving;
import org.bukkit.Location;
import org.bukkit.craftbukkit.v1_8_R3.CraftWorld;
import org.bukkit.craftbukkit.v1_8_R3.entity.CraftPlayer;
import org.bukkit.entity.Player;

public class BossBar {
    private String title;
    private EntityWither aWither;

    public BossBar(String title) {
        this.title = title;
    }

    public void addPlayer(Player player) {
        EntityWither wither = new EntityWither(((CraftPlayer)player).getHandle().world);
        Location location = getWitherLocation(player.getLocation());
        wither.setCustomName(this.title);
        wither.setInvisible(true);
        wither.setLocation(location.getX(), location.getY(), location.getZ(), 0.0f, 0.0f);
        PacketPlayOutSpawnEntityLiving packet = new PacketPlayOutSpawnEntityLiving(wither);
        ((CraftPlayer) player).getHandle().playerConnection.sendPacket(packet);
        aWither = wither;
    }

    public void removePlayer(Player player) {
        PacketPlayOutEntityDestroy packet = new PacketPlayOutEntityDestroy(aWither.getId());
        ((CraftPlayer) player).getHandle().playerConnection.sendPacket(packet);
        ((CraftWorld) player.getWorld()).getHandle().removeEntity(aWither);
    }

    public void setTitle(String titles, Player p) {
        if (this.title.equals(titles)) {
            return;
        }
        this.title = titles;
        CraftPlayer player = (CraftPlayer) p;
        if (player != null && player.isOnline()) {
            EntityWither entityWither = aWither;
            entityWither.setCustomName(title);
            PacketPlayOutEntityMetadata packet = new PacketPlayOutEntityMetadata(entityWither.getId(), entityWither.getDataWatcher(), true);
            player.getHandle().playerConnection.sendPacket(packet);
        }
    }

    public void setProgress(double progress, Player p) {
        CraftPlayer player = (CraftPlayer) p;
        if (player != null && player.isOnline()) {
            EntityWither entityWither = aWither;
            entityWither.setHealth((float) (progress * entityWither.getMaxHealth()));
            PacketPlayOutEntityMetadata packet = new PacketPlayOutEntityMetadata(entityWither.getId(), entityWither.getDataWatcher(), true);
            player.getHandle().playerConnection.sendPacket(packet);
        }
    }


    public void update(Player player) {
        Location location = getWitherLocation(player.getLocation());
        aWither.setLocation(location.getX(), location.getY(), location.getZ(), 0.0f, 0.0f);
        PacketPlayOutEntityTeleport packet = new PacketPlayOutEntityTeleport(aWither);
        ((CraftPlayer) player).getHandle().playerConnection.sendPacket(packet);
    }

    public Location getWitherLocation(Location location) {
        return location.clone().add(location.getDirection().multiply(30));
    }

}