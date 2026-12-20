import java.awt.*;
import javax.swing.*;
import java.awt.event.*;
import java.awt.image.BufferedImage;
import javax.imageio.ImageIO;
import java.io.IOException;
import java.io.File;
//232, 193, 114
/**
 * Beschreiben Sie hier die Klasse SpielGUI.
 * 
 * @author (Ihr Name) 
 * @version (eine Versionsnummer oder ein Datum)
 */
public class SpielGUI extends JFrame
{
    // Instanzvariablen - ersetzen Sie das folgende Beispiel mit Ihren Variablen
    public JFrame fenster = new JFrame();
    //private JPanel hauptPanel = new JPanel();
    private ImageIcon pergament = new ImageIcon("pergament.png");
    private HintergrundBild hauptPanel = new HintergrundBild(pergament);
    //private JLabel spielbrettAnzeige;
    private JPanel eigeneSeite = new JPanel();
    private JPanel buttons = new JPanel();
    public JPanel info = new JPanel();
    public JButton drehen, schiff2, schiff3, schiff4, schiff5 ;
    public Karte eigenerSpielplan = new Karte(this,false);
    public Karte gegnerSpielplan = new Karte(this,true);
    private JPanel eigenerPlanPanel = new JPanel();
    private JPanel gegnerSeite = new JPanel();
    private JPanel spielFortschritt = new JPanel();
    public JLabel eigenerFortschritt = new JLabel("eigene versenkte Schiffe: 0/30");
    public JLabel gegnerFortschritt = new JLabel("versenkte Schiffe durch Gegner: 0/30");
    
    private JLabel status;
    public JButton menu = new JButton("zurück zum Menü");
    
    private int anzahlSchiff2 = 4;
    private int anzahlSchiff3 = 3;
    private int anzahlSchiff4 = 2;
    private int anzahlSchiff5 = 1;
    
    public Spielverwaltung spiel;
    
    public boolean gegnerPlatziert = false;
    public boolean bot;
    //private BufferedImage spielbrettBild;
    //private ImageIcon spielbrettBild = new ImageIcon("beispiel_spielbrett_schiffeversenken.png");
    /**
     * Konstruktor für Objekte der Klasse SpielGUI
     */
    public SpielGUI(Spielverwaltung pSpiel)
    {
        spiel = pSpiel;
        bot = spiel.bot;
        
        fenster.add(hauptPanel);
        fenster.setTitle("Schiffe versenken");
        //fenster.setSize(1000, 900);
        fenster.setMinimumSize(new Dimension(1600, 1000));
        //fenster.setMinimumSize(new Dimension(900, 700));
        fenster.setBackground(Color.BLUE);
        fenster.setDefaultCloseOperation(JFrame.EXIT_ON_CLOSE);
        
        /**spielbrettAnzeige = new JLabel(spielbrettBild);
        fenster.add(spielbrettAnzeige);
        fenster.pack();**/
        fenster.setVisible(true);
        
        hauptPanel.setLayout(new GridLayout(1,2,30,0));
        hauptPanel.setBorder(BorderFactory.createEmptyBorder(70,90,70,90));
        //hauptPanel.setBackground(new Color(237, 200, 126));
        hauptPanel.setBackground(new Color(102,56,30));
        
        //spielFortschritt.setLayout(new GridLayout(1,2,0,0));
        spielFortschritt.setOpaque(false);
        
        spielFortschritt.setLayout(new GridBagLayout());
        GridBagConstraints f = new GridBagConstraints();
        
        f.gridx = 0;
        f.gridy = 0;
        f.weightx = 1.0;
        f.anchor = GridBagConstraints.WEST;
        f.fill = GridBagConstraints.HORIZONTAL;
        eigenerFortschritt.setFont(new Font("Arial", Font.ITALIC, 20));
        spielFortschritt.add(eigenerFortschritt,f);
        
        f.gridx = 1;
        f.anchor = GridBagConstraints.EAST;
        f.weightx = 0.0;
        gegnerFortschritt.setFont(new Font("Arial", Font.ITALIC, 20));
        spielFortschritt.add(gegnerFortschritt,f);
        
        eigeneSeite.setLayout(new BorderLayout(30,30));
        eigeneSeite.setOpaque(false);
        JLabel titelEigeneSeite = new JLabel("eigener Spielplan", SwingConstants.CENTER);
        titelEigeneSeite.setFont(new Font("Arial", Font.BOLD, 25));
        
        eigenerSpielplan.klickbar(false);
        
        eigeneSeite.add(eigenerSpielplan,BorderLayout.CENTER);
        eigeneSeite.add(titelEigeneSeite, BorderLayout.NORTH);
        
        buttons.setLayout(new GridLayout(1,5,10,0));
        buttons.setOpaque(false);
        
        drehen = new JButton("Horizontal");
        drehen.addActionListener(e-> drehenKlick());
        drehen.setBackground(Color.BLACK);
        drehen.setForeground(Color.WHITE);
        buttons.add(drehen);
        
        schiff2 = new JButton("2er Schiff (4)");
        schiff2.addActionListener(e-> schiffLaengeKlick(2));
        schiff2.setBackground(Color.BLACK);
        schiff2.setForeground(Color.WHITE);
        buttons.add(schiff2);
        
        schiff3 = new JButton("3er Schiff (3)");
        schiff3.addActionListener(e-> schiffLaengeKlick(3));
        schiff3.setBackground(Color.BLACK);
        schiff3.setForeground(Color.WHITE);
        buttons.add(schiff3);
        
        schiff4 = new JButton("4er Schiff (2)");
        schiff4.addActionListener(e-> schiffLaengeKlick(4));
        schiff4.setBackground(Color.BLACK);
        schiff4.setForeground(Color.WHITE);
        buttons.add(schiff4);
        
        schiff5 = new JButton("5er Schiff (1)");
        schiff5.addActionListener(e-> schiffLaengeKlick(5));
        schiff5.setBackground(Color.BLACK);
        schiff5.setForeground(Color.WHITE);
        buttons.add(schiff5);
        
        eigeneSeite.add(buttons,BorderLayout.SOUTH);        
        
        gegnerSeite.setLayout(new BorderLayout(30,30));
        gegnerSeite.setOpaque(false);
        JLabel titelGegnerSeite = new JLabel("gegnerischer Spielplan", SwingConstants.CENTER);
        titelGegnerSeite.setFont(new Font("Arial", Font.BOLD, 25));
        titelGegnerSeite.setOpaque(false);
        status = new JLabel("Platziere Schiffe");
        status.setOpaque(false);
        status.setFont(new Font("Arial", Font.ITALIC, 20));
        
        info.setLayout(new GridBagLayout());
        info.setOpaque(false);
        GridBagConstraints g = new GridBagConstraints();
        //g.insets = new Insets(5,0,5,0);
        
        g.gridx = 0;
        g.gridy = 0;
        g.weightx = 1.0;
        g.anchor = GridBagConstraints.WEST;
        g.fill = GridBagConstraints.HORIZONTAL;
        info.add(status,g);
        
        g.gridx = 1;
        g.gridy = 0;
        g.weightx = 0.0;
        g.anchor = GridBagConstraints.EAST;
        menu.addActionListener(e-> spiel.fensterSchliessen());
        menu.setBackground(Color.BLACK);
        menu.setForeground(Color.WHITE);
        info.add(menu,g);
        
        
        gegnerSpielplan.klickbar(false);
        gegnerSeite.add(gegnerSpielplan,BorderLayout.CENTER);
        gegnerSeite.add(titelGegnerSeite, BorderLayout.NORTH);
        gegnerSeite.add(info, BorderLayout.SOUTH);
        
        hauptPanel.add(eigeneSeite);
        hauptPanel.add(gegnerSeite);
        
        fenster.pack();
    }

