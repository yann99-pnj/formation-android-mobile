import java.io.*; import java.net.*;
/** Un robot à deux roues sur le réseau. Sans nouvelles pendant 400 ms, il s'arrête : la sécurité est de SON côté. */
public class RobotSimule implements AutoCloseable {
    final ServerSocket srv; volatile double x, y, cap; volatile int g, d; volatile long vu; volatile boolean ouvert = true; volatile Socket client; int arrets;
    public RobotSimule(int port) throws IOException {
        srv = new ServerSocket(port); demon(this::ecouter); demon(this::rouler);
    }
    static void demon(Runnable r) { Thread t = new Thread(r); t.setDaemon(true); t.start(); }
    void ecouter() {
        while (ouvert) try (Socket s = srv.accept()) {
            client = s; BufferedReader in = new BufferedReader(new InputStreamReader(s.getInputStream())); Writer out = new OutputStreamWriter(s.getOutputStream()); String l;
            while ((l = in.readLine()) != null) { String[] m = l.split(" "); if (m.length == 3 && m[0].equals("V")) { g = borner(m[1]); d = borner(m[2]); vu = System.nanoTime(); } out.write(String.format(java.util.Locale.ROOT, "x %.2f m, cap %.0f°%n", x, Math.toDegrees(cap))); out.flush(); }
        } catch (IOException e) { }
    }
    static int borner(String s) { return Math.max(-100, Math.min(100, Integer.parseInt(s))); }
    void rouler() {
        while (ouvert) { if ((g != 0 || d != 0) && System.nanoTime() - vu > 400e6) { g = d = 0; arrets++; } double vg = g / 100. * .5, vd = d / 100. * .5, v = (vg + vd) / 2; cap += (vd - vg) / .2 * .01; x += v * Math.cos(cap) * .01; y += v * Math.sin(cap) * .01; try { Thread.sleep(10); } catch (InterruptedException e) { return; } }
    }
    public void close() throws IOException { ouvert = false; if (client != null) client.close(); srv.close(); }
    public static void main(String[] a) throws Exception { new RobotSimule(5000); System.out.println("robot simulé sur le port 5000"); Thread.sleep(Long.MAX_VALUE); }
}
