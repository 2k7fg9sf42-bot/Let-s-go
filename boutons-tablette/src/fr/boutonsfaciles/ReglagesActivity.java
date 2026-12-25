package fr.boutonsfaciles;

import android.accessibilityservice.AccessibilityServiceInfo;
import android.app.Activity;
import android.content.ActivityNotFoundException;
import android.content.Intent;
import android.content.SharedPreferences;
import android.content.res.ColorStateList;
import android.graphics.Color;
import android.graphics.Typeface;
import android.net.Uri;
import android.os.Build;
import android.os.Bundle;
import android.provider.Settings;
import android.util.TypedValue;
import android.view.View;
import android.view.accessibility.AccessibilityManager;
import android.widget.Button;
import android.widget.LinearLayout;
import android.widget.ScrollView;
import android.widget.TextView;
import android.widget.Toast;

/** Écran de configuration, à utiliser une seule fois par la personne qui prépare la tablette. */
public class ReglagesActivity extends Activity {
    private static final int BLEU = 0xFF0D47A1;
    private static final int GRIS = 0xFFE0E0E0;
    private static final int VERT = 0xFF1B5E20;
    private static final int ROUGE = 0xFFB71C1C;

    private static final String[] FLECHES = {"↖", "", "↗", "←", "", "→", "↙", "↓", "↘"};
    private static final String[] NOMS_EMPLACEMENTS = {
        "En haut à gauche", "", "En haut à droite",
        "À gauche au milieu", "", "À droite au milieu",
        "En bas à gauche", "En bas au centre", "En bas à droite",
    };

    private LinearLayout page;

    @Override
    protected void onCreate(Bundle etat) {
        super.onCreate(etat);
        page = new LinearLayout(this);
        page.setOrientation(LinearLayout.VERTICAL);
        page.setPadding(dp(24), dp(24), dp(24), dp(48));
        ScrollView defilement = new ScrollView(this);
        defilement.addView(page);
        setContentView(defilement);
    }

    @Override
    protected void onResume() {
        super.onResume();
        dessiner(); // l'état a pu changer dans les paramètres d'Android
    }

    private void dessiner() {
        page.removeAllViews();

        texte("Boutons faciles", 28, BLEU, true);

        boolean actif = serviceActif();
        texte("1. Activer les boutons", 20, Color.BLACK, true);
        texte(actif ? "✔ Les boutons sont actifs." : "✘ Les boutons ne sont pas encore actifs.",
                18, actif ? VERT : ROUGE, true);
        if (!actif) {
            texte("Dans la page qui s'ouvre, touche « Boutons faciles », puis l'interrupteur "
                    + "« Utiliser Boutons faciles », puis « Autoriser ».",
                    16, Color.DKGRAY, false);
        }
        bouton(actif ? "Ouvrir les paramètres d'accessibilité" : "Activer les boutons",
                new Intent(Settings.ACTION_ACCESSIBILITY_SETTINGS));
        if (!actif) {
            texte("Android affiche « Paramètre restreint » ? Ouvre la fiche de "
                    + "l'appli ci-dessous, touche les 3 points ⋮ en haut à droite, puis "
                    + "« Autoriser les paramètres restreints ». Reviens ensuite ici et recommence.",
                    16, Color.DKGRAY, false);
            bouton("Ouvrir la fiche de l'appli", ficheAppli());
        }

        if (Build.VERSION.SDK_INT >= 30) {
            boolean protege = getPackageManager().isAutoRevokeWhitelisted();
            texte("2. Garder les boutons pour toujours", 20, Color.BLACK, true);
            texte(protege ? "✔ Android ne mettra pas l'appli en veille."
                            : "✘ Android peut mettre l'appli en veille au bout de quelques mois.",
                    18, protege ? VERT : ROUGE, true);
            if (!protege) {
                texte("Dans la fiche de l'appli, désactive "
                        + "« Suspendre activité appli si inutilisée ».", 16, Color.DKGRAY, false);
                bouton("Ouvrir la fiche de l'appli", ficheAppli());
            }
        }

        texte("Emplacement", 20, Color.BLACK, true);
        choixEmplacement();
        texte("Taille", 20, Color.BLACK, true);
        choix(Reglages.TAILLE, Reglages.taille(this),
                new String[] {"Normale", "Grande", "Très grande"}, new Object[] {68, 88, 112});
        texte("Transparence", 20, Color.BLACK, true);
        choix(Reglages.OPACITE, Reglages.opacite(this),
                new String[] {"Aucune", "Un peu", "Beaucoup"}, new Object[] {100, 75, 50});
        texte("Nom du bouton rouge", 20, Color.BLACK, true);
        choix(Reglages.NOM_QUITTER, Reglages.nomQuitter(this),
                new String[] {"Quitter", "Accueil"}, new Object[] {"Quitter", "Accueil"});
    }