    /**
     * Ein Beispiel einer Methode - ersetzen Sie diesen Kommentar mit Ihrem eigenen
     * 
     * @param  y    ein Beispielparameter für eine Methode
     * @return        die Summe aus x und y
     */
    public void beispielMethode()
    {
        //Karte spielplan = new Karte();
        //hauptPanel.add(spielplan);
    }
    public void drehenKlick(){
        if((drehen.getText()).equals("Vertikal")){
            eigenerSpielplan.horizontal = true;
            drehen.setText("Horizontal");
        }else{
            eigenerSpielplan.horizontal = false;
            drehen.setText("Vertikal");
        }
        
    }
    public void schiffLaengeKlick(int pLaenge){
        eigenerSpielplan.schiffLaenge = pLaenge;
    }
    public void schiffPlatziert(int pSchiffLaenge){
        switch(pSchiffLaenge){
            case 2:
                anzahlSchiff2 = anzahlSchiff2 - 1;
                schiff2.setText("2er Schiff (" + anzahlSchiff2 + ")");
                if(anzahlSchiff2 < 1){
                    schiff2.setEnabled(false);
                    eigenerSpielplan.schiffLaenge = 0;
                }
                break;
            case 3:
                anzahlSchiff3 = anzahlSchiff3 - 1;
                schiff3.setText("3er Schiff (" + anzahlSchiff3 + ")");
                if(anzahlSchiff3 < 1){
                    schiff3.setEnabled(false);
                    eigenerSpielplan.schiffLaenge = 0;
                }
                break;
            case 4:
                anzahlSchiff4 = anzahlSchiff4 - 1;
                schiff4.setText("4er Schiff (" + anzahlSchiff4 + ")");
                if(anzahlSchiff4 < 1){
                    schiff4.setEnabled(false);
                    eigenerSpielplan.schiffLaenge = 0;
                }
                break;
            case 5:
                anzahlSchiff5 = anzahlSchiff5 - 1;
                schiff5.setText("5er Schiff (" + anzahlSchiff5 + ")");
                schiff5.setEnabled(false);
                eigenerSpielplan.schiffLaenge = 0;
                break;
        }
        if(anzahlSchiff2 == 0 && anzahlSchiff3 == 0 && anzahlSchiff4 == 0 && anzahlSchiff5 == 0){
            drehen.setText("Fertig");
            drehen.setEnabled(false);
            eigenerSpielplan.klickbar(false);
            //System.out.println("Schiffe Platziert");
            if(!bot){
                spiel.netzwerk1.send("Schiffe platziert");
            }else{
                gegnerPlatziert = true;
            }
            
            
            if(gegnerPlatziert){
                starteSchiessen();
            }
        }
    }
    public void setNachricht(String pStatus){
        status.setText(pStatus);
    }
    public void platzierenStarten(){
        eigenerSpielplan.klickbar(true);
    }
    public void starteSchiessen(){
        gegnerSpielplan.klickbar(true);
        setNachricht("Versenke die Schiffe des Gegners!");
        /**eigeneSeite.remove(drehen);
        eigeneSeite.remove(schiff2);
        eigeneSeite.remove(schiff3);
        eigeneSeite.remove(schiff4);
        eigeneSeite.remove(schiff5);*/
        eigeneSeite.remove(buttons);
        eigeneSeite.add(spielFortschritt,BorderLayout.SOUTH);
        eigeneSeite.revalidate();
        eigeneSeite.repaint();
        
    }
    public void schuss(int x, int y){
        spiel.netzwerk1.send("Schuss|"+x+y);
    }
    public void botSchiessen(int x, int y){
        spiel.botSchiessen(x,y);
    }
}
