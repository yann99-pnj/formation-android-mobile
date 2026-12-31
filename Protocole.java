/** Un protocole série pour Bluetooth : début, longueur, données, contrôle. Il se rattrape après un parasite. */
import java.util.*; import java.util.function.Consumer;
public class Protocole {
    static int crc8(byte[] d, int n) { int c = 0; for (int i = 0; i < n; i++) { c ^= d[i] & 0xFF; for (int k = 0; k < 8; k++) c = (c & 0x80) != 0 ? (c << 1 ^ 0x07) & 0xFF : c << 1 & 0xFF; } return c; }
    static byte[] emballer(byte... d) { byte[] t = new byte[d.length + 3]; t[0] = (byte) 0xA5; t[1] = (byte) d.length; System.arraycopy(d, 0, t, 2, d.length); byte[] c = Arrays.copyOfRange(t, 1, 2 + d.length); t[t.length - 1] = (byte) crc8(c, c.length); return t; }
    /** Reçoit les octets comme ils viennent, un par un ou par paquets, et rend des messages entiers. */
    static class Lecteur {
        private final ArrayList<Byte> tampon = new ArrayList<>(); private final Consumer<byte[]> message; int rejets; Lecteur(Consumer<byte[]> m) { message = m; }
        void recevoir(byte[] paquet) {
            for (byte b : paquet) tampon.add(b);
            while (!tampon.isEmpty()) {
                if (tampon.get(0) != (byte) 0xA5) { tampon.remove(0); continue; }            // on cherche un début
                if (tampon.size() < 2) return; int n = tampon.get(1) & 0xFF; if (n > 16) { tampon.remove(0); rejets++; continue; }
                if (tampon.size() < n + 3) return;                                          // la suite arrivera
                byte[] c = new byte[n + 1]; for (int i = 0; i <= n; i++) c[i] = tampon.get(i + 1);
                if (crc8(c, n + 1) == (tampon.get(n + 2) & 0xFF)) { tampon.subList(0, n + 3).clear(); message.accept(Arrays.copyOfRange(c, 1, n + 1)); } else { tampon.remove(0); rejets++; }     // faux début : on avance d'un seul octet
            }
        }
    }
    public static void main(String[] a) {
        byte[] t = emballer((byte) 1, (byte) 60, (byte) -60); StringBuilder s = new StringBuilder(); for (byte b : t) s.append(String.format("%02X ", b)); System.out.println("vitesse 60 à gauche, -60 à droite : " + s);
        Random r = new Random(7); int envoyes = 5000; Set<Integer> recus = new HashSet<>(); int[] faux = {0}; Lecteur l = new Lecteur(m -> { int k = (m[0] & 0xFF) << 8 | m[1] & 0xFF; if (m.length == 4 && k < envoyes && m[2] == (byte) (k * 7) && m[3] == (byte) (k * 13)) recus.add(k); else faux[0]++; });
        List<Byte> flot = new ArrayList<>(); for (int k = 0; k < envoyes; k++) { byte[] m = emballer((byte) (k >> 8), (byte) k, (byte) (k * 7), (byte) (k * 13)); if (r.nextInt(10) == 0) { int j = r.nextInt(m.length); m[j] ^= (byte) (1 << r.nextInt(8)); } for (byte b : m) if (r.nextInt(400) != 0) flot.add(b); }
        for (int i = 0; i < flot.size(); ) { int n = Math.min(1 + r.nextInt(20), flot.size() - i); byte[] p = new byte[n]; for (int j = 0; j < n; j++) p[j] = flot.get(i + j); i += n; l.recevoir(p); }
        System.out.println(envoyes + " messages, 10 % abîmés, quelques octets perdus, paquets coupés n'importe où"); System.out.println("  retrouvés : " + recus.size() + ", faux acceptés : " + faux[0] + ", débuts rejetés : " + l.rejets);
    }
}
