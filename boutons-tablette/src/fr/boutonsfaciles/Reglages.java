package fr.boutonsfaciles;

import android.content.Context;
import android.content.SharedPreferences;
import android.view.Gravity;

/** Réglages partagés entre l'écran de configuration et les boutons. */
final class Reglages {
    static final String POSITION = "emplacement"; // « position » en version 1.0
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
    private static final int PREMIER_EN_BAS = 6;
    private static final int POSITION_DEFAUT = 8; // en bas à droite
    private static final int TAILLE_DEFAUT = 88;
    private static final int OPACITE_DEFAUT = 100;

    private Reglages() {}

    static SharedPreferences prefs(Context c) {
        return c.getSharedPreferences("reglages", Context.MODE_PRIVATE);
    }

    static int position(Context c) {
        return prefs(c).getInt(POSITION, POSITION_DEFAUT);
    }

    /** En bas, les boutons sont côte à côte et peu hauts, pour cacher le moins possible. */
    static boolean enBas(Context c) {
        return position(c) >= PREMIER_EN_BAS;
    }

    /** Côté d'un bouton carré, en dp ; les boutons du bas en sont déduits. */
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
