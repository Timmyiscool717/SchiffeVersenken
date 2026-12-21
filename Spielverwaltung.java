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
    public boolean bot;
    //private Schiff [] schiffe = new Schiff[9];
    private Spieler spieler1,spieler2;
    private Spieler aktuellerSpieler;
    private boolean gesetzt;
    private boolean horizontal;
    
    public Netzwerk netzwerk1;
    //private Jgui.fenster gui.fenster;
    private JLabel statusLabel;
    private boolean spielBeendet = false;
    
    private final char[][] eigenesFeld = new char[10][10];
    private final char[][] gegnerFeld = new char[10][10];
    private char[][] botFeld = new char[10][10];
    private int [] schiffe = {2,2,2,2,3,3,3,4,4,5};
    
    private SpielGUI gui;
    private int eigeneTreffer = 0;
    private int gegnerTreffer = 0;
    private int botHorizontal;
    /**
     * Konstruktor für Objekte der Klasse Spielverwaltung
     */
    public Spielverwaltung(boolean host, boolean bot)
    {
        this.host = host;
        this.bot = bot;
        
        spieler1 = new Spieler();
        spieler2 = new Spieler();
        aktuellerSpieler = spieler1;
        gesetzt = false;
        horizontal = false;
        
        gui = new SpielGUI(this);
        
        if(bot){
            //System.out.println("Bot");
            gui.eigenerSpielplan.klickbar(true);
            setStatus("Platziere deine Schiffe");
            int posX;
            int posY;
            for(int i = 0; i < 10; i++){
                for(int j = 0; j < 10; j++){
                    botFeld[j][i] = '.';
                }
            }
            for(int i = 0; i < 10; i++){
                boolean platziert = false;
                while(!platziert){
                    posX = (int) (Math.random() * 10);
                    posY = (int) (Math.random() * 10);
                    if(((int)(Math.random()*2)) == 0){
                        if(botPlatzierbar(posX,posY,true,schiffe[i])){
                            for(int j = posX; j  < posX + schiffe[i]; j++){
                                botFeld[j][posY] = 'S';
                            }
                            platziert = true;
                        }
                    }else{
                        if(botPlatzierbar(posX,posY,false,schiffe[i])){
                            for(int j = posY; j  < posY + schiffe[i]; j++){
                                botFeld[posX][j] = 'S';
                            }
                            platziert = true;
                        }
                    }
                }
            }
            for(int i = 0; i < 10; i++){
                for(int j = 0; j < 10; j++){
                    System.out.print(botFeld[j][i]);
                    
                }
                System.out.println("|");
            }
            gui.gegnerSpielplan.amZug = true;
        }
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
                    setStatus("Verbinde mit " + ip + " : " + port + " ...");
                    netzwerk1.client(ip, port);
                }
                setStatus("Verbunden. Warte auf Spielstart ...");
                netzwerk1.send("READY");
            } catch (Exception e) {
                SwingUtilities.invokeLater(() -> {
                    setStatus("Verbindung fehlgeschlagen.");
                    JOptionPane.showMessageDialog(gui.fenster,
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
    }
    @Override
    public void verbindungGeschlossen() {
        SwingUtilities.invokeLater(() -> {
            if (!spielBeendet) {
                setStatus("Netzwerkverbindung beendet.");
                JOptionPane.showMessageDialog(gui.fenster,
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
                JOptionPane.showMessageDialog(gui.fenster,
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
        //System.out.println(nachricht);
        //System.out.println(x+" " + y);
        switch(nachricht){
            case "READY":
                gui.eigenerSpielplan.klickbar(true);
                gui.info.remove(gui.menu);
                gui.info.revalidate();
                gui.info.repaint();
                setStatus("Platziere deine Schiffe");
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
                    gui.gegnerFortschritt.setText("versenkte Schiff durch Gegner: "+gegnerTreffer+"/30");
                    gui.eigenerSpielplan.spielfeld[x][y].setBackground(Color.RED);
                    if(gegnerTreffer < 30){
                        setStatus("Versenke die Schiffe des Gegners! - Du bist am Zug");
                    }
                }else{
                    netzwerk1.send("Fehler|"+x+y);
                    gui.eigenerSpielplan.spielfeld[x][y].setBackground(Color.GRAY);
                    if(gegnerTreffer < 30){
                        gui.gegnerSpielplan.amZug = true;
                        setStatus("Versenke die Schiffe des Gegners! - Du bist am Zug");
                    }
                }
                break;
            case "Erfolg":
                gui.gegnerSpielplan.spielfeld[x][y].setBackground(Color.RED);
                eigeneTreffer += 1;
                gui.eigenerFortschritt.setText("eigene versenkteSchiffe: "+eigeneTreffer+"/30");
                gui.gegnerSpielplan.amZug = true;
                if(eigeneTreffer == 30){
                    gui.gegnerSpielplan.setEnabled(false);
                    setStatus("Du hast gewonnen");
                    netzwerk1.send("Verloren");
                    spielende(true);
                    
                    //netzwerk1.schliessen();
                }
                break;
            case "Fehler":
                gui.gegnerSpielplan.spielfeld[x][y].setBackground(Color.GRAY);
                break;
            case "Verloren":
                gui.gegnerSpielplan.setEnabled(false);
                setStatus("Du hast verloren");
                spielende(false);
                //netzwerk1.schliessen();
                break;
        }
    }
    private boolean botPlatzierbar(int x, int y, boolean horizontal, int Schiffslaenge){
        boolean platzierbar = true;
        if(horizontal){
            if(x + Schiffslaenge > 9){
                return false;
            }
            for(int i = x; i < x + Schiffslaenge; i++){
                if(botFeld[i][y] == 'S'){
                    platzierbar = false;
                }
            }
        }
        else{
            if(y + Schiffslaenge > 9){
                return false;
            }
            for(int i = y; i < y + Schiffslaenge; i++){
                if(botFeld[x][i] == 'S'){
                    platzierbar = false;
                }
            }
        }
        return platzierbar;
    }
    public void botSchiessen(int x,int y){
        if(botFeld[x][y] == 'S'){
            eigeneTreffer += 1;
            gui.eigenerFortschritt.setText("eigene versenkteSchiffe: "+eigeneTreffer+"/30");
            gui.gegnerSpielplan.spielfeld[x][y].setBackground(Color.RED);
            if(eigeneTreffer >= 30){
                gui.gegnerSpielplan.setEnabled(false);
                setStatus("Du hast gewonnen");
                gui.gegnerSpielplan.amZug = false;
                spielende(true);
            }
        }
        else{
            botTreffen();
        }
    }
    public void botTreffen(){
        int schussX;
        int schussY;
        do {
            schussX = (int) (Math.random() * 10);
            schussY = (int) (Math.random() * 10);
         }while(gui.eigenerSpielplan.spielfeld[schussX][schussY].getBackground() != Color.WHITE);
        if(gui.eigenerSpielplan.spielfeld[schussX][schussY].getIcon()!= null){
            gegnerTreffer +=1;
            gui.gegnerFortschritt.setText("versenkte Schiffe durch Gegner: "+gegnerTreffer+"/30");
            gui.eigenerSpielplan.spielfeld[schussX][schussY].setBackground(Color.RED);
            if(gegnerTreffer >= 30){
                gui.gegnerSpielplan.setEnabled(false);
                setStatus("Du hast verloren");
                gui.gegnerSpielplan.amZug = false;
                spielende(false);
            }
            else{
                botTreffen();
            }
        }
        else{
            gui.eigenerSpielplan.spielfeld[schussX][schussY].setBackground(Color.GRAY);
        }
    }
    public void spielende(boolean gewonnen){
        int option;
        if(gewonnen){
            option = JOptionPane.showConfirmDialog(gui.fenster,"Du hast gewonnen. Möchtest du zum Menü zurückkehren? ",
            "Spiel beendet", JOptionPane.OK_CANCEL_OPTION, JOptionPane.INFORMATION_MESSAGE);
        }else{
            option = JOptionPane.showConfirmDialog(gui.fenster,"Du hast verloren. Möchtest du zum Menü zurückkehren? ",
            "Spiel beendet", JOptionPane.OK_CANCEL_OPTION, JOptionPane.INFORMATION_MESSAGE);
        }
        if(option == JOptionPane.OK_OPTION){
            gui.fenster.dispose();
            SwingUtilities.invokeLater(() -> new Main().Startfenster());
        }
    }
    public void fensterSchliessen(){
        
        if(host && netzwerk1.server != null && !netzwerk1.server.isClosed()){
            try{
                netzwerk1.server.close();
            }catch(IOException ignored)  {
            }
            netzwerk1.schliessen();
        }
        gui.fenster.dispose();
        SwingUtilities.invokeLater(() -> new Main().Startfenster());
    }
}
