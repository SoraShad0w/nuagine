package sonde;
import org.bukkit.*; import org.bukkit.block.*; import org.bukkit.inventory.*; import org.bukkit.plugin.java.JavaPlugin;
import java.util.*;
/** Essai jetable : que reste-t-il sur le disque quand la machine virtuelle s'arrête net juste après une sauvegarde ? */
public final class Sonde extends JavaPlugin {
  static final int R = 10; World w; String mode = System.getProperty("mode", "poser");
  static final class Vide extends org.bukkit.generator.ChunkGenerator {}
  List<Container> coffres() { var l = new ArrayList<Container>(); for (int x=-R;x<R;x++) for (int z=-R;z<R;z++) { Block b=w.getBlockAt(x*16+8,64,z*16+8); if (b.getType()!=Material.CHEST) b.setType(Material.CHEST,false); l.add((Container)b.getState(false)); } return l; }
  void dire(String s) { System.out.println("SONDE "+mode+" "+s); System.out.flush(); }
  void remplir() { for (Container c: coffres()) for (int i=0;i<27;i++) c.getInventory().setItem(i,new ItemStack(Material.DIAMOND,64)); }
  int pleins() { int n=0; for (Container c: coffres()) if (!c.getInventory().isEmpty()) n++; return n; }
  void vider() { for (Container c: coffres()) c.getInventory().clear(); }
  static double ms(long t) { return (System.nanoTime()-t)/1e6; }
  Object niveau() throws Exception { return w.getClass().getMethod("getHandle").invoke(w); }
  void attendreDisque() throws Exception { Class<?> io=Class.forName("ca.spottedleaf.moonrise.patches.chunk_system.io.MoonriseRegionFileIO"); Object n=niveau(); io.getMethod("flush", n.getClass()).invoke(null,n); }
  public void onEnable() { w=new WorldCreator("sonde").generator(new Vide()).createWorld(); w.setAutoSave(false);
    for (int x=-R;x<R;x++) for (int z=-R;z<R;z++) w.addPluginChunkTicket(x,z,this);
    Bukkit.getScheduler().runTaskLater(this, () -> { try { jouer(); } catch (Exception e) { e.printStackTrace(); Runtime.getRuntime().halt(1); } }, 60); }
  public void onDisable() { if (mode.startsWith("arret")) { vider(); if (mode.equals("arret-sauve")) { long t=System.nanoTime(); w.save(true); dire("save(true) dans onDisable ms="+ms(t)); } Runtime.getRuntime().halt(137); } }
  void jouer() throws Exception {
    dire("coffres encore pleins au demarrage = "+pleins());
    if (mode.equals("lire")) { Runtime.getRuntime().halt(0); }
    remplir(); long t=System.nanoTime(); w.save(true); dire("remplis, save(true) ms="+ms(t));
    for (int i=0;i<3;i++) { t=System.nanoTime(); w.save(true); dire("rien de change, save(true) ms="+ms(t)); }
    if (mode.equals("mesure")) { for (int i=0;i<4;i++) { remplir(); t=System.nanoTime(); w.save(true); dire("400 coffres changes, save(true) ms="+ms(t)); vider(); t=System.nanoTime(); w.save(false); double a=ms(t); attendreDisque(); dire("400 changes, save(false) ms="+a+" puis disque fini a ms="+ms(t)); } Runtime.getRuntime().halt(0); }
    switch (mode) {
      case "rien" -> { vider(); Runtime.getRuntime().halt(137); }
      case "vrai" -> { vider(); t=System.nanoTime(); w.save(true); dire("ms="+ms(t)); Runtime.getRuntime().halt(137); }
      case "faux" -> { vider(); t=System.nanoTime(); w.save(false); dire("ms="+ms(t)); Runtime.getRuntime().halt(137); }
      case "horsfil" -> { vider(); t=System.nanoTime(); w.save(false); double a=ms(t); long t0=t; new Thread(() -> { try { attendreDisque(); } catch (Exception e) { e.printStackTrace(); } dire("fil principal ms="+a+" disque fini ms="+ms(t0)); Runtime.getRuntime().halt(137); }).start(); }
      case "decharge" -> { vider(); w.removePluginChunkTickets(this); for (Chunk c: w.getLoadedChunks()) c.unload(true); Bukkit.getScheduler().runTaskTimer(this, k -> { int n=w.getLoadedChunks().length; if (n<200) { k.cancel(); dire("morceaux encore charges="+n); w.save(true); Runtime.getRuntime().halt(137); } },1,1); }
      case "arret-sauve","arret-nu" -> Bukkit.shutdown();
    } }
}
