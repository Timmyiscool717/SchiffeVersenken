import javax.swing.*;
import java.awt.*;
/**
 * Beschreiben Sie hier die Klasse HintergrundBild.
 * 
 * @author (Ihr Name) 
 * @version (eine Versionsnummer oder ein Datum)
 */
public class HintergrundBild extends JPanel
{
    // Instanzvariablen - ersetzen Sie das folgende Beispiel mit Ihren Variablen
    private ImageIcon hintergund;

    /**
     * Konstruktor für Objekte der Klasse HintergrundBild
     */
    public HintergrundBild(ImageIcon hintergrund)
    {
        this.hintergund = hintergrund;
    }

    /**
     * Ein Beispiel einer Methode - ersetzen Sie diesen Kommentar mit Ihrem eigenen
     * 
     * @param  y    ein Beispielparameter für eine Methode
     * @return        die Summe aus x und y
     */
    public void beispielMethode(int y)
    {
        // tragen Sie hier den Code ein
        
    }
    @Override 
    protected void paintComponent(Graphics g){
        super.paintComponent(g);
        if(hintergund.getImage() != null){
            //g.drawImage(hintergund.getImage(), getWidth()/2 - 500, getHeight()/2 - 400, 1000, 800, this);
            g.drawImage(hintergund.getImage(),0,0, getWidth(), getHeight(), this);
        }else{
            System.out.println("Bild konnte nicht geladen werden");
        }
        
    }
}