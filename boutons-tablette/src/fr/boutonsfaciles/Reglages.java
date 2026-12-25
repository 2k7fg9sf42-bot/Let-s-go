package fr.boutonsfaciles;

import android.content.Context;
import android.content.SharedPreferences;
import android.view.Gravity;

/** Réglages partagés entre l'écran de configuration et les boutons. */
final class Reglages {
    static final String POSITION = "position";
    static final String TAILLE = "taille";
    static final String OPACITE = "opacite";
    static final String NOM_QUITTER = "nom_quitter";

    /** Emplacements possibles, dans l'ordre d'une grille 3 x 3 (0 = case non proposée). */
    static final int[] EMPLACEMENTS = {
        Gravity.TOP | Gravity.LEFT, 0, Gravity.TOP | Gravity.RIGHT,
        Gravity.CENTER_VERTICAL | Gravity.LEFT, 0, Gravity.CENTER_VERTICAL | Gravity.RIGHT,
        Gravity.BOTTOM | Gravity.LEFT, Gravity.BOTTOM | Gravity.CENTER_HORIZONTAL,
        Gravity.BOTTOM | Gravity.RIGHT,
    };
    static final int EN_BAS_AU_CENTRE = 7;

    private static final int POSITION_DEFAUT = 5; // à droite, au milieu
    private static final int TAILLE_DEFAUT = 88;
    private static final int OPACITE_DEFAUT = 100;

    private Reglages() {}

    static SharedPreferences prefs(Context c) {
        return c.getSharedPreferences("reglages", Context.MODE_PRIVATE);
    }

    static int position(Context c) {
        return prefs(c).getInt(POSITION, POSITION_DEFAUT);
    }

    /** Côté d'un bouton, en dp. */
    static int taille(Context c) {
        return prefs(c).getInt(TAILLE, TAILLE_DEFAUT);
    }

    /** Opacité, en pourcentage. */
    static int opacite(Context c) {
        return prefs(c).getInt(OPACITE, OPACITE_DEFAUT);
    }

    static String nomQuitter(Context c) {
        return prefs(c).getString(NOM_QUITTER, "Quitter");
    }
}
