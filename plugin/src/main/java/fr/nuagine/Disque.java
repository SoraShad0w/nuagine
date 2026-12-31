package fr.nuagine;

import java.lang.reflect.*;
import java.util.*;
import java.util.function.Consumer;
import java.util.logging.Level;
import org.bukkit.*;
import org.bukkit.plugin.Plugin;

/**
 * Enregistre des mondes sans bloquer le jeu, et prévient quand tout est vraiment écrit.
 * World.save(false) confie les écritures à Paper ; on relève celles en cours à cet instant et on attend la fin de chacune.
 * Attendre que la file de Paper soit vide ne marcherait pas : elle se remplit sans cesse pendant le nettoyage d'une île.
 */
final class Disque {
    private static final long LIMITE = 30_000;                    // au-delà, on considère que l'écriture a échoué
    private record Attente(Object table, long cle, Object tache) {}
    private final Plugin pl; private boolean direct = true;
    private Method controleur, presser, entrees, lire, cle, valeur, ecrire; private Field taches, ratee, ecriture, contenu; private Object[] types; private Object urgent;

    Disque(Plugin pl) {
        this.pl = pl;
        try {
            Class<?> io = Class.forName("ca.spottedleaf.moonrise.patches.chunk_system.io.MoonriseRegionFileIO");
            for (Method m : io.getMethods()) { if (m.getName().equals("getControllerFor")) controleur = m; if (m.getName().equals("raisePriority") && m.getParameterCount() == 5) presser = m; if (m.getName().equals("scheduleSave") && m.getParameterCount() == 5) ecrire = m; }
            for (Object p : presser.getParameterTypes()[4].getEnumConstants()) if (p.toString().equals("HIGHER")) urgent = p;
            types = controleur.getParameterTypes()[1].getEnumConstants(); taches = controleur.getReturnType().getDeclaredField("chunkTasks"); taches.setAccessible(true);
            entrees = taches.getType().getMethod("entryIterator"); lire = taches.getType().getMethod("get", long.class);
            Class<?> e = Class.forName(taches.getType().getName() + "$TableEntry"); cle = e.getMethod("getKey"); valeur = e.getMethod("getValue");
            Class<?> t = Class.forName(io.getName() + "$ChunkIOTask"); (ratee = t.getDeclaredField("failedWrite")).setAccessible(true); (ecriture = t.getDeclaredField("inProgressWrite")).setAccessible(true); (contenu = ecriture.getType().getDeclaredField("value")).setAccessible(true);
            Objects.requireNonNull(ecrire); Objects.requireNonNull(urgent);
        } catch (ReflectiveOperationException | RuntimeException | LinkageError e) { repli(e); }
    }
    private void repli(Throwable e) { direct = false; pl.getLogger().log(Level.WARNING, "Cette version de Paper ne permet pas d'attendre le disque hors du jeu : chaque sauvegarde bloquera un court instant.", e); }

    /**
     * Depuis le fil principal. « fin » est appelé plus tard sur le fil principal : vrai si tout ce que les mondes contenaient à l'appel est écrit, faux si le disque n'a pas suivi.
     * Rien n'est appelé si le plugin s'arrête avant : onDisable doit alors finir avec maintenant(...).
     */
    void enregistrer(List<World> mondes, Consumer<Boolean> fin) { enregistrer(mondes, null, fin); }
    /** Même chose, en n'attendant que ces morceaux : bien plus court quand le disque a du retard. */
    void enregistrer(World monde, Collection<Chunk> morceaux, Consumer<Boolean> fin) { var s = new HashSet<Long>(); for (Chunk c : morceaux) s.add(c.getChunkKey()); enregistrer(List.of(monde), s, fin); }
    private void enregistrer(List<World> mondes, Set<Long> seuls, Consumer<Boolean> fin) {
        var l = new ArrayList<Attente>();
        if (direct) try { for (World w : mondes) { w.save(false); relever(w, seuls, l); } } catch (ReflectiveOperationException | RuntimeException e) { repli(e); }
        if (!direct) { for (World w : mondes) w.save(true); Bukkit.getScheduler().runTask(pl, () -> fin.accept(true)); return; }
        Bukkit.getScheduler().runTaskAsynchronously(pl, () -> { boolean ok = attendre(l, LIMITE, true); if (pl.isEnabled()) Bukkit.getScheduler().runTask(pl, () -> fin.accept(ok)); });
    }
    /** Bloque jusqu'à ce que tout soit écrit : arrêt du serveur, ou urgence. Faux si une écriture a échoué (save(true) seul ne le dit pas). */
    boolean maintenant(List<World> mondes) {
        for (World w : mondes) w.save(true); if (!direct) return true;
        var l = new ArrayList<Attente>(); try { for (World w : mondes) relever(w, null, l); } catch (ReflectiveOperationException | RuntimeException e) { repli(e); return true; }
        return attendre(l, 5_000, false);
    }

    /** Note les écritures en cours. Celles qui avaient échoué (disque plein...) sont relancées : Paper les garde sans les retenter. */
    private void relever(World w, Set<Long> seuls, List<Attente> l) throws ReflectiveOperationException {
        Object n = w.getClass().getMethod("getHandle").invoke(w);
        for (Object t : types) {
            Object table = taches.get(controleur.invoke(null, n, t)); var vues = new HashMap<Long, Object>();
            for (var i = (Iterator<?>) entrees.invoke(table); i.hasNext(); ) { Object e = i.next(); long c = (long) cle.invoke(e); if (seuls == null || seuls.contains(c)) vues.put(c, valeur.invoke(e)); }
            for (var v : vues.entrySet()) {
                long c = v.getKey(); int x = (int) c, z = (int) (c >>> 32); Object tache = v.getValue();
                if (ratee.getBoolean(tache)) { ecrire.invoke(null, n, x, z, contenu.get(ecriture.get(tache)), t); tache = lire.invoke(table, c); if (tache == null) continue; }
                l.add(new Attente(table, c, tache)); if (seuls != null) presser.invoke(null, n, x, z, t, urgent);
            }
        }
    }
    /** Paper retire une écriture de sa table une fois finie ; une écriture ratée y reste : inutile alors d'attendre plus. */
    private boolean attendre(List<Attente> l, long max, boolean actif) {
        long limite = System.currentTimeMillis() + max;
        try {
            for (Attente a : l) while (lire.invoke(a.table, a.cle) == a.tache) { if (ratee.getBoolean(a.tache) || System.currentTimeMillis() > limite || actif && !pl.isEnabled()) return false; Thread.sleep(5); }
            return true;
        } catch (ReflectiveOperationException e) { pl.getLogger().log(Level.SEVERE, "Attente du disque impossible", e); return false; }
        catch (InterruptedException e) { Thread.currentThread().interrupt(); return false; }
    }
}
