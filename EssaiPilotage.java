import java.util.*;
/** Toute la télécommande, sauf l'écran, essayée sur un ordinateur : vraie connexion, vraie coupure. */
public class EssaiPilotage {
    public static void main(String[] a) throws Exception {
        System.out.println("joystick (x, y) → roues"); for (double[] p : new double[][]{{0, 0}, {.05, .08}, {0, 1}, {1, 0}, {.7, .7}, {0, -.5}}) System.out.printf("  %5.2f %5.2f → %s%n", p[0], p[1], Arrays.toString(Arrays.stream(Melange.roues(p[0], p[1])).mapToInt(v -> (int) Math.round(v)).toArray()));
        Melange m = new Melange(); StringBuilder s = new StringBuilder(); for (int i = 0; i < 6; i++) s.append(m.lisser(new double[]{100, 100}, 20)[0]).append(' '); System.out.println("départ adouci : " + s + "puis arrêt : " + m.lisser(new double[]{0, 0}, 20)[0]);
        List<String> vus = Collections.synchronizedList(new ArrayList<>()); RobotSimule r = new RobotSimule(0); int port = r.srv.getLocalPort();
        LienRobot l = new LienRobot("127.0.0.1", port, (c, t) -> { String x = c ? "en ligne" : t; if (vus.isEmpty() || !vus.get(vus.size() - 1).equals(x)) vus.add(x); }); Thread f = new Thread(l); f.start();
        l.consigne(60, 60); Thread.sleep(1500); double avant = r.x; System.out.println("1,5 s à 60 % : le robot a avancé, " + (avant > .3 && avant < .5 ? "entre 0,3 et 0,5 m" : avant + " m"));
        r.close(); double x0 = r.x; Thread.sleep(700); System.out.println("robot redémarré, l'application attend…"); r = new RobotSimule(port); Thread.sleep(1500); System.out.println("ce que l'écran a montré : " + vus); System.out.println("consigne après la reprise : " + r.g + " et " + r.d + ", il ne repart pas tout seul");
        l.consigne(50, 50); Thread.sleep(400); f.interrupt(); Thread.sleep(900); System.out.println("application figée, câble encore branché : roues " + r.g + ", " + r.d + ", arrêts de sécurité " + r.arrets); l.fermer(); r.close();
    }
}
