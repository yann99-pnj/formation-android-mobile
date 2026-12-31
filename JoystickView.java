package fr.yann.pilote;

import android.content.Context;
import android.graphics.Canvas;
import android.graphics.Paint;
import android.util.AttributeSet;
import android.view.MotionEvent;
import android.view.View;

/** Un joystick dessiné à la main. */
public class JoystickView extends View {
    public interface Ecouteur { void bouge(float x, float y); }

    private final Paint fond = new Paint(Paint.ANTI_ALIAS_FLAG), pouce = new Paint(Paint.ANTI_ALIAS_FLAG);   // créés une fois, jamais dans onDraw
    private float x, y;                       // de -1 à 1
    private Ecouteur ecouteur;

    public JoystickView(Context c, AttributeSet a) { super(c, a); fond.setColor(0xFFD5DDE5); pouce.setColor(0xFF0B6B52); }

    public void setEcouteur(Ecouteur e) { ecouteur = e; }

    @Override protected void onDraw(Canvas c) {
        super.onDraw(c);
        float cx = getWidth() / 2f, cy = getHeight() / 2f, r = Math.min(cx, cy);
        c.drawCircle(cx, cy, r, fond);
        c.drawCircle(cx + x * r * 0.65f, cy - y * r * 0.65f, r * 0.3f, pouce);
    }

    @Override public boolean onTouchEvent(MotionEvent e) {
        switch (e.getActionMasked()) {
            case MotionEvent.ACTION_DOWN: case MotionEvent.ACTION_MOVE:
                float r = Math.min(getWidth(), getHeight()) / 2f * 0.65f;
                x = (e.getX() - getWidth() / 2f) / r; y = -(e.getY() - getHeight() / 2f) / r;
                float n = (float) Math.hypot(x, y); if (n > 1) { x /= n; y /= n; }
                break;
            default: x = 0; y = 0;            // le doigt se lève, ou le système nous interrompt : on relâche
        }
        invalidate();                         // demande un nouveau dessin
        if (ecouteur != null) ecouteur.bouge(x, y);
        return true;
    }
}
