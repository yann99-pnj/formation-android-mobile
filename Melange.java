/** Du joystick aux deux roues. Aucun code Android ici : cela se teste sur un ordinateur. */
public class Melange {
    private double g, d;                                    // dernières consignes envoyées
    /** x : vers la droite, y : vers l'avant, entre -1 et 1. Rend {gauche, droite} de -100 à 100. */
    public static double[] roues(double x, double y) {
        double r = Math.hypot(x, y); if (r < 0.12) return new double[]{0, 0};                          // zone morte : le pouce n'est jamais au centre exact
        double u = Math.min(1, (r - 0.12) / 0.88) / r; x *= u; y *= u; double a = y + x, b = y - x, m = Math.max(1, Math.max(Math.abs(a), Math.abs(b))); return new double[]{100 * a / m, 100 * b / m};
    }
    /** Limite la variation à `pas` par appel : le robot ne cabre pas. L'arrêt, lui, est immédiat. */
    public int[] lisser(double[] c, double pas) {
        if (c[0] == 0 && c[1] == 0) g = d = 0; else { g += Math.max(-pas, Math.min(pas, c[0] - g)); d += Math.max(-pas, Math.min(pas, c[1] - d)); } return new int[]{(int) Math.round(g), (int) Math.round(d)};
    }
}
