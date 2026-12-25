package fr.boutonsfaciles;

import android.accessibilityservice.AccessibilityService;
import android.content.SharedPreferences;
import android.content.res.ColorStateList;
import android.graphics.Color;
import android.graphics.PixelFormat;
import android.graphics.Typeface;
import android.graphics.drawable.Drawable;
import android.graphics.drawable.GradientDrawable;
import android.graphics.drawable.RippleDrawable;
import android.os.SystemClock;
import android.util.TypedValue;
import android.view.Gravity;
import android.view.HapticFeedbackConstants;
import android.view.View;
import android.view.WindowManager;
import android.view.accessibility.AccessibilityEvent;
import android.widget.LinearLayout;
import android.widget.TextView;

/**
 * Affiche en permanence les boutons Retour et Quitter.
 *
 * Une fenêtre TYPE_ACCESSIBILITY_OVERLAY passe au-dessus de l'écran d'accueil et des jeux en plein
 * écran, sans leur prendre le focus (sinon Android réafficherait ses propres barres). Android
 * relance lui-même le service après un redémarrage tant qu'il reste activé.
 */
public class BoutonsService extends AccessibilityService
        implements SharedPreferences.OnSharedPreferenceChangeListener {

    /** Ignore un second appui trop rapproché : un double appui ferait deux « Retour ». */
    private static final long DELAI_ENTRE_APPUIS_MS = 600;

    private View boutons;
    private long dernierAppui;

    @Override
    protected void onServiceConnected() {
        Reglages.prefs(this).registerOnSharedPreferenceChangeListener(this);
        afficher();
    }

    @Override
    public void onDestroy() {
        Reglages.prefs(this).unregisterOnSharedPreferenceChangeListener(this);
        retirer();
        super.onDestroy();
    }

    @Override
    public void onSharedPreferenceChanged(SharedPreferences prefs, String cle) {
        afficher();
    }

    @Override
    public void onAccessibilityEvent(AccessibilityEvent event) {}

    @Override
    public void onInterrupt() {}

    private void afficher() {
        retirer();
        View vue = creerBoutons();
        getSystemService(WindowManager.class).addView(vue, parametresFenetre());
        boutons = vue;
    }

    private void retirer() {
        if (boutons != null) {
            getSystemService(WindowManager.class).removeViewImmediate(boutons);
            boutons = null;
        }
    }

    private WindowManager.LayoutParams parametresFenetre() {
        WindowManager.LayoutParams p = new WindowManager.LayoutParams(
                WindowManager.LayoutParams.WRAP_CONTENT,
                WindowManager.LayoutParams.WRAP_CONTENT,
                WindowManager.LayoutParams.TYPE_ACCESSIBILITY_OVERLAY,
                WindowManager.LayoutParams.FLAG_NOT_FOCUSABLE
                        | WindowManager.LayoutParams.FLAG_LAYOUT_IN_SCREEN,
                PixelFormat.TRANSLUCENT);
        p.gravity = Reglages.EMPLACEMENTS[Reglages.position(this)];
        p.alpha = Reglages.opacite(this) / 100f;
        p.setTitle(getString(R.string.nom_appli));
        return p;
    }

    private View creerBoutons() {
        boolean enLigne = Reglages.position(this) == Reglages.EN_BAS_AU_CENTRE;
        LinearLayout barre = new LinearLayout(this);
        barre.setOrientation(enLigne ? LinearLayout.HORIZONTAL : LinearLayout.VERTICAL);
        barre.addView(creerBouton("Retour", R.drawable.retour, 0xFF0D47A1, GLOBAL_ACTION_BACK));
        barre.addView(creerBouton(
                Reglages.nomQuitter(this), R.drawable.maison, 0xFFB71C1C, GLOBAL_ACTION_HOME));
        return barre;
    }

    private View creerBouton(String nom, int icone, int couleur, final int action) {
        int cote = dp(Reglages.taille(this));

        Drawable image = getDrawable(icone);
        image.setBounds(0, 0, cote / 2, cote / 2);

        GradientDrawable fond = new GradientDrawable();
        fond.setColor(couleur);
        fond.setCornerRadius(cote / 6f);
        fond.setStroke(dp(2), Color.WHITE); // reste lisible sur n'importe quel jeu

        TextView bouton = new TextView(this);
        bouton.setText(nom);
        bouton.setTextColor(Color.WHITE);
        bouton.setTypeface(Typeface.DEFAULT_BOLD);
        // En pixels et non en sp : le texte tient même avec la police système au maximum.
        bouton.setTextSize(TypedValue.COMPLEX_UNIT_PX, cote * 0.2f);
        bouton.setMaxLines(1);
        bouton.setGravity(Gravity.CENTER);
        bouton.setCompoundDrawables(null, image, null, null);
        bouton.setPadding(0, cote / 8, 0, cote / 10);
        bouton.setBackground(new RippleDrawable(ColorStateList.valueOf(0x99FFFFFF), fond, null));
        bouton.setOnClickListener(new View.OnClickListener() {
            @Override
            public void onClick(View v) {
                appuyer(v, action);
            }
        });

        LinearLayout.LayoutParams lp = new LinearLayout.LayoutParams(cote, cote);
        int marge = dp(5);
        lp.setMargins(marge, marge, marge, marge);
        bouton.setLayoutParams(lp);
        return bouton;
    }

    private void appuyer(View v, int action) {
        long maintenant = SystemClock.uptimeMillis();
        if (maintenant - dernierAppui < DELAI_ENTRE_APPUIS_MS) {
            return;
        }
        dernierAppui = maintenant;
        v.performHapticFeedback(HapticFeedbackConstants.VIRTUAL_KEY);
        performGlobalAction(action);
    }

    private int dp(int valeur) {
        return Math.round(valeur * getResources().getDisplayMetrics().density);
    }
}
