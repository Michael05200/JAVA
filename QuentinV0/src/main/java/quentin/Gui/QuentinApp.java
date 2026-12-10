package quentin.Gui;

import java.awt.Dimension;
import java.awt.Toolkit;
import java.awt.event.KeyEvent;
import java.awt.event.WindowAdapter;
import java.awt.event.WindowEvent;

import javax.swing.JFrame;
import javax.swing.JMenu;
import javax.swing.JMenuBar;
import javax.swing.JMenuItem;
import javax.swing.KeyStroke;
import javax.swing.UIManager;
import javax.swing.WindowConstants;

// crea e mostra la finestra del gioco, con il menu "Partita" e "Aiuto"
public class QuentinApp{

    private static final int PAUSA_AI_MS = 350;     // pausa prima di ogni mossa dell'AI

    // da chiamare sul thread della finestra (lo fa Main con SwingUtilities.invokeLater)
    public static void start(){
        // aspetto "nativo" del sistema operativo (su Mac sembra un'app del Mac)
        try{
            UIManager.setLookAndFeel(UIManager.getSystemLookAndFeelClassName());
        }
        catch (Exception ex){
            // se non ci riesce, resta l'aspetto standard di Swing
        }

        JFrame finestra = new JFrame("Quentin");
        finestra.setDefaultCloseOperation(WindowConstants.DISPOSE_ON_CLOSE);

        QuentinPanel pannello = new QuentinPanel(new SwingDialogs(finestra), PAUSA_AI_MS);

        // quando la finestra si chiude, fermo un eventuale calcolo dell'AI in corso
        finestra.addWindowListener(new WindowAdapter(){
            @Override
            public void windowClosed(WindowEvent e){
                pannello.dispose();
            }
        });

        finestra.setContentPane(pannello);
        finestra.setJMenuBar(costruisciMenu(finestra, pannello));

        finestra.pack();                                    // dimensione in base al contenuto
        finestra.setMinimumSize(new Dimension(600, 700));
        finestra.setLocationRelativeTo(null);               // al centro dello schermo
        finestra.setVisible(true);
    }

    private static JMenuBar costruisciMenu(JFrame finestra, QuentinPanel pannello){
        // menu "Partita": Nuova partita (Cmd+N su Mac, Ctrl+N altrove) ed Esci
        JMenu menuPartita = new JMenu("Partita");

        JMenuItem nuova = new JMenuItem("Nuova partita");
        nuova.setAccelerator(KeyStroke.getKeyStroke(KeyEvent.VK_N,
                Toolkit.getDefaultToolkit().getMenuShortcutKeyMaskEx()));
        nuova.addActionListener(e -> pannello.newGame());

        JMenuItem esci = new JMenuItem("Esci");
        esci.addActionListener(e -> finestra.dispose());

        menuPartita.add(nuova);
        menuPartita.addSeparator();
        menuPartita.add(esci);

        // menu "Aiuto": Regole del gioco
        JMenu menuAiuto = new JMenu("Aiuto");
        JMenuItem regole = new JMenuItem("Regole del gioco");
        regole.addActionListener(e -> pannello.showRules());
        menuAiuto.add(regole);

        JMenuBar barra = new JMenuBar();
        barra.add(menuPartita);
        barra.add(menuAiuto);
        return barra;
    }
}
