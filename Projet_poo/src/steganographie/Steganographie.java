package steganographie;
import java.awt.image.BufferedImage;
import java.io.File;
import java.io.IOException;
import java.nio.Buffer;
import javax.imageio.ImageIO;
/**
     *  La classe Steganographie permet de dissimuler un texte ASCII dans une image Png ARGB et de l'extraire
 *  Choix de tag: tag de début: STG» et tag de fin «STG
 * @author KASDI IMENE
   */
public class Steganographie {
    public static final String tagDebut= "STG»";
    public static final String tagFin= "«STG";
    /**
     * Charge une image et vérifie qu'elle possède un canal alpha.
     * @param path le chemin du fichier png exemple : D:\Downloads\image.png
     * @throws  IOException
      */
    public static BufferedImage load(String path)throws IOException{
        File file= new File(path);
        BufferedImage img= ImageIO.read(file);
        if(img==null){
            throw new IOException("Format d image non reconnu ");
        }
        if(img.getColorModel().hasAlpha()==false){
            throw new IllegalArgumentException("L'image a fournir doit contenir un canal alpha (Png ARGB) ; JPEG/JPG est refusé ");
        }
        return img;
    }
    /**
     * Ecrit b dans les 2bit de poids faible du pixel numero i , on utilise les opérateurs java bit a bit ( décalage >>>(remplissage avec 0 et << , And & et le Or |) pour le masque des 2 bits de poids faible de chaque composante du pixel et cacher le caractere b sur 4*2bits
     * @param img l'image png RGBA dans laquelle on va dissimuler le texte ASCII
     * @param i Numero du pixel dans lequel on cachera le caractère b sur les 2 bits de poids faible de chacune de ses composantes a,r,g,b
     * @param b désigne un seul caractère du texte ASCII sur 8 bits  l'on cache sur les 4 composantes

     */
    public static void writeByte(BufferedImage img, int i, int b){
        int x = i % img.getWidth();  // Extraire la colonne de i
        int y= i /img.getWidth();     //Extraire la ligne de i
        int p= img.getRGB(x,y);     // Retourne  un pixel sous forme d'un int sur 32bits, utilisant le modèle de couleur RGB par défaut et l'espace colorimétrique sRGB.
        // xxxxxxxx & 0xFC == xxxxxxxx&11111100 == xxxxxx00
        // yyyyyyyy & 3== yyyyyyyy &00000011== 000000yy
        // xxxxxx00 | 000000yy == xxxxxxxxyy
        int a = (p>>>24)&0xFC | (b>>>6)&3;
        int r = (p>>>16)&0xFC | (b>>>4)&3;
        int g = (p>>>8)&0xFC | (b>>>2)&3;
        int bl=p&0xFC | b &3;
        //On remet tout en place
        int rgb= (a<<24)|(r<<16)|(p<<8)|bl ;
             img.setRGB(x,y,rgb);

    }

    /**
     *
     * @param img img l'image png RGBA dans laquelle on va extraire du texte ASCII
     * @param i Numero du pixel dans lequel on extrait le caractère caché sur les 2 bits de poids faible de chacune de ses composantes a,r,g,b
     * @return le caractere caché dans le pixel sous forme d'un int sur 8bits
     */
    public static int readByte(BufferedImage img, int i){
        int x= i% img.getWidth();
        int y= i/img.getWidth();
        int p= img.getRGB(x,y);
        return ((p>>>24)&3)<<6 |((p>>>16)&3)<<4|((p>>>8)&3)<<2 | (p&3);
    }

    /**
     * verifie si les pixels i, i+1, i+2, i+3 contiennent "«, S, T, G" . Elle renvoie false dès qu’un pixel est différent.
     * @param img
     * @param i le pixel
     * @return
     */
    public static boolean findTagFin(BufferedImage img , int i){
        for (int k=0; k<tagFin.length();k++){
            if(readByte(img,k+i)!= tagFin.charAt(k)){
                return false;
            }
        }
        return true;
    }

    /**
     *Cache un texte ASCII dans l'image et l'enregistre en PNG.
     * @param inputPng Chaine de caractere désignant le chemin vers l'image de départ ou l'on souhaite cacher du texte
     * @param outputPng Chaine de caractere désignant le chemin vers la nouvelle image qui contient le texte caché
     * @param text La chaine de caracteres ASCII que l'on veut cacher dans l'image
     * @throws IOException
     * @see #load(String) 
     * @see #writeByte(BufferedImage, int, int) 
     */
    public static void hideText(String inputPng , String outputPng,String text ) throws IOException{
        for(char c: text.toCharArray()){   //convertit la chaine de caracteres en tableau de caracteres
            if(c>127){
                throw new IllegalArgumentException("Caractere non ASCII : "+ c);
            }
            if(text.contains(tagFin)){
                throw new IllegalArgumentException("Le texte ne doit pas contenir la séquence : '"+ tagFin+ "'");
            }
        }
        BufferedImage img = load(inputPng);
        long capacity = (long)img.getWidth()* img.getHeight() - tagDebut.length()- tagFin.length();
        if ( text.length() > capacity){
            throw new IllegalArgumentException("Texte trop long "+ text.length()+">"+capacity+"caracteres");
        }
        String str = tagDebut+text+tagFin;
        for(int p=0 ; p<str.length() ; p++){
            writeByte(img,p,str.charAt(p));
        }
        ImageIO.write(img,"png",new File(outputPng));

    }

    /**
     * Charge l'image
     *  Vérifie que le tag de début est là
     *  Lit les caractères un par un jusqu'à trouver le tag de fin
     *  Renvoie le texte lu
     * @param png
     * @return
     * @throws IOException
     */
    public static String extractText(String png)throws IOException{
        BufferedImage img= load(png);
        long capacity= (long)img.getHeight()*img.getWidth();
        //verifier si le tag de debut existe

        for(int k=0 ;k<tagDebut.length();k++){
            if(readByte(img,k)!=tagDebut.charAt(k)){
                throw new IllegalArgumentException("Cette image ne contient aucun message cache");
            }
        }
        String text= "";
        int i= tagDebut.length();
        while(i+tagFin.length()<capacity && !findTagFin(img,i) ){
           text= text + (char)readByte(img,i);
           i++;
        }
        if(i+tagFin.length()<capacity ){
            throw new IllegalArgumentException("Tag de fin introuvable");
        }
        return text;
    }
}


