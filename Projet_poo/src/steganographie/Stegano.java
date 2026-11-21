package steganographie;
import java.awt.image.BufferedImage;
import java.io.File;
import java.io.IOException;

import javax.imageio.ImageIO;
/**
     *  La classe Steganographie permet de dissimuler un texte ASCII dans une image Png ARGB et de l'extraire
 *  Choix de tag: tag de début: <STG> et tag de fin </STG>
 *  a classe est organisée en deux niveaux :
 *   <ul>
 *     <li>les méthodes qui travaillent sur un {@link BufferedImage} (utilisées par la GUI) ;</li>
 *     <li>les méthodes qui travaillent avec des chemins de fichiers (utilisées par la CLI) :
 *         elles lisent/écrivent le fichier puis appellent les méthodes du premier niveau.</li>
 *   </ul>
 *
 * @author KASDI IMENE
   */
public class Stegano {
    public static final String START_TAG= "<STG>";
    public static final String END_TAG= "</STG>";

    /**
     * verifie si l'image contient un canal alpha
     * @param img image deja chargée
     */
    private static void checkAlpha(BufferedImage img) {
        if (!img.getColorModel().hasAlpha()) {
            throw new IllegalArgumentException(
                    "L'image doit contenir un canal alpha (PNG ARGB) ; JPEG/JPG est refusé");
        }
    }
    /**
     * Charge une image et vérifie qu'elle possède un canal alpha.
     * @param path le chemin du fichier png exemple : "test-image/image.png"
     * @throws  IOException si le fichier est illisible ou de format non reconnu
     * @return BufferedImage
      */
    public static BufferedImage load(String path) throws IOException {
        BufferedImage img = ImageIO.read(new File(path));
        if (img == null) {
            throw new IOException("Format d'image non reconnu");
        }
        checkAlpha(img);
        int type = img.getType();
        if (type != BufferedImage.TYPE_INT_ARGB && type != BufferedImage.TYPE_4BYTE_ABGR) {
            BufferedImage copy = new BufferedImage(
                    img.getWidth(), img.getHeight(), BufferedImage.TYPE_INT_ARGB);
            for (int y = 0; y < img.getHeight(); y++) {
                for (int x = 0; x < img.getWidth(); x++) {
                    copy.setRGB(x, y, img.getRGB(x, y));
                }
            }
            img = copy;
        }
        return img;
    }
    /**
     * Ecrit b dans les 2bit de poids faible du pixel numero i , on utilise les opérateurs java bit a bit ( décalage >>>(remplissage avec 0 et << , And & et le Or |) pour le masque des 2 bits de poids faible de chaque composante du pixel et cacher le caractere b sur 4*2bits
     * @param img l'image png RGBA dans laquelle on va dissimuler le texte ASCII
     * @param i Numero du pixel dans lequel on cachera le caractère b sur les 2 bits de poids faible de chacune de ses composantes a,r,g,b
     * @param b désigne un seul caractère du texte ASCII sur 8 bits  l'on cache sur les 4 composantes


     */
    private static void writeByte(BufferedImage img, int i, int b){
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
        int rgb= (a<<24)|(r<<16)|(g<<8)|bl ;
             img.setRGB(x,y,rgb);

    }

    /**
     *
     * @param img img l'image png RGBA dans laquelle on va extraire du texte ASCII
     * @param i Numero du pixel dans lequel on extrait le caractère caché sur les 2 bits de poids faible de chacune de ses composantes a,r,g,b
     * @return le caractere caché dans le pixel sous forme d'un int sur 8bits
     *
     */
    private static int readByte(BufferedImage img, int i){
        int x= i% img.getWidth();
        int y= i/img.getWidth();
        int p= img.getRGB(x,y);
        return ((p>>>24)&3)<<6 |((p>>>16)&3)<<4|((p>>>8)&3)<<2 | (p&3);
    }

    /**
     * verifie si les pixels i, i+1, i+2, i+3 contiennent "«, S, T, G" . Elle renvoie false dès qu’un pixel est différent.
     * @param img l'image ARGB dans laquelle charcher le tag de fin
     * @param i le pixel
     * @return true si le tag de fin est trouvé false sinon
     */
    private static boolean findENDTAG(BufferedImage img , int i){
        for (int k=0; k<END_TAG.length();k++){
            if(readByte(img,k+i)!= END_TAG.charAt(k)){
                return false;
            }
        }
        return true;
    }

