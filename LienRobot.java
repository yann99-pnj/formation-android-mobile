import java.io.*; import java.net.*; import java.nio.charset.StandardCharsets;
/** La liaison avec le robot, sur son propre fil. Elle envoie la dernière consigne dix fois par seconde et se reconnecte seule. */
public class LienRobot implements Runnable {
    public interface Ecouteur { void etat(boolean connecte, String texte); }
    private final String hote; private final int port; private final Ecouteur e; private volatile boolean actif = true; private volatile int gauche, droite; private volatile Socket socket; private final Melange melange = new Melange();
    public LienRobot(String hote, int port, Ecouteur e) { this.hote = hote; this.port = port; this.e = e; }
    public void consigne(int g, int d) { gauche = g; droite = d; }          // appelé par l'écran : ne bloque jamais
    public void fermer() { actif = false; gauche = droite = 0; Socket s = socket; if (s != null) try { s.close(); } catch (IOException x) { } }
    @Override public void run() {
        long attente = 250;
        while (actif) {
            try (Socket s = new Socket()) {
                socket = s; s.connect(new InetSocketAddress(hote, port), 1500); s.setSoTimeout(1000); s.setTcpNoDelay(true); attente = 250; e.etat(true, "connecté");
                Writer out = new OutputStreamWriter(s.getOutputStream(), StandardCharsets.UTF_8); BufferedReader in = new BufferedReader(new InputStreamReader(s.getInputStream(), StandardCharsets.UTF_8));
                while (actif) { int[] v = melange.lisser(new double[]{gauche, droite}, 20); out.write("V " + v[0] + " " + v[1] + "\n"); out.flush(); String r = in.readLine(); if (r == null) throw new EOFException("le robot a fermé"); e.etat(true, r); Thread.sleep(100); }
            } catch (IOException x) { gauche = droite = 0; if (!actif) break; e.etat(false, "liaison perdue"); try { Thread.sleep(attente); } catch (InterruptedException y) { return; } attente = Math.min(4000, attente * 2);      // de plus en plus patient
            } catch (InterruptedException x) { return; }
        }
        e.etat(false, "fermé");
    }
}
