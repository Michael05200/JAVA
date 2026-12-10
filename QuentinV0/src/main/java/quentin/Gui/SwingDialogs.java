package quentin.Gui;

import java.awt.Component;

import javax.swing.BorderFactory;
import javax.swing.JOptionPane;
import javax.swing.JScrollPane;
import javax.swing.JTextArea;


public class SwingDialogs implements Dialogs{
    private Component parent;   // la finestra del gioco: i pop-up compaiono centrati su di lei

    public SwingDialogs(Component parent){
        this.parent = parent;
    }

    @Override
    public boolean askSwap(){
        String messaggio = "Il Nero ha aperto. Vuoi cambiare lato (pie rule)?\n"
                         + "Se accetti prendi il posto del Nero, con la sua pietra,\n"
                         + "e l'avversario gioca col Bianco.";

        int risposta = JOptionPane.showConfirmDialog(parent, messaggio, "Pie rule",
                JOptionPane.YES_NO_OPTION, JOptionPane.QUESTION_MESSAGE);

        return risposta == JOptionPane.YES_OPTION;
    }

    @Override
    public void showGameOver(String message){
        JOptionPane.showMessageDialog(parent, message, "Partita finita",
                JOptionPane.INFORMATION_MESSAGE);
    }

    @Override
    public void showRules(String text){
        // il testo è lungo: lo metto in un'area di testo con la barra di scorrimento
        JTextArea area = new JTextArea(text, 18, 48);
        area.setEditable(false);        // solo da leggere
        area.setLineWrap(true);         // va a capo da solo
        area.setWrapStyleWord(true);    // senza spezzare le parole
        area.setCaretPosition(0);       // parte dall'inizio del testo
        area.setBorder(BorderFactory.createEmptyBorder(6, 8, 6, 8));   // un po' di margine

        JOptionPane.showMessageDialog(parent, new JScrollPane(area), "Regole di Quentin",
                JOptionPane.INFORMATION_MESSAGE);
    }
}