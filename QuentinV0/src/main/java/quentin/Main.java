package quentin;

import javax.swing.SwingUtilities;

import quentin.Gui.QuentinApp;

// punto di partenza: apre la finestra del gioco.

// invokeLater chiede a quel thread di eseguire QuentinApp.start()
public class Main{

    public static void main(String[] args){
        SwingUtilities.invokeLater(() -> QuentinApp.start());
    }
}
