package com.yelf42.chonk.items;

import com.yelf42.chonk.entities.Catalyzer;
import net.minecraft.core.Direction;
import net.minecraft.core.Position;
import net.minecraft.stats.Stats;
import net.minecraft.world.InteractionHand;
import net.minecraft.world.InteractionResultHolder;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.entity.projectile.Projectile;
import net.minecraft.world.item.Item;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.item.ProjectileItem;
import net.minecraft.world.level.Level;

// TODO assets
public class CatalyzerItem extends Item implements ProjectileItem {
    public CatalyzerItem(Properties properties) {
        super(properties);
    }

    public InteractionResultHolder<ItemStack> use(Level level, Player player, InteractionHand interactionHand) {
        ItemStack itemStack = player.getItemInHand(interactionHand);
        // TODO sfx
        if (!level.isClientSide()) {
            Catalyzer catalyzer = new Catalyzer(level, player);
            catalyzer.setItem(itemStack);
            catalyzer.shootFromRotation(player, player.getXRot(), player.getYRot(), 0.0F, 1.5F, 1.0F);
            level.addFreshEntity(catalyzer);
        }

        player.getCooldowns().addCooldown(this, 100);
        player.awardStat(Stats.ITEM_USED.get(this));
        itemStack.consume(1, player);
        return InteractionResultHolder.sidedSuccess(itemStack, level.isClientSide());
    }

    public Projectile asProjectile(Level level, Position position, ItemStack itemStack, Direction direction) {
        Catalyzer catalyzer = new Catalyzer(level, position.x(), position.y(), position.z());
        catalyzer.setItem(itemStack);
        return catalyzer;
    }
}
