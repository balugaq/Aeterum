package me.figgnus.aeterum.utils;

import org.bukkit.Material;
import org.bukkit.NamespacedKey;
import org.bukkit.Particle;
import org.bukkit.Registry;
import org.bukkit.attribute.Attribute;
import org.bukkit.attribute.AttributeInstance;
import org.bukkit.enchantments.Enchantment;
import org.bukkit.entity.EntityType;
import org.bukkit.entity.LivingEntity;
import org.bukkit.inventory.ItemFlag;
import org.bukkit.potion.PotionEffect;
import org.bukkit.potion.PotionEffectType;
import org.bukkit.potion.PotionType;

import java.lang.reflect.Field;
import java.lang.reflect.Method;

/**
 * 版本兼容工具：属性、药水效果、药水类型与附魔在运行时通过 {@link Registry} 按 key 解析；
 * 没有注册表的枚举常量（ItemFlag / Particle / EntityType）则按字段名反射读取。
 *
 * <p>本插件按 1.20.4 API 编译，但运行在更高版本的服务端上。旧常量</p>
 * <ul>
 *     <li>{@code Attribute.GENERIC_*}</li>
 *     <li>{@code PotionEffectType.JUMP / DAMAGE_RESISTANCE / INCREASE_DAMAGE / FAST_DIGGING}</li>
 *     <li>{@code PotionType.SPEED}</li>
 *     <li>{@code Enchantment.DURABILITY / WATER_WORKER / OXYGEN}</li>
 *     <li>{@code ItemFlag.HIDE_POTION_EFFECTS}、{@code Particle.SPELL / SPELL_WITCH / SMOKE_LARGE / VILLAGER_HAPPY}、{@code EntityType.FIREWORK}</li>
 * </ul>
 * <p>在 1.20.5+ / 1.21.3+ 中已被重命名或移除，直接引用会在运行时抛出 {@link NoSuchFieldError}。
 * 因此这里不再引用任何已废弃的静态常量，而是先按新名称查找，找不到时再回退到旧版本名称。</p>
 */
public final class CompatUtils {

    // 属性：1.21.2+ 的 key 为 max_health / movement_speed / jump_strength，旧版本为 generic.* / horse.*
    public static final Attribute MAX_HEALTH = attribute("max_health", "generic.max_health");
    public static final Attribute MOVEMENT_SPEED = attribute("movement_speed", "generic.movement_speed");
    public static final Attribute JUMP_STRENGTH = attribute("jump_strength", "horse.jump_strength");

    // 药水效果：Registry.EFFECT 的 key 在 1.20.4 与 1.21.x 中一致（均为原版名称）
    public static final PotionEffectType SPEED = effect("speed");
    public static final PotionEffectType FIRE_RESISTANCE = effect("fire_resistance");
    public static final PotionEffectType NIGHT_VISION = effect("night_vision");
    public static final PotionEffectType INVISIBILITY = effect("invisibility");
    public static final PotionEffectType BLINDNESS = effect("blindness");
    public static final PotionEffectType WEAKNESS = effect("weakness");
    public static final PotionEffectType POISON = effect("poison");
    public static final PotionEffectType REGENERATION = effect("regeneration");
    public static final PotionEffectType SATURATION = effect("saturation");
    public static final PotionEffectType DOLPHINS_GRACE = effect("dolphins_grace");
    public static final PotionEffectType LEVITATION = effect("levitation");
    public static final PotionEffectType LUCK = effect("luck");
    public static final PotionEffectType JUMP_BOOST = effect("jump_boost");
    public static final PotionEffectType RESISTANCE = effect("resistance");
    public static final PotionEffectType STRENGTH = effect("strength");
    public static final PotionEffectType HASTE = effect("haste");

    // 药水类型：PotionType.SPEED 在 1.20.5+ 已更名为 SWIFTNESS，key 一直为 swiftness
    public static final PotionType POTION_SWIFTNESS = potionType("swiftness", "SPEED");
    public static final PotionType POTION_SLOW_FALLING = potionType("slow_falling", "SLOW_FALLING");

    // 附魔：1.21+ 移除了 DURABILITY / WATER_WORKER / OXYGEN，key 在原版注册表中一直未变
    public static final Enchantment UNBREAKING = enchantment("unbreaking");
    public static final Enchantment AQUA_AFFINITY = enchantment("aqua_affinity");
    public static final Enchantment RESPIRATION = enchantment("respiration");
    public static final Enchantment RIPTIDE = enchantment("riptide");
    public static final Enchantment IMPALING = enchantment("impaling");
    public static final Enchantment MENDING = enchantment("mending");

    // 物品标记：1.20.5+ 移除了 ItemFlag.HIDE_POTION_EFFECTS（由 HIDE_ADDITIONAL_TOOLTIP 取代），旧版本回退到原名
    public static final ItemFlag HIDE_POTION_EFFECTS = staticConstant(ItemFlag.class, "HIDE_ADDITIONAL_TOOLTIP", "HIDE_POTION_EFFECTS");

