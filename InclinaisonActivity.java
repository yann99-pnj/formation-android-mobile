package fr.yann.pilote;

import android.hardware.Sensor;
import android.hardware.SensorEvent;
import android.hardware.SensorEventListener;
import android.hardware.SensorManager;
import android.os.Bundle;
import android.view.MotionEvent;
import android.view.View;
import android.widget.TextView;
import androidx.appcompat.app.AppCompatActivity;

/** Piloter en penchant le téléphone, tant qu'un doigt reste posé sur l'écran. */
public class InclinaisonActivity extends AppCompatActivity implements SensorEventListener {
    private SensorManager capteurs; private Sensor accelerometre, gyroscope;
    private final Inclinaison avant = new Inclinaison(0.5), cote = new Inclinaison(0.5);
    private final float[] g = new float[3]; private long precedent; private boolean doigt;
    private TextView affichage; private LienRobot lien;

    @Override protected void onCreate(Bundle b) {
        super.onCreate(b);
        setContentView(R.layout.activity_inclinaison);
        affichage = findViewById(R.id.angles);
        capteurs = (SensorManager) getSystemService(SENSOR_SERVICE);
        accelerometre = capteurs.getDefaultSensor(Sensor.TYPE_ACCELEROMETER);
        gyroscope = capteurs.getDefaultSensor(Sensor.TYPE_GYROSCOPE);
        if (gyroscope == null) affichage.setText(R.string.pas_de_gyroscope);      // tous les téléphones n'en ont pas
        View zone = findViewById(R.id.zone);
        zone.setOnTouchListener((v, e) -> { int a = e.getActionMasked(); doigt = a != MotionEvent.ACTION_UP && a != MotionEvent.ACTION_CANCEL; return true; });      // l'homme mort : lâcher arrête
    }

    @Override protected void onResume() {
        super.onResume(); precedent = 0;
        capteurs.registerListener(this, accelerometre, SensorManager.SENSOR_DELAY_GAME);
        if (gyroscope != null) capteurs.registerListener(this, gyroscope, SensorManager.SENSOR_DELAY_GAME);
        lien = new LienRobot(getIntent().getStringExtra("adresse"), 5000, (ok, t) -> { }); new Thread(lien).start();
    }

    @Override protected void onPause() { super.onPause(); capteurs.unregisterListener(this); lien.fermer(); }      // sinon la batterie se vide

    @Override public void onSensorChanged(SensorEvent e) {
        if (e.sensor.getType() == Sensor.TYPE_ACCELEROMETER) { System.arraycopy(e.values, 0, g, 0, 3); return; }
        double dt = precedent == 0 ? 0.02 : (e.timestamp - precedent) * 1e-9; precedent = e.timestamp;          // l'horloge du capteur, pas celle du programme
        double tangage = avant.mettreAJour(g[1], g[2], e.values[0], dt), roulis = cote.mettreAJour(-g[0], g[2], e.values[1], dt);
        double y = doigt ? Inclinaison.consigne(-tangage) : 0, x = doigt ? Inclinaison.consigne(-roulis) : 0;
        double[] r = Melange.roues(x, y); lien.consigne((int) r[0], (int) r[1]);
        affichage.setText(getString(R.string.angles, tangage, roulis));
    }

    @Override public void onAccuracyChanged(Sensor s, int precision) { }
}
