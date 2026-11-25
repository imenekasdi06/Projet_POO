package fichiers;

import javax.imageio.ImageIO;

import metadata.ImageMetadata;
import metadata.MetadataReader;

import java.awt.image.BufferedImage;
import java.io.File;
import java.io.IOException;
import java.nio.file.Files;
import java.nio.file.Path;
import java.nio.file.StandardCopyOption;

/**
 * Outils de manipulation de fichiers images (copie, création).
 */
public class OutilsImage {

    /** Copie un fichier sans écraser l'original. */
    public static void copierImage(String originale, String copie) throws IOException {
        Files.copy(Path.of(originale), Path.of(copie), StandardCopyOption.REPLACE_EXISTING);
    }

    /** Crée un PNG ARGB uni de la taille donnée. */
    public static void creerImagePng(String path, int largeur, int hauteur) throws IOException {
        BufferedImage img = new BufferedImage(largeur, hauteur, BufferedImage.TYPE_INT_ARGB);
        for (int y = 0; y < hauteur; y++) {
            for (int x = 0; x < largeur; x++) {
                img.setRGB(x, y, 0xFF475569);
            }
        }
        ImageIO.write(img, "png", new File(path));
    }
    
    /** Lit une image et affiche ses métadonnées EXIF. */
  
    /** Vérifie que la lecture d'un fichier invalide lève bien une IOException. */
    public static void testerFichierInvalide(MetadataReader reader, String titre, String chemin) {
        System.out.println("=== " + titre + " (" + chemin + ") ===");
        try {
            reader.read(Path.of(chemin));
            System.err.println("Echec : le fichier invalide a été accepté");
        } catch (IOException e) {
            System.out.println("OK, fichier refusé : " + e.getMessage());
        }
    }
}