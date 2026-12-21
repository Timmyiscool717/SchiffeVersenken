import javax.swing.*;
import java.awt.*;
import java.awt.event.*;
import javax.imageio.ImageIO;
import javax.swing.*;
import java.awt.image.BufferedImage;
import java.io.File;
import java.io.IOException;

/**
 * Beschreiben Sie hier die Klasse Main.
 * 
 * @author (Ihr Name) 
 * @version (eine Versionsnummer oder ein Datum)
 */
public class Main
{
    // Instanzvariablen - ersetzen Sie das folgende Beispiel mit Ihren Variablen
    private JFrame frame;
    private JTextField ipField;
    private JTextField portField;
    private JRadioButton hostButton;
    private JRadioButton clientButton;
    private JRadioButton botButton;
    private String bColor = "#9b9b9b";
    private JTextField ipText;
    private JTextField portText;
    private JPanel netzwerk;
    private JLabel ipLabel ;
    private ImageIcon seekarte;

    public static void main (String[] args){
        SwingUtilities.invokeLater(() -> new Main().Startfenster());
    
    }

    /**
     * Ein Beispiel einer Methode - ersetzen Sie diesen Kommentar mit Ihrem eigenen
     * 
     * @param  y    ein Beispielparameter für eine Methode
     * @return        die Summe aus x und y
     */
    public void  Startfenster(){
        frame = new JFrame("Schiffe Versenken");
        frame.setDefaultCloseOperation(JFrame.EXIT_ON_CLOSE);
        frame.setSize(1000, 800);
        frame.setLocationRelativeTo(null);
        frame.setBackground(Color.RED);
        ImageIcon icon = new ImageIcon("bild_verschaerft.png");
        seekarte = new ImageIcon("seekarte.png");
        
        /**JPanel root = new JPanel(new BorderLayout(10, 10));
        root.setBorder(BorderFactory.createEmptyBorder(20,20,20,20));
        JLabel title = new JLabel(icon);
        title.setSize(5,5);
        root.add(title, BorderLayout.NORTH);*/
        
        //HintergrundBild root = new JPanel(new GridLayout(3,1,20,20));
        HintergrundBild root = new HintergrundBild(seekarte);
        root.setLayout(new GridLayout(3,1,20,20));
        root.setBackground(new Color(102,56,30));
        root.setPreferredSize(new Dimension(1000,800));
        root.setSize(1000,800);
        JLabel title = new JLabel(icon);
        title.setSize(20,20);
        root.add(title);
        
        JPanel center = new JPanel(new GridBagLayout());
        center.setOpaque(false);
        GridBagConstraints c = new GridBagConstraints();
        c.insets = new Insets(15, 15, 15, 15);
        //c.anchor = GridBagConstraints.WEST; 
        
        hostButton = new JRadioButton("Spiel hosten", true);
        hostButton.setFont(new Font("Arial", Font.BOLD, 30));
        hostButton.setOpaque(false);
        
        clientButton = new JRadioButton("Beitreten");
        clientButton.setFont(new Font("Arial", Font.BOLD, 30));
        clientButton.setOpaque(false);
        
        botButton = new JRadioButton("Gegen Bot");
        botButton.setFont(new Font("Arial", Font.BOLD, 30));
        botButton.setOpaque(false);
        
        ButtonGroup group = new ButtonGroup();
        group.add(hostButton);
        group.add(clientButton);
        group.add(botButton);
        c.gridx = 0;c.gridy = 0;
        center.add(hostButton, c);
        c.gridx = 1;
        center.add(clientButton, c);
        c.gridx = 2;
        center.add(botButton,c);
        
        
        netzwerk = new JPanel(new GridLayout(2,2,10,10));
        netzwerk.setOpaque(false);
        ipLabel = new JLabel("IP-Adresse des Hosts:");
        ipLabel.setFont(new Font("Arial", Font.PLAIN, 15));
        netzwerk.add(ipLabel);
        ipText = new JTextField("192.168.1.1",15);
        netzwerk.add(ipText);
        JLabel portLabel = new JLabel("Port:");
        portLabel.setFont(new Font("Arial", Font.PLAIN, 15));
        netzwerk.add(portLabel);
        portText = new JTextField("8080", 8);
        netzwerk.add(portText);
        c.gridx = 1; c.gridy = 1;
        //c.gridwidth = 3;
        center.add(netzwerk,c);
        
        /**c.gridx = 0; c.gridy = 1;
        center.add(new JLabel("IP-Addresse des Hosts:"),c);
        ipField = new JTextField("192.168.1.1",15);
        c.gridx = 1;
        center.add(ipField, c );
        
        c.gridx = 0; c.gridy = 2;
        center.add(new JLabel("Port:"), c);
        portField = new JTextField("8080", 8);
        c.gridx = 1;
        center.add(portField, c);*/
        
        //root.add(center, BorderLayout.CENTER);
        root.add(center);
        
        JButton start = new JButton("Starten");
        start.addActionListener(e -> starten());
        //start.setSize(50,20);
        start.setFont(new Font("Arial",Font.BOLD,20));
        start.setBackground(Color.BLACK);
        start.setForeground(Color.WHITE);
            
        JPanel bottom = new JPanel();
        bottom.setOpaque(false);
        bottom.add(start);
        root.add(bottom);
        //root.add(bottom, BorderLayout.SOUTH);
        
        /**hostButton.addActionListener(e -> ipField.setEnabled(false));
        clientButton.addActionListener(e -> ipField.setEnabled(true));
        botButton.addActionListener(e -> ipField.setEnabled(false));
        ipField.setEnabled(false);*/
        
        hostButton.addActionListener(e -> interfaceSwitch(1));
        clientButton.addActionListener(e -> interfaceSwitch(2));
        botButton.addActionListener(e -> interfaceSwitch(3));
        ipText.setEnabled(false);
        
        
        //frame.setContentPane(root);
        frame.add(root);
        frame.setVisible(true);
    }
    private void starten(){
        int port;
        // portField zu portText umgeaendert
        try {
            port = Integer.parseInt(portText.getText().trim());
            if (port < 1 || port > 65535) throw new NumberFormatException();
        } catch (NumberFormatException ex) {
            JOptionPane.showMessageDialog(frame,
                "Bitte einen gültigen Port zwischen 1 und 65535 angeben.","Fehler", JOptionPane.ERROR_MESSAGE);
            return;
        }
        boolean host = hostButton. isSelected();
        boolean bot = botButton.isSelected();
        String ip = ipText.getText().trim();
        
        frame.dispose();
        
        Spielverwaltung spiel = new Spielverwaltung(host, bot);
        if(!bot){
            spiel.verbinde(host,ip,port);
        }
    }
    private void interfaceSwitch(int type){
        if(type == 1){
            ipText.setEnabled(false);
            portText.setEnabled(true);
        }else if(type == 2){
            ipText.setEnabled(true);
            portText.setEnabled(true);
        }else{
            ipText.setEnabled(false);
            portText.setEnabled(false);
        }
    }
}
