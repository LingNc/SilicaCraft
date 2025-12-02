package com.lingnc.silicacraft.pebble.listener;

import org.bukkit.entity.LivingEntity;
import org.bukkit.entity.Projectile;
import org.bukkit.entity.Snowball;
import org.bukkit.event.EventHandler;
import org.bukkit.event.Listener;
import org.bukkit.event.entity.ProjectileHitEvent;
import org.bukkit.projectiles.ProjectileSource;

import com.lingnc.silicacraft.pebble.PebbleCraftPlugin;

public class PebbleImpactListener implements Listener {

    private static final double DAMAGE = 2.0d;

    @EventHandler(ignoreCancelled = true)
    public void onProjectileImpact(ProjectileHitEvent event) {
        Projectile projectile = event.getEntity();
        if (!(projectile instanceof Snowball snowball)) {
            return;
        }
        if (!snowball.getScoreboardTags().contains(PebbleCraftPlugin.PROJECTILE_TAG)) {
            return;
        }

        if (event.getHitEntity() instanceof LivingEntity living) {
            ProjectileSource source = snowball.getShooter();
            if (source instanceof LivingEntity shooter) {
                living.damage(DAMAGE, shooter);
            } else {
                living.damage(DAMAGE);
            }
        }
    }
}