    // 粒子：1.20.5+ 将以下粒子重命名为原版名称（如 SPELL_WITCH -> WITCH）
    public static final Particle LARGE_SMOKE = staticConstant(Particle.class, "LARGE_SMOKE", "SMOKE_LARGE");
    public static final Particle EFFECT = staticConstant(Particle.class, "EFFECT", "SPELL");
    public static final Particle WITCH = staticConstant(Particle.class, "WITCH", "SPELL_WITCH");
    public static final Particle HAPPY_VILLAGER = staticConstant(Particle.class, "HAPPY_VILLAGER", "VILLAGER_HAPPY");

    // 实体类型：1.20.5+ 移除了 EntityType.FIREWORK（更名为 FIREWORK_ROCKET）
    public static final EntityType FIREWORK_ROCKET = staticConstant(EntityType.class, "FIREWORK_ROCKET", "FIREWORK");

    // 材质：1.20.3 把 GRASS 改名为 SHORT_GRASS，旧版本回退到 GRASS
    public static final Material SHORT_GRASS = staticConstant(Material.class, "SHORT_GRASS", "GRASS");

    private CompatUtils() {
    }

    private static Attribute attribute(String key, String legacyKey) {
        Attribute attribute = Registry.ATTRIBUTE.get(NamespacedKey.minecraft(key));
        if (attribute == null) {
            // 1.21.1 及更早版本仍使用 generic.max_health 这类 key
            attribute = Registry.ATTRIBUTE.get(NamespacedKey.minecraft(legacyKey));
        }
        return attribute;
    }

    private static PotionEffectType effect(String key) {
        NamespacedKey namespacedKey = NamespacedKey.minecraft(key);
        // Registry.EFFECT 是 1.20.4 才有的字段，1.20.2 及更早只能用静态查找方法
        PotionEffectType type = PotionEffectType.getByKey(namespacedKey);
        if (type == null) {
            type = PotionEffectType.getByName(key);
        }
        return type;
    }

    @SuppressWarnings("unchecked")
    private static PotionType potionType(String key, String legacyEnumName) {
        try {
            Field field = Registry.class.getField("POTION");
            Registry<PotionType> registry = (Registry<PotionType>) field.get(null);
            PotionType type = registry.get(NamespacedKey.minecraft(key));
            if (type != null) {
                return type;
            }
        } catch (ReflectiveOperationException ignored) {
            // 1.20.2 及更早没有 Registry.POTION，PotionType 还是枚举
        }
        try {
            Method valueOf = PotionType.class.getMethod("valueOf", String.class);
            return (PotionType) valueOf.invoke(null, legacyEnumName);
        } catch (ReflectiveOperationException ignored) {
            return null;
        }
    }

    private static Enchantment enchantment(String key) {
        return Registry.ENCHANTMENT.get(NamespacedKey.minecraft(key));
    }

    /**
     * 按名称从枚举 / 接口中读取静态常量（用于没有 Registry 的枚举，如 ItemFlag）。
     * 依次尝试给定的字段名，全部不存在时返回 null。
     */
    @SuppressWarnings("unchecked")
    private static <T> T staticConstant(Class<?> owner, String... fieldNames) {
        for (String fieldName : fieldNames) {
            try {
                Field field = owner.getField(fieldName);
                Object value = field.get(null);
                if (value != null) {
                    return (T) value;
                }
            } catch (NoSuchFieldException | IllegalAccessException ignored) {
                // 该名称在当前版本不存在，继续尝试下一个
            }
        }
        return null;
    }

    /**
     * 设置实体某个属性的基础值。属性在该版本服务端上不存在时安静跳过，避免空指针。
     */
    public static void setBaseValue(LivingEntity entity, Attribute attribute, double value) {
        if (entity == null || attribute == null) {
            return;
        }
        AttributeInstance instance = entity.getAttribute(attribute);
        if (instance != null) {
            instance.setBaseValue(value);
        }
    }

    /**
     * 等价于 {@code entity.addPotionEffect(new PotionEffect(type, duration, amplifier))}。
     */
    public static void addEffect(LivingEntity entity, PotionEffectType type, int duration, int amplifier) {
        if (entity == null || type == null) {
            return;
        }
        entity.addPotionEffect(new PotionEffect(type, duration, amplifier));
    }

    /**
     * 等价于 {@code entity.addPotionEffect(new PotionEffect(type, duration, amplifier, ambient))}。
     */
    public static void addEffect(LivingEntity entity, PotionEffectType type, int duration, int amplifier, boolean ambient) {
        if (entity == null || type == null) {
            return;
        }
        entity.addPotionEffect(new PotionEffect(type, duration, amplifier, ambient));
    }

    /**
     * 等价于 {@code entity.addPotionEffect(new PotionEffect(type, duration, amplifier, ambient, particles))}。
     */
    public static void addEffect(LivingEntity entity, PotionEffectType type, int duration, int amplifier, boolean ambient, boolean particles) {
        if (entity == null || type == null) {
            return;
        }
        entity.addPotionEffect(new PotionEffect(type, duration, amplifier, ambient, particles));
    }

    /**
     * 等价于 {@code entity.hasPotionEffect(type)}，类型为空时返回 false。
     */
    public static boolean hasEffect(LivingEntity entity, PotionEffectType type) {
        return entity != null && type != null && entity.hasPotionEffect(type);
    }

    /**
     * 等价于 {@code entity.removePotionEffect(type)}。
     */
    public static void removeEffect(LivingEntity entity, PotionEffectType type) {
        if (entity == null || type == null) {
            return;
        }
        entity.removePotionEffect(type);
    }
}