    private boolean serviceActif() {
        AccessibilityManager am = getSystemService(AccessibilityManager.class);
        for (AccessibilityServiceInfo info : am.getEnabledAccessibilityServiceList(
                AccessibilityServiceInfo.FEEDBACK_ALL_MASK)) {
            if (getPackageName().equals(info.getResolveInfo().serviceInfo.packageName)) {
                return true;
            }
        }
        return false;
    }

    private Intent ficheAppli() {
        return new Intent(Settings.ACTION_APPLICATION_DETAILS_SETTINGS,
                Uri.fromParts("package", getPackageName(), null));
    }

    private void choixEmplacement() {
        int actuel = Reglages.position(this);
        for (int ligne = 0; ligne < 3; ligne++) {
            LinearLayout rangee = rangee();
            for (int colonne = 0; colonne < 3; colonne++) {
                int i = ligne * 3 + colonne;
                Button b = boutonChoix(FLECHES[i], i == actuel, Reglages.POSITION, i);
                b.setTextSize(TypedValue.COMPLEX_UNIT_SP, 28);
                b.setPadding(0, 0, 0, 0);
                b.setContentDescription(NOMS_EMPLACEMENTS[i]);
                if (Reglages.EMPLACEMENTS[i] == 0) {
                    b.setVisibility(View.INVISIBLE);
                }
                rangee.addView(b);
            }
        }
    }

    private void choix(String cle, Object actuel, String[] noms, Object[] valeurs) {
        LinearLayout rangee = rangee();
        for (int i = 0; i < noms.length; i++) {
            rangee.addView(boutonChoix(noms[i], valeurs[i].equals(actuel), cle, valeurs[i]));
        }
    }

    private LinearLayout rangee() {
        LinearLayout rangee = new LinearLayout(this);
        page.addView(rangee, new LinearLayout.LayoutParams(
                dp(420), LinearLayout.LayoutParams.WRAP_CONTENT));
        return rangee;
    }

    private Button boutonChoix(String nom, boolean choisi, final String cle, final Object valeur) {
        Button b = new Button(this);
        b.setText(nom);
        b.setAllCaps(false);
        b.setTextSize(TypedValue.COMPLEX_UNIT_SP, 16);
        b.setTextColor(choisi ? Color.WHITE : Color.BLACK);
        b.setBackgroundTintList(ColorStateList.valueOf(choisi ? BLEU : GRIS));
        b.setSelected(choisi);
        b.setLayoutParams(new LinearLayout.LayoutParams(0, dp(60), 1));
        b.setOnClickListener(new View.OnClickListener() {
            @Override
            public void onClick(View v) {
                SharedPreferences.Editor e = Reglages.prefs(ReglagesActivity.this).edit();
                if (valeur instanceof Integer) {
                    e.putInt(cle, (Integer) valeur);
                } else {
                    e.putString(cle, (String) valeur);
                }
                e.apply(); // le service écoute les réglages et se redessine aussitôt
                dessiner();
            }
        });
        return b;
    }

    private void bouton(String nom, final Intent intent) {
        Button b = new Button(this);
        b.setText(nom);
        b.setAllCaps(false);
        b.setTextSize(TypedValue.COMPLEX_UNIT_SP, 18);
        b.setTextColor(Color.WHITE);
        b.setBackgroundTintList(ColorStateList.valueOf(BLEU));
        b.setOnClickListener(new View.OnClickListener() {
            @Override
            public void onClick(View v) {
                try {
                    startActivity(intent);
                } catch (ActivityNotFoundException e) {
                    Toast.makeText(ReglagesActivity.this,
                            "Page introuvable : ouvre les Paramètres de la tablette.",
                            Toast.LENGTH_LONG).show();
                }
            }
        });
        page.addView(b, new LinearLayout.LayoutParams(dp(420), dp(64)));
    }

    private void texte(String contenu, int taille, int couleur, boolean gras) {
        TextView t = new TextView(this);
        t.setText(contenu);
        t.setTextSize(TypedValue.COMPLEX_UNIT_SP, taille);
        t.setTextColor(couleur);
        if (gras) {
            t.setTypeface(Typeface.DEFAULT_BOLD);
        }
        t.setPadding(0, dp(taille >= 20 ? 24 : 4), 0, dp(4));
        page.addView(t);
    }

    private int dp(int valeur) {
        return Math.round(valeur * getResources().getDisplayMetrics().density);
    }
}
