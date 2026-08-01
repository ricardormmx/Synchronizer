package dev.ricardorm.synchronizer.utils;

import net.kyori.adventure.text.Component;
import net.kyori.adventure.text.minimessage.MiniMessage;
import net.kyori.adventure.text.minimessage.tag.resolver.TagResolver;
import net.kyori.adventure.text.minimessage.tag.standard.StandardTags;
import org.bukkit.*;
import org.bukkit.inventory.ItemStack;
import org.bukkit.potion.PotionEffect;
import org.bukkit.util.io.BukkitObjectInputStream;
import org.bukkit.util.io.BukkitObjectOutputStream;
import org.yaml.snakeyaml.external.biz.base64Coder.Base64Coder;

import java.io.ByteArrayInputStream;
import java.io.ByteArrayOutputStream;
import java.io.IOException;
import java.io.ObjectInputStream;
import java.util.ArrayList;
import java.util.Arrays;
import java.util.List;

public class Utils {

    private static final MiniMessage SAFE_TAG_RESOLVER = MiniMessage.builder()
            .tags(TagResolver.builder()
                    .resolver(StandardTags.color())
                    .resolver(StandardTags.gradient())
                    .resolver(StandardTags.decorations())
                    .build())
            .build();

    private Utils() {
        throw new IllegalStateException("Utility class");
    }

    public static Component colorizeUnsafe(String s) {
        return MiniMessage.miniMessage().deserialize(s);
    }

    public static Component colorize(String s) {
        return SAFE_TAG_RESOLVER.deserialize(s);
    }

    public static MiniMessage getSafeTagResolver() {
        return SAFE_TAG_RESOLVER;
    }

    public static List<String> replace(List<String> strings, String target, String replacement) {
        List<String> list = new ArrayList<>();
        for (String s : strings)
            list.add(replace(s, target, replacement));
        return list;
    }

    public static String replace(String string, String target, String replacement) {
        return string.replace(target, replacement);
    }

    public static List<String> applyReplacements(List<String> lines, String... replacements) {
        List<String> result = new ArrayList<>();
        String line, target, replacement;
        for (int i = 0; i < lines.size(); i++) {
            line = lines.get(i);
            for (int j = 0; j < replacements.length; j += 2) {
                target = replacements[j];
                replacement = (j + 1 < replacements.length) ? replacements[j + 1] : "";
                line = line.replace(target, replacement);
            }
            result.add(line);
        }
        return result;
    }

    public static String locationToString(Location l) {
        return l.getWorld().getName() + "," + l.getBlockX() + "," + l.getBlockY() + "," + l.getBlockZ();
    }

    public static ItemStack[] deserializeItems(byte[] data) {
        if (data == null || data.length == 0)
            return null;
        return ItemStack.deserializeItemsFromBytes(data);
    }

    public static byte[] serializeItems(ItemStack[] items) {
        if (items == null || items.length == 0)
            return new byte[0];
        return ItemStack.serializeItemsAsBytes(items);
    }

    public static ItemStack deserializeItem(byte[] data) {
        if (data == null || data.length == 0)
            return null;
        return ItemStack.deserializeBytes(data);
    }

    public static byte[] serializeItem(ItemStack item) {
        if (item == null || item.getType().isAir())
            return new byte[0];
        return item.serializeAsBytes();
    }

    public static byte[] serializePotionEffects(List<PotionEffect> list) {
        if (list == null || list.isEmpty())
            return new byte[0];
        try {
            ByteArrayOutputStream outputStream = new ByteArrayOutputStream();
            BukkitObjectOutputStream dataOutput = new BukkitObjectOutputStream(outputStream);
            dataOutput.writeInt(list.size());
            for (PotionEffect effect : list)
                dataOutput.writeObject(effect);
            dataOutput.close();
            return outputStream.toByteArray();
        } catch (Exception e) {
            return null;
        }
    }

    public static List<PotionEffect> deserializePotionEffects(byte[] data) {
        if (data == null || data.length == 0)
            return new ArrayList<>();
        try {
            ByteArrayInputStream inputStream = new ByteArrayInputStream(data);
            BukkitObjectInputStream dataInput = new BukkitObjectInputStream(inputStream);
            PotionEffect[] effects = new PotionEffect[dataInput.readInt()];
            for (int i = 0; i < effects.length; i++)
                effects[i] = (PotionEffect) dataInput.readObject();
            dataInput.close();
            return new ArrayList<>(Arrays.asList(effects));
        } catch (Exception e) {
            return new ArrayList<>();
        }
    }

}
