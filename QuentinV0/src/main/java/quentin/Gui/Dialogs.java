package quentin.Gui;

// i pop-up che il gioco deve mostrare.
public interface Dialogs{

    // pie rule: chiede al Bianco (umano) se vuole cambiare lato. true = sì
    boolean askSwap();

    // mostra chi ha vinto
    void showGameOver(String message);

    // mostra il testo delle regole
    void showRules(String text);
}