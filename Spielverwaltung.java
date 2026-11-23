import java.awt.*;
import java.util.concurrent.ConcurrentLinkedQueue;
import java.awt.event.*;
import javax.swing.*;
import javax.swing.text.DefaultCaret;
import java.awt.image.BufferedImage;
import javax.imageio.ImageIO;
import java.io.IOException;
import java.lang.Exception;
import javax.swing.Timer;
import javafx.scene.media.Media;
import javafx.scene.media.MediaPlayer;
import java.io.File;
import javax.swing.JFileChooser;
import javax.swing.filechooser.FileNameExtensionFilter;
 

public class Spielverwaltung implements Netzwerk.Listener
{
    // Instanzvariablen - ersetzen Sie das folgende Beispiel mit Ihren Variablen
    private boolean host;
    private Schiff [] schiffe = new Schiff[9];
    private Spieler spieler1,spieler2;
    private Spieler aktuellerSpieler;
    private boolean gesetzt;
    private boolean horizontal;
    
    private Netzwerk netzwerk1;
    private JFrame frame;
    private JLabel statusLabel;
    private boolean spielBeendet = false;
    
    private final char[][] eigenesFeld = new char[10][10];
    private final char[][] gegnerFeld = new char[10][10];

    /**
     * Konstruktor für Objekte der Klasse Spielverwaltung
     */
    public Spielverwaltung(boolean host)
    {
        this.host = host;
        
        
        spieler1 = new Spieler();
        spieler2 = new Spieler();
        aktuellerSpieler = spieler1;
        gesetzt = false;
        horizontal = false;
        
        SpielGUI gui = new SpielGUI();
    }

    public void spielerWechsel()
    {
        
        if (aktuellerSpieler == spieler1)
        {
            spieler1 = aktuellerSpieler;
            aktuellerSpieler = spieler2;
        } else
        {
            spieler2 = aktuellerSpieler;
            aktuellerSpieler = spieler1;
        }
    }
    
    public Spieler nichtAktuellerSpieler()
    {
        if (aktuellerSpieler == spieler1)
        {
            return spieler2;
        } else
        {
            return spieler1;
        }
    }
    
    public void schiffePlatzieren(int pPosX,int pPosY){
        int[] laengen = {2, 2, 2, 2, 3, 3, 3, 4, 4, 5};
        for (int laenge : laengen){
            while(!gesetzt){
                int x = pPosX;
                int y = pPosY;
                int endeY;
                int endeX;
                if(horizontal){
                     endeX = x + (laenge-1);
                     endeY = y;
                }else{
                     endeY = y + (laenge -1);
                     endeX = x;
                }
                if (endeX >= 10 || endeY >= 10) continue;
                
                
                
                /**boolean frei = true;
                for(int i = 0; i < laenge; i++) {
                    if ((eigenesFeld[x + laenge-1][y]||eigenesFeld[x][y + laenge-1]) != '.') {
                        frei = false;
                        break;
                    }
                
                }*/ 
            }
        
        }
    }
    public void verbinde(boolean alsHost, String ip, int port) {
        Thread thread = new Thread(() -> {
            try {
                netzwerk1 = new Netzwerk();
                netzwerk1.setListener(this);

                if (alsHost) {
                    setStatus("Warte auf den zweiten Spieler auf Port " + port + " ...");
                    netzwerk1.start(port);
                } else {
                    setStatus("Verbinde mit " + ip + ":" + port + " ...");
                    netzwerk1.client(ip, port);
                }
                setStatus("Verbunden. Warte auf Spielstart ...");
                netzwerk1.send("READY");
            } catch (Exception e) {
                SwingUtilities.invokeLater(() -> {
                    setStatus("Verbindung fehlgeschlagen.");
                    JOptionPane.showMessageDialog(frame,
                        "Verbindung konnte nicht hergestellt werden:\n" +
                        e.getMessage(),
                        "Netzwerkfehler", JOptionPane.ERROR_MESSAGE);
                });
            }
        }, "Netzwerk-Verbindung");
        thread.setDaemon(true);
        thread.start();
    }
    private void setStatus(String text) {
        if (statusLabel != null) {
            SwingUtilities.invokeLater(() -> statusLabel.setText(text));
        }
    }
    @Override
    public void verbindungGeschlossen() {
        SwingUtilities.invokeLater(() -> {
            if (!spielBeendet) {
                setStatus("Netzwerkverbindung beendet.");
                JOptionPane.showMessageDialog(frame,
                    "Die Verbindung zum anderen Spieler wurde beendet.",
                    "Verbindung getrennt", JOptionPane.WARNING_MESSAGE);
            }
        });
    }

    @Override
    public void verbindungsfehler(Exception e) {
        SwingUtilities.invokeLater(() -> {
            if (!spielBeendet) {
                setStatus("Netzwerkfehler.");
                JOptionPane.showMessageDialog(frame,
                    "Netzwerkfehler:\n" + e.getMessage(),
                    "Netzwerkfehler", JOptionPane.ERROR_MESSAGE);
            }
        });
    }
    @Override
    public void nachrichtEmpfangen(String nachricht) {
        //SwingUtilities.invokeLater(() -> verarbeiteNachricht(nachricht));
    }
}
