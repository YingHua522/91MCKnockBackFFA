/*
 * Decompiled with CFR 0.152.
 * 
 * Could not load the following classes:
 *  org.bukkit.Bukkit
 *  org.bukkit.entity.Player
 */
package cn.cyanbukkit.kbffa.cyanlib;

import org.bukkit.Bukkit;
import org.bukkit.entity.Player;

import java.lang.reflect.Field;
import java.lang.reflect.Method;

public class ActionBarUtils {
    public static boolean works;
    public static String nmsver;
    private static Class<?> classCraftPlayer;
    private static Class<?> classPacketChat;
    private static Class<?> classPacket;
    private static Class<?> classChatSerializer;
    private static Class<?> classIChatComponent;
    private static Method methodSeralizeString;
    private static Class<?> classChatComponentText;
    private static Method methodGetHandle;
    private static Class<?> classEntityPlayer;
    private static Field fieldConnection;
    private static Class<?> classPlayerConnection;
    private static Method methodSendPacket;

    public static void sendActionBar(Player player, String message) {
        if (!works) {
            return;
        }
        try {
            Object ppoc;
            Object p = classCraftPlayer.cast(player);
            if (nmsver.equalsIgnoreCase("v1_8_R1") || nmsver.equalsIgnoreCase("v1_7_")) {
                Object cbc = classIChatComponent.cast(methodSeralizeString.invoke(classChatSerializer, "{\"text\": \"" + message + "\"}"));
                ppoc = classPacketChat.getConstructor(classIChatComponent, Byte.TYPE).newInstance(cbc, (byte)2);
            } else {
                Object o = classChatComponentText.getConstructor(String.class).newInstance(message);
                ppoc = classPacketChat.getConstructor(classIChatComponent, Byte.TYPE).newInstance(o, (byte)2);
            }
            Object h = methodGetHandle.invoke(p, new Object[0]);
            Object pc = fieldConnection.get(h);
            methodSendPacket.invoke(pc, ppoc);
        }
        catch (Exception ex) {
            ex.printStackTrace();
            works = false;
        }
    }

    public static void sendActionBarToAllPlayers(String message) {
        for (Player p : Bukkit.getOnlinePlayers()) {
            ActionBarUtils.sendActionBar(p, message);
        }
    }

    static {
        try {
            nmsver = Bukkit.getServer().getClass().getPackage().getName().split("\\.")[3];
            classCraftPlayer = Class.forName("org.bukkit.craftbukkit." + nmsver + ".entity.CraftPlayer");
            classPacketChat = Class.forName("net.minecraft.server." + nmsver + ".PacketPlayOutChat");
            classPacket = Class.forName("net.minecraft.server." + nmsver + ".Packet");
            if (nmsver.equalsIgnoreCase("v1_8_R1") || nmsver.equalsIgnoreCase("v1_7_")) {
                classChatSerializer = Class.forName("net.minecraft.server." + nmsver + ".ChatSerializer");
                classIChatComponent = Class.forName("net.minecraft.server." + nmsver + ".IChatBaseComponent");
                methodSeralizeString = classChatSerializer.getDeclaredMethod("a", String.class);
            } else {
                classChatComponentText = Class.forName("net.minecraft.server." + nmsver + ".ChatComponentText");
                classIChatComponent = Class.forName("net.minecraft.server." + nmsver + ".IChatBaseComponent");
            }
            methodGetHandle = classCraftPlayer.getDeclaredMethod("getHandle", new Class[0]);
            classEntityPlayer = Class.forName("net.minecraft.server." + nmsver + ".EntityPlayer");
            fieldConnection = classEntityPlayer.getDeclaredField("playerConnection");
            classPlayerConnection = Class.forName("net.minecraft.server." + nmsver + ".PlayerConnection");
            methodSendPacket = classPlayerConnection.getDeclaredMethod("sendPacket", classPacket);
            works = true;
        }
        catch (Exception e) {
            works = false;
        }
    }
}

