/** Le fil principal est une file d'attente. Un seul travail long, et tout l'écran attend. */
import java.util.concurrent.*;
public class FilPrincipal {
    static void travailLong() { try { Thread.sleep(400); } catch (InterruptedException e) { } }          // une réponse du réseau, par exemple
    static long mesurer(boolean surLePrincipal) throws Exception {
        ExecutorService principal = Executors.newSingleThreadExecutor(), fond = Executors.newFixedThreadPool(2); CountDownLatch affiche = new CountDownLatch(1);
        if (surLePrincipal) principal.submit(() -> { travailLong(); affiche.countDown(); });
        else fond.submit(() -> { travailLong(); principal.submit(affiche::countDown); });                  // runOnUiThread : on revient au fil principal pour afficher
        long t0 = System.nanoTime(); Future<Long> clic = principal.submit(() -> (System.nanoTime() - t0) / 1_000_000); long attente = clic.get();
        affiche.await(); principal.shutdown(); fond.shutdown(); return attente;
    }
    public static void main(String[] a) throws Exception {
        mesurer(false); long bloque = mesurer(true), libre = mesurer(false);
        System.out.println("travail sur le fil principal : le doigt touche l'écran, réponse après environ " + Math.round(bloque / 50.) * 50 + " ms, soit " + Math.round(bloque / 16.7 / 5) * 5 + " images perdues à 60 par seconde");
        System.out.println("travail sur un autre fil     : réponse après " + (libre < 5 ? "moins de 5" : libre) + " ms");
        int[] n = {0}; ExecutorService e = Executors.newFixedThreadPool(4); for (int i = 0; i < 400000; i++) e.submit(() -> { n[0]++; }); e.shutdown(); e.awaitTermination(9, TimeUnit.SECONDS);
        System.out.println("quatre fils ajoutent 1 au même compteur, 400 000 fois : " + (n[0] < 400000 ? "il en manque" : "par chance, il n'en manque pas"));
    }
}
