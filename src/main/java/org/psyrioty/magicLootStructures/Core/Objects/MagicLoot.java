package org.psyrioty.magicLootStructures.Core.Objects;

import org.bukkit.inventory.ItemStack;

public class MagicLoot {

    String lootKey;
    ItemStack itemStack;
    int chance;
    int minAmount, maxAmount;
    String id;
    public MagicLoot(
            String lootKey,
            ItemStack itemStack,
            int chance,
            int minAmount, int maxAmount,
            String id
    ){
        this.lootKey = lootKey;
        this.itemStack = itemStack;
        this.chance = chance;
        this.minAmount = minAmount;
        this.maxAmount = maxAmount;
        this.id = id;
    }

    public int getChance() {
        return chance;
    }

    public int getMaxAmount() {
        return maxAmount;
    }

    public int getMinAmount() {
        return minAmount;
    }

    public ItemStack getItemStack() {
        return itemStack;
    }

    public String getLootKey() {
        return lootKey;
    }

    public String getId() {
        return id;
    }
}
