# Boutons faciles

Petite appli Android qui affiche en permanence deux gros boutons, **Retour** et **Quitter**, par-dessus l'écran d'accueil et les jeux en plein écran. Pensée pour une personne âgée sur tablette (Nokia T20, Android 13).

- Une fois activée, elle le reste, même après un redémarrage.
- « Quitter » ramène à l'écran d'accueil choisi sur la tablette (Senior Home par exemple).
- Emplacement, taille, transparence et nom du bouton rouge se règlent dans l'appli.
- Aucune permission demandée : pas d'accès à Internet, pas de lecture de l'écran.

## Comment ça marche

`BoutonsService` est un service d'accessibilité. C'est le seul type d'appli qu'Android autorise à la fois à s'afficher au-dessus d'un jeu en plein écran et à déclencher « Retour » et « Accueil ». `ReglagesActivity` est l'écran de configuration.

## Fabriquer l'APK

```bash
sudo apt install aapt apksigner dalvik-exchange zipalign openjdk-21-jdk-headless
./build.sh   # → build/boutons-faciles.apk
```

La clé de signature est créée au premier lancement dans `build/cle.jks` et n'est pas versionnée. Avec une autre clé, il faut désinstaller l'ancienne version avant d'installer la nouvelle, puis réactiver les boutons.
