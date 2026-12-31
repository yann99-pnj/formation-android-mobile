/** Mesurer l'inclinaison du téléphone : deux capteurs imparfaits, un bon résultat. */
import java.util.Random;
public class Inclinaison {
    private double angle; private boolean pret; private final double tau;
    public Inclinaison(double tau) { this.tau = tau; }
    /** ay, az : accélération (m/s²) ; gx : vitesse de rotation (rad/s) ; dt : temps écoulé (s). Rend l'angle en degrés. */
    public double mettreAJour(double ay, double az, double gx, double dt) {
        double accel = Math.toDegrees(Math.atan2(ay, az)); if (!pret) { angle = accel; pret = true; return angle; }
        double k = tau / (tau + dt); angle = k * (angle + Math.toDegrees(gx) * dt) + (1 - k) * accel; return angle;      // le gyroscope à court terme, l'accéléromètre à long terme
    }
    /** De l'angle à la vitesse : une zone morte, puis une montée douce jusqu'à 35 degrés. */
    public static double consigne(double angle) { double a = Math.abs(angle); if (a < 5) return 0; double u = Math.min(1, (a - 5) / 30); return Math.signum(angle) * u * u; }
    public static void main(String[] x) {
        double[][] e = new double[4][2]; double[] taus = {0, .5, 3, 1e9}; String[] noms = {"accéléromètre seul", "fusion, tau = 0,5 s", "fusion, tau = 3 s", "gyroscope seul"};
        for (int m = 0; m < 4; m++) {
            Random r = new Random(1); Inclinaison f = new Inclinaison(taus[m]); double dt = .01, avant = 0; int n = 6000;
            for (int i = 0; i < n; i++) {
                double t = i * dt, vrai = 25 * Math.sin(.8 * t), w = Math.toRadians(vrai - avant) / dt; if (i == 0) w = 0; avant = vrai; double secousse = 1.6 * Math.sin(37 * t) + r.nextGaussian() * .5;                // la main tremble
                double ay = 9.81 * Math.sin(Math.toRadians(vrai)) + secousse, az = 9.81 * Math.cos(Math.toRadians(vrai)) + r.nextGaussian() * .5, gx = w + .02 + r.nextGaussian() * .01, d = f.mettreAJour(ay, az, gx, dt) - vrai;      // le gyroscope dérive de 0,02 rad/s
                if (i >= n / 2) { e[m][0] += d * d / (n / 2); e[m][1] = Math.max(e[m][1], Math.abs(d)); }
            }
            System.out.printf("%-22s erreur typique %5.1f°, pire %5.1f°%n", noms[m], Math.sqrt(e[m][0]), e[m][1]);
        }
        System.out.print("consigne :"); for (int a : new int[]{0, 4, 10, 20, 35, 60, -20}) System.out.printf("  %d° → %.2f", a, consigne(a)); System.out.println();
    }
}
