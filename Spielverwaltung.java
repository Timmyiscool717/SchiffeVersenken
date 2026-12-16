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
    //private Schiff [] schiffe = new Schiff[9];
    private Spieler spieler1,spieler2;
    private Spieler aktuellerSpieler;
    private boolean gesetzt;
    private boolean horizontal;
    
    public Netzwerk netzwerk1;
    private JFrame frame;
    private JLabel statusLabel;
    private boolean spielBeendet = false;
    
    private final char[][] eigenesFeld = new char[10][10];
    private final char[][] gegnerFeld = new char[10][10];

    private SpielGUI gui;
    private int eigeneTreffer = 0;
    private int gegnerTreffer = 0;
    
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
        
        gui = new SpielGUI(this);
        
        /** spielverwaltung.verbinde ist in Main ausgegraut für Tests,
         * gegnerPLatziert in SpielGUI auf true für Tests
         */
        //gui.eigenerSpielplan.klickbar(true);
        //setStatus("PLatziere deine Schiffe");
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
    
    
    public void verbinde(boolean alsHost, String ip, int port) {
        Thread thread = new Thread(() -> {
            try {
                netzwerk1 = new Netzwerk();
                netzwerk1.setListener(this);

                if (alsHost) {
                    setStatus("Warte auf den zweiten Spieler auf Port " + port + " ...");
                    netzwerk1.start(port);
                    gui.gegnerSpielplan.amZug = true;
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
        /**if (statusLabel != null) {
            SwingUtilities.invokeLater(() -> statusLabel.setText(text));
            
        }*/
        gui.setNachricht(text);
        System.out.println(text);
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
        SwingUtilities.invokeLater(() -> verarbeiteNachricht(nachricht));
        
    }
    public void verarbeiteNachricht(String nachricht){
        int x = 0;
        int y = 0;
        
        if(nachricht.length() > 6 && nachricht.charAt(6)== '|'){
            x = Integer.parseInt(nachricht.substring(7,8));
            y = Integer.parseInt(nachricht.substring(8,9));
            nachricht = nachricht.substring(0,6);
        }
        System.out.println(nachricht);
        System.out.println(x+" " + y);
        switch(nachricht){
            case "READY":
                gui.eigenerSpielplan.klickbar(true);
                setStatus("Platziere deine Schiffe");
                System.out.println("nachricht");
                break;
            case "Schiffe platziert":
                gui.gegnerPlatziert = true;
                if(gui.gegnerPlatziert && gui.drehen.getText() == "Fertig"){
                    gui.starteSchiessen();
                }
                break;
            case "Schuss":
                if(gui.eigenerSpielplan.spielfeld[x][y].getIcon()!= null){
                    netzwerk1.send("Erfolg|"+x+y);
                    gegnerTreffer+=1;
                    gui.gegnerFortschritt.setText("versenke Schiff durch Gegner: "+gegnerTreffer+"/30");
                    gui.eigenerSpielplan.spielfeld[x][y].setBackground(Color.RED);
                }else{
                    netzwerk1.send("Fehler|"+x+y);
                }
                if(gegnerTreffer < 30){
                    gui.gegnerSpielplan.amZug = true;
                    setStatus("Versenke die Schiffe des Gegners! - Du bist am Zug");
                }
                break;
            case "Erfolg":
                gui.gegnerSpielplan.spielfeld[x][y].setBackground(Color.RED);
                eigeneTreffer += 1;
                gui.eigenerFortschritt.setText("eigene versenkteSchiffe: "+eigeneTreffer+"/30");
                if(eigeneTreffer == 30){
                    gui.gegnerSpielplan.setEnabled(false);
                    setStatus("Du hast gewonnen");
                    netzwerk1.send("Verloren");
                    //netzwerk1.schliessen();
                }
                break;
            case "Fehler":
                gui.gegnerSpielplan.spielfeld[x][y].setBackground(Color.GRAY);
                break;
            case "Verloren":
                gui.gegnerSpielplan.setEnabled(false);
                setStatus("Du hast verloren");
                //netzwerk1.schliessen();
                break;
        }
    }
}