    /**
     *Cache un texte ASCII dans l'image et l'enregistre en PNG. version GUI
     * @param img  l'image ARGB dans laquelle cacher le texte

     * @param text La chaine de caracteres ASCII que l'on veut cacher dans l'image
     * @throws IllegalArgumentException si l'image n'a pas d'alpha, si le texte n'est pas ASCII,
     *                                  contient le tag de fin, ou est trop long pour l'image
     * @see #load(String) 
     * @see #writeByte(BufferedImage, int, int) 
     */
    public static void hideText(BufferedImage img,String text ) {
checkAlpha(img);
        if(text.contains(END_TAG)){
            throw new IllegalArgumentException("Le texte ne doit pas contenir la séquence : '"+ END_TAG+ "'");
        }
        for(char c: text.toCharArray()){
            //convertit la chaine de caracteres en tableau de caracteres
            if(c>127){
                throw new IllegalArgumentException("Caractere non ASCII : "+ c);
            }

        }

        long capacity = (long)img.getWidth()* img.getHeight() - START_TAG.length()- END_TAG.length();
        if ( text.length() > capacity){
            throw new IllegalArgumentException("Texte trop long "+ text.length()+">"+capacity+"caracteres");
        }
        String str = START_TAG+text+END_TAG;
        for(int p=0 ; p<str.length() ; p++){
            writeByte(img,p,str.charAt(p));
        }


    }
    /**
     *Cache un texte ASCII dans l'image et l'enregistre en PNG.Version CLI
     * @param inputPng Chaine de caractere désignant le chemin vers l'image de départ ou l'on souhaite cacher du texte
     * @param outputPng Chaine de caractere désignant le chemin vers la nouvelle image qui contient le texte caché
     * @param text La chaine de caracteres ASCII que l'on veut cacher dans l'image
     * @throws IOException si la lecture ou ecriture echoue
     * @see #hideText(BufferedImage, String)
     * */
    public static void hideText(String inputPng , String outputPng,String text ) throws IOException{

        BufferedImage img = load(inputPng);
        hideText(img,text);
        ImageIO.write(img,"png",new File(outputPng));

    }

    /**
     *  * Extrait le texte caché dans une image en mémoire : vérifie le tag de début,
      * lit les caractères un par un jusqu'au tag de fin, puis renvoie le texte lu.

         * @param img l'image ARGB à analyser
        * @return le texte caché
        * @throws IllegalArgumentException si l'image n'a pas de canal alpha
       * @throws IllegalStateException    si le tag de début ou le tag de fin est introuvable
      * @see #readByte(BufferedImage, int)

     */
    public static String extractText(BufferedImage img){
checkAlpha(img);
        long capacity= (long)img.getHeight()*img.getWidth();
        //verifier si le tag de debut existe
        if (capacity < START_TAG.length() + END_TAG.length()) {
            throw new IllegalStateException("Cette image ne contient aucun message caché");
        }
        for(int k=0 ;k<START_TAG.length();k++){
            if(readByte(img,k)!=START_TAG.charAt(k)){
                throw new IllegalStateException("Cette image ne contient aucun message cache");
            }
        }
        StringBuilder text = new StringBuilder();
        int i = START_TAG.length();
        while (i + END_TAG.length() <= capacity && !findENDTAG(img, i)) {
            text.append((char) readByte(img, i));
            i++;
        }
        if (i + END_TAG.length() > capacity) {
            throw new IllegalStateException("Tag de fin introuvable");
        }
        return text.toString();
    }
    /**
     * Charge l'image
     *  Vérifie que le tag de début est là
     *  Lit les caractères un par un jusqu'à trouver le tag de fin
     *  Renvoie le texte lu
     * @param png le chemin du fichier png, exemple : "test-image/image.png"
     * @return String :texte extrait
     * @throws IOException si la lecture echoue
     * @see #extractText(BufferedImage)
     */
    public static String extractText(String png)throws IOException{

     return  extractText(load(png));
    }
}


