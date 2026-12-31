package fr.nuagine.decor;

import java.lang.reflect.Field;
import org.bukkit.World;
import org.bukkit.plugin.java.JavaPlugin;

/** Apporte son pack.zip, que Nuagine réunit aux autres, et l'aube rose du monde des îles. Retirer ce plugin rend au jeu son apparence d'origine. */
public final class NuagineDecor extends JavaPlugin {
    @Override public void onEnable() {
        saveDefaultConfig(); if (!getConfig().getBoolean("aube", true) || !getServer().getMinecraftVersion().equals(Amorce.VERSION)) return;
        World w = getServer().getWorld(getServer().getPluginManager().getPlugin("Nuagine").getConfig().getString("monde", "nuagine_iles"));
        if (w == null) { getLogger().warning("Monde des îles introuvable : ciel normal."); return; }
        try { aube(w); getLogger().info("Aube rose active dans " + w.getName()); }
        catch (ReflectiveOperationException | RuntimeException x) { getLogger().warning("Aube rose impossible avec cette version du serveur, ciel normal : " + x); }
    }
    /**
     * Le serveur annonce à chaque joueur le « type » du monde où il entre ; c'est lui qui porte les couleurs du ciel. L'API de Paper ne permet pas de le choisir :
     * on change donc, en mémoire seulement, celui du monde des îles pour nuagine_decor:aube, identique à celui d'origine sauf les couleurs. Rien n'est enregistré.
     */
    private static void aube(World w) throws ReflectiveOperationException {
        Object monde = w.getClass().getMethod("getHandle").invoke(w); Class<?> niveau = Class.forName("net.minecraft.world.level.Level"), cle = Class.forName("net.minecraft.resources.ResourceKey"), id = Class.forName("net.minecraft.resources.Identifier");
        Object types = Class.forName("net.minecraft.core.registries.Registries").getField("DIMENSION_TYPE").get(null);
        Object nom = cle.getMethod("create", cle, id).invoke(null, types, id.getMethod("fromNamespaceAndPath", String.class, String.class).invoke(null, "nuagine_decor", "aube"));
        Object registre = Class.forName("net.minecraft.core.RegistryAccess").getMethod("lookupOrThrow", cle).invoke(niveau.getMethod("registryAccess").invoke(monde), types);
        Object aube = Class.forName("net.minecraft.core.HolderGetter").getMethod("getOrThrow", cle).invoke(registre, nom);
        Class<?> type = Class.forName("net.minecraft.world.level.dimension.DimensionType"); Object avant = niveau.getMethod("dimensionType").invoke(monde), apres = Class.forName("net.minecraft.core.Holder").getMethod("value").invoke(aube);
        for (String m : new String[]{"minY", "height", "logicalHeight", "coordinateScale", "hasSkyLight", "hasCeiling", "ambientLight"})
            if (!type.getMethod(m).invoke(avant).equals(type.getMethod(m).invoke(apres))) throw new IllegalStateException("le monde des îles n'a pas la forme prévue (" + m + ")");
        Field f = niveau.getDeclaredField("dimensionTypeRegistration"); f.setAccessible(true); f.set(monde, aube);
    }
}
