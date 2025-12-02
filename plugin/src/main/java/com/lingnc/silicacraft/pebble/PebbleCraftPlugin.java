package com.lingnc.silicacraft.pebble;

import com.lingnc.silicacraft.pebble.listener.PebbleImpactListener;
import com.lingnc.silicacraft.pebble.listener.PebbleThrowListener;
import com.lingnc.silicacraft.pebble.listener.RecipeUnlockListener;
import com.lingnc.silicacraft.pebble.recipe.PebbleRecipeRegistrar;
import org.bukkit.Bukkit;
import org.bukkit.command.Command;
import org.bukkit.command.CommandSender;
import org.bukkit.command.TabExecutor;
import org.bukkit.plugin.java.JavaPlugin;

import java.util.Collections;
import java.util.List;
import java.util.Locale;
import java.util.function.DoubleConsumer;
import java.util.function.DoubleSupplier;

public final class PebbleCraftPlugin extends JavaPlugin implements TabExecutor {

    public static final String PROJECTILE_TAG = "custom_pebble";
    private PebbleRecipeRegistrar recipeRegistrar;
    private double throwSpeed;
    private double throwCooldownSeconds;
    private static final double MIN_SPEED = 0.1d;
    private static final double MAX_SPEED = 6.0d;
    private static final double MIN_COOLDOWN = 0.0d;
    private static final double MAX_COOLDOWN = 5.0d;
    private static final double DEFAULT_SPEED = 2.6d;
    private static final double DEFAULT_COOLDOWN = 0.35d;

    @Override
    public void onEnable() {
        saveDefaultConfig();
        loadSettings();
        var pluginManager = Bukkit.getPluginManager();
        pluginManager.registerEvents(new PebbleThrowListener(this), this);
        pluginManager.registerEvents(new PebbleImpactListener(), this);
        recipeRegistrar = new PebbleRecipeRegistrar(this);
        recipeRegistrar.registerRecipes();
        pluginManager.registerEvents(new RecipeUnlockListener(), this);
        var command = getCommand("silicacraft");
        if (command != null) {
            command.setExecutor(this);
            command.setTabCompleter(this);
        }
        getLogger().info("SilicaCraft PebbleCraft enabled.");
    }

    @Override
    public void onDisable() {
        if (recipeRegistrar != null) {
            recipeRegistrar.unregisterRecipes();
        }
    }

    public double getThrowSpeed() {
        return throwSpeed;
    }

    public void setThrowSpeed(double speed) {
        this.throwSpeed = clampSpeed(speed);
        getConfig().set("throw-speed", this.throwSpeed);
        saveConfig();
    }

    public double getThrowCooldownSeconds() {
        return throwCooldownSeconds;
    }

    public void setThrowCooldownSeconds(double seconds) {
        this.throwCooldownSeconds = clampCooldown(seconds);
        getConfig().set("throw-cooldown-seconds", this.throwCooldownSeconds);
        saveConfig();
    }

    private void loadSettings() {
        this.throwSpeed = clampSpeed(getConfig().getDouble("throw-speed", DEFAULT_SPEED));
        this.throwCooldownSeconds = clampCooldown(getConfig().getDouble("throw-cooldown-seconds", DEFAULT_COOLDOWN));
    }

    private double clampSpeed(double speed) {
        if (Double.isNaN(speed) || Double.isInfinite(speed)) {
            return DEFAULT_SPEED;
        }
        return Math.max(MIN_SPEED, Math.min(MAX_SPEED, speed));
    }

    private double clampCooldown(double cooldown) {
        if (Double.isNaN(cooldown) || Double.isInfinite(cooldown)) {
            return DEFAULT_COOLDOWN;
        }
        return Math.max(MIN_COOLDOWN, Math.min(MAX_COOLDOWN, cooldown));
    }

    @Override
    public boolean onCommand(CommandSender sender, Command command, String label, String[] args) {
        if (!command.getName().equalsIgnoreCase("silicacraft")) {
            return false;
        }

        if (args.length == 0) {
            sender.sendMessage("用法: /" + label + " pebble <speed|cooldown> [数值]");
            return true;
        }

        String category = args[0].toLowerCase(Locale.ROOT);
        if ("pebble".equals(category)) {
            return handlePebbleCommand(sender, label, args);
        }

        sender.sendMessage("未知分类: " + args[0]);
        sender.sendMessage("当前可用分类: pebble");
        return true;
    }

    @Override
    public List<String> onTabComplete(CommandSender sender, Command command, String alias, String[] args) {
        if (!command.getName().equalsIgnoreCase("silicacraft")) {
            return Collections.emptyList();
        }
        if (args.length == 1) {
            return List.of("pebble");
        }
        if (args.length == 2 && "pebble".equalsIgnoreCase(args[0])) {
            return List.of("speed", "cooldown");
        }
        if (args.length == 3 && "pebble".equalsIgnoreCase(args[0])) {
            if ("speed".equalsIgnoreCase(args[1])) {
                return List.of(String.valueOf(getThrowSpeed()));
            }
            if ("cooldown".equalsIgnoreCase(args[1])) {
                return List.of(String.valueOf(getThrowCooldownSeconds()));
            }
        }
        return Collections.emptyList();
    }

    private boolean handlePebbleCommand(CommandSender sender, String label, String[] args) {
        if (args.length == 1) {
            sender.sendMessage("Pebble 子命令: speed, cooldown");
            sender.sendMessage("用法: /" + label + " pebble <speed|cooldown> [数值]");
            return true;
        }

        String action = args[1].toLowerCase(Locale.ROOT);
        return switch (action) {
            case "speed" -> handlePebbleValueCommand(
                    sender,
                    label,
                    args,
                    "speed",
                    MIN_SPEED,
                    MAX_SPEED,
                    this::getThrowSpeed,
                    this::setThrowSpeed,
                    "石子投掷速度",
                    "silicacraft.pebble.speed"
            );
            case "cooldown" -> handlePebbleValueCommand(
                    sender,
                    label,
                    args,
                    "cooldown",
                    MIN_COOLDOWN,
                    MAX_COOLDOWN,
                    this::getThrowCooldownSeconds,
                    this::setThrowCooldownSeconds,
                    "石子冷却时间 (秒)",
                    "silicacraft.pebble.cooldown"
            );
            default -> {
                sender.sendMessage("未知 Pebble 动作: " + args[1]);
                sender.sendMessage("当前支持动作: speed, cooldown");
                yield true;
            }
        };
    }

    private boolean handlePebbleValueCommand(CommandSender sender,
                                             String label,
                                             String[] args,
                                             String action,
                                             double min,
                                             double max,
                                             DoubleSupplier getter,
                                             DoubleConsumer setter,
                                             String displayName,
                                             String permission) {
        if (args.length == 2) {
            sender.sendMessage("当前" + displayName + ": " + formatDouble(getter.getAsDouble()));
            sender.sendMessage("使用 /" + label + " pebble " + action + " <数值> 调整 (" + min + " - " + max + ")");
            return true;
        }

        if (!sender.hasPermission(permission)) {
            sender.sendMessage("你没有权限调整此参数。");
            return true;
        }

        double value;
        try {
            value = Double.parseDouble(args[2]);
        } catch (NumberFormatException ex) {
            sender.sendMessage("请输入有效的数字。示例: /" + label + " pebble " + action + " " + formatDouble(getter.getAsDouble()));
            return true;
        }

        setter.accept(value);
        sender.sendMessage(displayName + "已设置为: " + formatDouble(getter.getAsDouble()));
        return true;
    }

    private String formatDouble(double value) {
        return String.format(Locale.US, "%.3f", value);
    }
}
