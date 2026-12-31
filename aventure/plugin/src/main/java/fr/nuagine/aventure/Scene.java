package fr.nuagine.aventure;

import java.util.*;
import java.util.function.*;
import org.bukkit.*;
import org.bukkit.block.data.BlockData;
import org.bukkit.entity.*;
import org.bukkit.inventory.ItemStack;
import org.bukkit.util.Transformation;
import org.joml.*;

/** Un lot d'objets visibles, jamais enregistrés dans le monde. Avec le pack : nos modèles. Sans : des blocs du jeu à la place. */
final class Scene {
    enum Vue { TOUS, PACK, SANS }
    static final Display.Brightness DOUX = new Display.Brightness(13, 13);      // un objet posé dans un bloc plein serait noir
    private final NuagineAventure pl; private final Map<Entity, Vue> tout = new HashMap<>(); private final Map<UUID, Boolean> yeux = new HashMap<>();
    Scene(NuagineAventure pl) { this.pl = pl; }

    void voir(Player p) { boolean pack = pl.pack(p); yeux.put(p.getUniqueId(), pack); tout.forEach((e, v) -> montrer(p, pack, e, v)); }
    void oublier(Player p) { yeux.remove(p.getUniqueId()); }
    private void montrer(Player p, boolean pack, Entity e, Vue v) { if (v == Vue.TOUS) return; if (pack == (v == Vue.PACK)) p.showEntity(pl, e); else p.hideEntity(pl, e); }

    <T extends Entity> T poser(Class<T> t, Location l, Vue v, Consumer<T> c) {
        T e = l.getWorld().spawn(l, t, x -> { x.setPersistent(false); x.setVisibleByDefault(v == Vue.TOUS); c.accept(x); });
        tout.put(e, v); yeux.forEach((u, k) -> { Player p = Bukkit.getPlayer(u); if (p != null) montrer(p, k, e, v); }); return e;
    }
    /** Modèle du pack, posé sur son pivot. */
    ItemDisplay modele(Location l, String nom, float taille, Vue v) {
        return poser(ItemDisplay.class, l, v, d -> { d.setItemStack(objet(nom)); d.setItemDisplayTransform(ItemDisplay.ItemDisplayTransform.NONE); d.setTransformation(forme(new Vector3f(), new Quaternionf(), taille)); d.setViewRange(3); d.setBrightness(DOUX); });
    }
    static ItemStack objet(String nom) { ItemStack i = new ItemStack(Material.PAPER); i.editMeta(m -> m.setItemModel(new NamespacedKey("nuagine_aventure", nom))); return i; }
    /** Bloc centré sur ce point, tourné ou non. */
    BlockDisplay bloc(Location l, BlockData b, float sx, float sy, float sz, Vue v) {
        return poser(BlockDisplay.class, l, v, d -> { d.setBlock(b); d.setTransformation(new Transformation(new Vector3f(-sx / 2, -sy / 2, -sz / 2), new Quaternionf(), new Vector3f(sx, sy, sz), new Quaternionf())); d.setViewRange(3); d.setBrightness(DOUX); });
    }
    void batir(Location l, Chapitre.Souvenir s) { for (var d : Souvenirs.batir(l, s, x -> { x.setPersistent(false); x.setBrightness(DOUX); })) tout.put(d, Vue.TOUS); }
    /** Zone à toucher, gauche ou droite. */
    Interaction zone(Location l, float w, float h, Consumer<Player> a) {
        Interaction i = poser(Interaction.class, l, Vue.TOUS, x -> { x.setInteractionWidth(w); x.setInteractionHeight(h); x.setResponsive(true); }); pl.clics.put(i.getUniqueId(), a); return i;
    }
    static Transformation forme(Vector3f t, Quaternionf q, float k) { return new Transformation(t, q, new Vector3f(k), new Quaternionf()); }
    void oter(Entity e) { if (e == null) return; tout.remove(e); pl.clics.remove(e.getUniqueId()); e.remove(); }
    void vider() { List.copyOf(tout.keySet()).forEach(this::oter); yeux.clear(); }
}
