/** Un mini-Android de bureau : le système appelle ton activité, jamais l'inverse. */
import java.util.*;
public class CycleDeVie {
    static class Bundle extends HashMap<String, Integer> { }
    static class Activity {
        void onCreate(Bundle b) { dire("onCreate(" + (b == null ? "null" : b) + ")"); } void onStart() { dire("onStart"); } void onResume() { dire("onResume"); }
        void onPause() { dire("onPause"); } void onStop() { dire("onStop"); } void onDestroy() { dire("onDestroy"); } void onSaveInstanceState(Bundle b) { dire("onSaveInstanceState"); }
    }
    static final List<String> journal = new ArrayList<>();
    static void dire(String s) { journal.add(s); }
    static void montrer(String action) { System.out.println(action + "\n    " + String.join(" → ", journal)); journal.clear(); }

    /** Deux compteurs : l'un est sauvé, l'autre oublié. */
    static class Compteur extends Activity {
        int sauve, oublie;
        @Override void onCreate(Bundle b) { super.onCreate(b); if (b != null) sauve = b.get("sauve"); }
        @Override void onSaveInstanceState(Bundle b) { super.onSaveInstanceState(b); b.put("sauve", sauve); }
        void clic() { sauve++; oublie++; }
    }
    public static void main(String[] x) {
        Compteur a = new Compteur(); a.onCreate(null); a.onStart(); a.onResume(); montrer("L'application s'ouvre");
        for (int i = 0; i < 3; i++) a.clic();
        a.onPause(); a.onStop(); a.onSaveInstanceState(new Bundle()); montrer("Bouton Accueil");
        a.onStart(); a.onResume(); montrer("On y revient : c'est le même objet, compteurs " + a.sauve + " et " + a.oublie);
        Bundle b = new Bundle(); a.onPause(); a.onStop(); a.onSaveInstanceState(b); a.onDestroy(); a = new Compteur(); a.onCreate(b); a.onStart(); a.onResume();
        montrer("L'écran tourne : un nouvel objet, compteurs " + a.sauve + " et " + a.oublie);
    }
}
