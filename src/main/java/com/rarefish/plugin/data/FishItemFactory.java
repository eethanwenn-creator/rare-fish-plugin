package com.rarefish.plugin.data;

import org.bukkit.ChatColor;
import org.bukkit.Material;
import org.bukkit.NamespacedKey;
import org.bukkit.inventory.ItemStack;
import org.bukkit.inventory.meta.ItemMeta;
import org.bukkit.persistence.PersistentDataType;
import org.bukkit.plugin.java.JavaPlugin;

import java.util.ArrayList;
import java.util.List;

public class FishItemFactory {

    private final NamespacedKey fishIdKey;

    public FishItemFactory(JavaPlugin plugin) {
        this.fishIdKey = new NamespacedKey(plugin, "rarefish_id");
    }

    public ItemStack build(FishSpecies species) {
        Material material = switch (species.rarity()) {
            case COMMON, UNCOMMON -> Material.COD;
            case RARE -> Material.SALMON;
            case EPIC -> Material.TROPICAL_FISH;
            case LEGENDARY, MYTHIC -> Material.PUFFERFISH;
        };

        ItemStack item = new ItemStack(material);
        ItemMeta meta = item.getItemMeta();
        meta.setDisplayName(ChatColor.translateAlternateColorCodes('&', species.displayName()));

        List<String> lore = new ArrayList<>();
        lore.add(ChatColor.GRAY + "Rarity: " + ChatColor.translateAlternateColorCodes('&', species.rarity().color())
                + species.rarity().name());
        lore.add(ChatColor.GRAY + "Value: " + ChatColor.GOLD + (int) species.value() + " coins");
        meta.setLore(lore);

        meta.getPersistentDataContainer().set(fishIdKey, PersistentDataType.STRING, species.id());
        item.setItemMeta(meta);
        return item;
    }

    public String readFishId(ItemStack item) {
        if (item == null || !item.hasItemMeta()) return null;
        return item.getItemMeta().getPersistentDataContainer().get(fishIdKey, PersistentDataType.STRING);
    }
}
