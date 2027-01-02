package fr.nuagine;
import org.bukkit.*; import org.bukkit.block.*; import org.bukkit.inventory.*; import org.bukkit.plugin.java.JavaPlugin; import java.util.*;
/** Essai jetable : création d'îles pendant que d'autres morceaux s'écrivent sans arrêt. */
public final class Sonde2 extends JavaPlugin {
  static final class Vide extends org.bukkit.generator.ChunkGenerator {}
  World w; String mode=System.getProperty("mode"); Disque d; long dernier; double pire; int n, x=0;
  void dire(String s){ System.out.println("SONDE "+mode+" "+s); System.out.flush(); }
  static double ms(long t){ return (System.nanoTime()-t)/1e6; }
  Container coffre(int k){ Block b=w.getBlockAt(5000+k*512,100,5000); if(b.getType()!=Material.CHEST) b.setType(Material.CHEST,false); return (Container)b.getState(false); }
  void ile(int k){ int X=5000+k*512; for(int a=-16;a<16;a++) for(int y=80;y<110;y++) for(int c=-16;c<16;c++) if((a*7+y*3+c)%3==0) w.getBlockAt(X+a,y,5000+c).setType(Material.STONE,false); coffre(k).getInventory().setItem(0,new ItemStack(Material.LAVA_BUCKET)); }
  public void onEnable(){ w=new WorldCreator("sonde2").generator(new Vide()).createWorld(); w.setAutoSave(false); d=new Disque(this);
    if(mode.equals("lire")){ int ok=0; for(int k=0;k<8;k++) if(w.isChunkGenerated((5000+k*512)>>4,5000>>4)&&!coffre(k).getInventory().isEmpty()) ok++; dire("iles completes sur le disque="+ok); Runtime.getRuntime().halt(0); }
    // charge : 1 morceau modifié et déchargé à chaque battement, comme le nettoyage d'une île
    Bukkit.getScheduler().runTaskTimer(this,()->{ long t=System.nanoTime(); if(dernier!=0&&n>=0) pire=Math.max(pire,(t-dernier)/1e6); dernier=t; Chunk c=w.getChunkAt(x++%40,0); for(int i=0;i<300;i++) c.getBlock(i%16,60+i/256,i/16%16).setType(((x+x/40)&1)==0?Material.STONE:Material.DIRT,false); c.unload(true); },60,1);
    Bukkit.getScheduler().runTaskLater(this,()->suite(0),200); }
  void suite(int k){ if(k==8){ dire("fini"); Runtime.getRuntime().halt(137);return; }
    for(int a=-1;a<=0;a++)for(int b=-1;b<=0;b++) w.getChunkAt(((5000+k*512)>>4)+a,(5000>>4)+b);
    Bukkit.getScheduler().runTaskLater(this,()->{ ile(k); pire=0; dernier=0; long t=System.nanoTime(); Runnable fin=()->{ double total=ms(t); if(k==7){ dire(String.format(Locale.ROOT,"ile 7 confirmee apres %.0f ms, coupure immediate",total)); Runtime.getRuntime().halt(137); } Bukkit.getScheduler().runTaskLater(this,()->{ if(false)return; dire(String.format(Locale.ROOT,"ile %d prete apres %.0f ms, plus long ecart entre battements %.0f ms",k,total,pire)); suite(k+1); },3); };
      if(mode.equals("bloquant")){ w.save(true); dire(String.format(Locale.ROOT,"fil principal bloque %.0f ms",ms(t))); fin.run(); } else { java.util.function.Consumer<Boolean> f=ok->{ if(!ok) dire("ECHEC"); fin.run(); }; if(mode.equals("zone")){ var cs=new ArrayList<Chunk>(); for(int a=-1;a<=0;a++)for(int b=-1;b<=0;b++) cs.add(w.getChunkAt(((5000+k*512)>>4)+a,(5000>>4)+b)); d.enregistrer(w,cs,f);} else d.enregistrer(List.of(w),f); dire(String.format(Locale.ROOT,"fil principal occupe %.1f ms",ms(t))); } },10); }
}
