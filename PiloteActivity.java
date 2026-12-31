package fr.yann.pilote;

import android.os.Bundle;
import android.widget.Button;
import android.widget.EditText;
import android.widget.TextView;
import androidx.appcompat.app.AppCompatActivity;

public class PiloteActivity extends AppCompatActivity {
    private LienRobot lien;
    private EditText adresse; private TextView etat; private Button connexion;

    @Override protected void onCreate(Bundle b) {
        super.onCreate(b);
        setContentView(R.layout.activity_pilote);
        adresse = findViewById(R.id.adresse); etat = findViewById(R.id.etat); connexion = findViewById(R.id.connexion);
        connexion.setOnClickListener(v -> { if (lien == null) connecter(); else couper(); });
        JoystickView j = findViewById(R.id.joystick);
        j.setEcouteur((x, y) -> { if (lien != null) { double[] r = Melange.roues(x, y); lien.consigne((int) r[0], (int) r[1]); } });
    }

    private void connecter() {
        String h = adresse.getText().toString().trim();
        if (h.isEmpty()) { adresse.setError(getString(R.string.adresse_vide)); return; }
        lien = new LienRobot(h, 5000, (ok, texte) -> runOnUiThread(() -> etat.setText(texte)));   // on est sur le fil du réseau : retour obligatoire au fil principal
        new Thread(lien, "lien-robot").start();
        connexion.setText(R.string.couper);
    }

    private void couper() {
        if (lien != null) { lien.fermer(); lien = null; }
        connexion.setText(R.string.connecter);
    }

    @Override protected void onStop() { super.onStop(); couper(); }     // l'écran n'est plus visible : personne ne pilote, donc rien ne roule
}
