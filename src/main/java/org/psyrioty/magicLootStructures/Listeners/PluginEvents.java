package org.psyrioty.magicLootStructures.Listeners;

import org.bukkit.event.EventHandler;
import org.bukkit.event.Listener;
import org.bukkit.event.world.LootGenerateEvent;
import org.bukkit.inventory.ItemStack;
import org.bukkit.loot.Lootable;
import org.psyrioty.magicLootStructures.Core.Objects.MagicLoot;
import org.psyrioty.magicLootStructures.MagicLootStructures;

import java.util.List;
import java.util.concurrent.ThreadLocalRandom;

public class PluginEvents implements Listener {
    @EventHandler
    public void onLootGenerate(LootGenerateEvent event) {
        if(event.isCancelled()){
            return;
        }
        String key = event.getLootTable().getKey().toString();
        for(MagicLoot magicLoot: MagicLootStructures.getPlugin().getMagicLoots()){
            if(magicLoot.getLootKey().equals(key)){
                addLoot(magicLoot, event.getLoot());
                return;
            }
        }
    }

    private void addLoot(MagicLoot magicLoot, List<ItemStack> loot){
        int random = (int) (Math.random() * 101);
        if(random > magicLoot.getChance()){
            return;
        }
        int amount = ThreadLocalRandom.current().nextInt(magicLoot.getMinAmount(), magicLoot.getMaxAmount() + 1);
        ItemStack itemStack = magicLoot.getItemStack().clone();
        itemStack.setAmount(amount);
        loot.add(itemStack);
    }
}
