/** TCP transporte un flot d'octets, pas des messages. Il faut les découper soi-même. */
import java.io.*; import java.net.*; import java.nio.charset.StandardCharsets; import java.util.*;
public class Trames {
    static List<String> naif(InputStream in) throws IOException { List<String> r = new ArrayList<>(); byte[] b = new byte[24]; int n; while ((n = in.read(b)) > 0) r.add(new String(b, 0, n, StandardCharsets.UTF_8).replace("\n", "⏎")); return r; }
    static List<String> juste(InputStream in) throws IOException { List<String> r = new ArrayList<>(); BufferedReader l = new BufferedReader(new InputStreamReader(in, StandardCharsets.UTF_8)); String s; while ((s = l.readLine()) != null) r.add(s); return r; }
    static List<String> essai(boolean naif) throws Exception {
        try (ServerSocket srv = new ServerSocket(0)) {
            Thread robot = new Thread(() -> { try (Socket s = srv.accept()) { OutputStream o = s.getOutputStream(); o.write("batterie 87\nvitesse 0.42\nobstacle 1.35\n".getBytes(StandardCharsets.UTF_8)); } catch (IOException e) { } }); robot.start();
            try (Socket s = new Socket()) { s.connect(new InetSocketAddress("127.0.0.1", srv.getLocalPort()), 1000); s.setSoTimeout(1000); Thread.sleep(50); return naif ? naif(s.getInputStream()) : juste(s.getInputStream()); }
        }
    }
    public static void main(String[] a) throws Exception {
        System.out.println("lecture naïve, un read() par message : " + essai(true)); System.out.println("lecture ligne par ligne              : " + essai(false));
        long t = System.nanoTime(); try (ServerSocket muet = new ServerSocket(0); Socket s = new Socket("127.0.0.1", muet.getLocalPort())) { s.setSoTimeout(300); s.getInputStream().read(); } catch (SocketTimeoutException e) { System.out.println("robot muet : on abandonne après " + Math.round((System.nanoTime() - t) / 1e8) * 100 + " ms, au lieu d'attendre pour toujours"); }
    }
}
