import com.google.gson.*; import com.mojang.serialization.*; import java.io.*; import java.nio.file.*;
/** Fait lire nos fichiers par le vrai code du jeu 1.21.11 (noms courts = ceux de client.jar). Voir verifier.sh. */
class Verif {
    public static void main(String[] a) throws Exception {
        w.a(); amv.a(); ihl.a(); ijk.a(); ihx.a(); iiu.a(); ikj.a(); gha.a(); int[] n = new int[3];
        try (var s = Files.walk(Path.of(a[0]))) { for (Path p : s.filter(x -> x.toString().endsWith(".json")).toList()) try (Reader r = Files.newBufferedReader(p)) {
            if (p.toString().contains("/models/")) { hqe.a(r); n[0]++; }
            else { var x = ((Codec<?>) ihf.a).parse(JsonOps.INSTANCE, JsonParser.parseReader(r)); if (x.error().isPresent()) throw new IOException(x.error().get().message()); n[1]++; }
        } catch (Exception e) { n[2]++; System.out.println("REFUSÉ " + p + " : " + e); } }
        System.out.println("Lus par le jeu : " + n[0] + " modèles, " + n[1] + " objets. Refusés : " + n[2]); System.exit(n[2] == 0 ? 0 : 1);
    }
}
