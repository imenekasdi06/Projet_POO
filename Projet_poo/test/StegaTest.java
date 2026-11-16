import steganographie.Steganographie;

import javax.imageio.ImageIO;
import java.awt.image.BufferedImage;
import java.io.File;
import java.io.IOException;
import java.nio.file.Files;
import java.nio.file.Path;
import java.nio.file.StandardCopyOption;
import java.io.IOException;
import steganographie.Steganographie;

/**
 * @author Kasdi Imene
 * Cette classe est un test de la Steganographie, dans cette classe nous avons testé des images png avec et sans canal alpha, jpg (sans-alpha)ainsi qu'une petite qui peut pas contenir un text caché ,cette derniere est créé avec la methode creerImagePng(String path,int width,int height),les autres sont déja disponible dans le dossier test-images et on utilise la methode copierImage(String originale,String copie) a fin d'eviter d'ecraser la vraie photo
 */
public class StegaTest{
    public static void copierImage(String originale, String copie) throws IOException {
        Files.copy(Path.of(originale), Path.of(copie), StandardCopyOption.REPLACE_EXISTING);
    }
    public static void creerImagePng(String path,int width,int height)throws IOException{
        BufferedImage img=new BufferedImage(width,height,BufferedImage.TYPE_INT_ARGB);
        for(int y=0;y<height;y++){
            for (int x=0;x<width;x++){
                img.setRGB(x,y,0xFF475569);
            }
        }
        ImageIO.write(img,"png",new File(path));
    }
    public static void main(String[] args){

        try{
            //image png normale
            copierImage("test-images/rgba.png","test-images/rgba-copie.png");
            Steganographie.hideText("test-images/rgba-copie.png","test-images/rgba-copie.png","ICI le texte cache");
            System.out.println("Relu: "+Steganographie.extractText("test-images/rgba-copie.png"));
            //caractere non ASCII
            try {
                copierImage("test-images/rgba.png", "test-images/rgba-copie.png");
                Steganographie.hideText("test-images/rgba-copie.png", "test-images/rgba-copie.png", "ICI le texte caché");
           System.err.println("Echec:caracteres non ASCII pris en compte");
            }catch(IllegalArgumentException a){
                System.out.println("OK texte ASCII refusé "+a.getMessage());
            }
            //  Texte trop long (petite.png : 17 max)
            try{
creerImagePng("test-images/petite.png",5,5);
Steganographie.hideText("test-images/petite.png","test-images/petite-copie.png","Cette image contient 25 pixels 8 d'entre eux sont reserves au tags donc il en  reste 17 pixels , ce texte est trop long ");
System.err.println("Echec: Text trop long accepté");
            }
            catch(IllegalArgumentException a){
                System.out.println("OK , texte refusé "+a.getMessage());
            }
// image jpg
            try{
                copierImage("test-images/image.jpg","test-images/image-copie.jpg");
                Steganographie.hideText("test-images/image-copie.jpg","test-images/image-copie.jpg","Ici le texte a cacher");
                System.err.println("Echec :image sans alpha acceptée");
            }catch (IllegalArgumentException a){
                System.out.println("OK, refusé: "+a.getMessage());
            }

            //image png sans alpha
            try{
                copierImage("test-images/sans-alpha.png","test-images/sans-alpha-copie.png");
                Steganographie.hideText("test-images/sans-alpha-copie.png","test-images/sans-alpha.png","Ici le texte a cacher");
                System.err.println("Echec :image sans alpha acceptée");
            }catch (IllegalArgumentException a){
                System.out.println("OK, refusé: "+a.getMessage());
            }
        }catch(IOException e){
            System.err.println("Erreur de fichier :"+e.getMessage());
        }
    }}