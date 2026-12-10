package quentin.Gui;

import java.awt.BorderLayout;
import java.awt.FlowLayout;
import java.awt.Font;
import java.awt.GridBagConstraints;
import java.awt.GridBagLayout;
import java.awt.Insets;
import java.util.List;

import javax.swing.BorderFactory;
import javax.swing.JButton;
import javax.swing.JComboBox;
import javax.swing.JLabel;
import javax.swing.JPanel;
import javax.swing.SwingConstants;
import javax.swing.SwingUtilities;
import javax.swing.SwingWorker;
import javax.swing.Timer;

import quentin.Game;
import quentin.Move;
import quentin.MoveResult;
import quentin.Point;
import quentin.Stone;
import quentin.Ai.Strategy;


public class QuentinPanel extends JPanel{

    private static final Integer[] DIMENSIONI = {5, 7, 9, 11, 13, 15, 19};
    private static final int DIMENSIONE_INIZIALE = 13;

    public static final String RULES_TEXT = """
            Quentin è un gioco di connessione per due giocatori, senza pareggi.

            OBIETTIVO
            Il Nero deve collegare il bordo alto con quello basso, il Bianco il bordo sinistro con quello destro, con una catena di pietre ortogonalmente adiacenti (le diagonali non collegano).

            IL TURNO
            1. Il giocatore di turno piazza una pietra del proprio colore su un incrocio vuoto. Il Nero muove per primo.
            2. Poi ogni territorio viene riempito con pietre del colore che ha la maggioranza di pietre adiacenti. In caso di parità, con pietre del colore dell'avversario di chi ha appena mosso.
            3. A fine turno, due pietre dello stesso colore in diagonale devono avere almeno un vicino ortogonale in comune dello stesso colore. Altrimenti la mossa è illegale e va scelta un'altra.

            DEFINIZIONI
            Regione: gruppo di punti vuoti ortogonalmente adiacenti. Territorio: regione in cui ogni punto ha almeno due pietre adiacenti.

            PASSARE
            Si passa solo se non c'è nessuna mossa legale.

            PIE RULE
            Al suo primo turno il Bianco può, invece di muovere, cambiare lato: prende il posto del Nero (con la pietra già giocata) e l'avversario gioca col Bianco.

            COMANDI
            Clicca su un incrocio per giocare. In alto scegli la dimensione e chi controlla ciascun lato (persona o AI), poi premi "Nuova partita".
            """;

    //pezzi dell'interfaccia: 
    private Dialogs dialogs;
    private BoardPanel boardPanel;
    private JLabel stato = new JLabel(" ", SwingConstants.LEFT);       // "Turno del Nero – Giocatore 1 (Umano)"
    private JLabel messaggio = new JLabel(" ", SwingConstants.LEFT);   // "Quel punto è già occupato." ecc.
    private JComboBox<Integer> sceltaDimensione = new JComboBox<>(DIMENSIONI);
    private JComboBox<PlayerType> sceltaGiocatore1 = new JComboBox<>(PlayerType.values());
    private JComboBox<PlayerType> sceltaGiocatore2 = new JComboBox<>(PlayerType.values());
    private JButton bottoneNuova = new JButton("Nuova partita");
    private JButton bottonePassa = new JButton("Passa");
    private Timer timerAI;      // una piccola pausa prima di ogni mossa dell'AI

    //stato della partita 
    private Game game;
    private PlayerType[] tipi = {PlayerType.HUMAN, PlayerType.HUMAN};   // indice 0 = Giocatore 1, 1 = Giocatore 2
    private Strategy[] strategie = new Strategy[2];                     // null = umano
    private int partitaNumero;          // cambia a ogni nuova partita: serve a scartare risposte "vecchie" dell'AI
    private boolean aiStaPensando;
    private SwingWorker<Move, Void> calcoloAI;

    public QuentinPanel(Dialogs dialogs, int pausaAIms){
        super(new BorderLayout());
        this.dialogs = dialogs;
        this.game = new Game(DIMENSIONE_INIZIALE);
        this.boardPanel = new BoardPanel(game);

        this.timerAI = new Timer(pausaAIms, e -> avviaMossaAI());
        this.timerAI.setRepeats(false);     // scatta una volta sola

        add(costruisciPannelloAlto(), BorderLayout.NORTH);
        add(boardPanel, BorderLayout.CENTER);
        add(costruisciPannelloBasso(), BorderLayout.SOUTH);

        // cosa succede quando si clicca la scacchiera o i bottoni
        boardPanel.setPointListener(p -> clicSullaScacchiera(p));
        bottoneNuova.addActionListener(e -> newGame());
        bottonePassa.addActionListener(e -> passa());

        sceltaDimensione.setSelectedItem(DIMENSIONE_INIZIALE);
        newGame();
    }

    // costruzione dell'interfaccia 

    private JPanel costruisciPannelloAlto(){
        JPanel pannello = new JPanel(new GridBagLayout());
        pannello.setBorder(BorderFactory.createEmptyBorder(8, 10, 6, 10));

        stato.setFont(stato.getFont().deriveFont(Font.BOLD, 16f));
        pannello.add(stato,     cella(0, 0, 6, 1.0, new Insets(0, 0, 2, 0)));
        pannello.add(messaggio, cella(0, 1, 6, 1.0, new Insets(0, 0, 8, 0)));

        pannello.add(new JLabel("Dimensione:"),           cella(0, 2, 1, 0.0, new Insets(0, 0, 0, 4)));
        pannello.add(sceltaDimensione,                    cella(1, 2, 1, 0.0, new Insets(0, 0, 0, 12)));
        pannello.add(new JLabel("Giocatore 1 (Nero):"),   cella(2, 2, 1, 0.0, new Insets(0, 0, 0, 4)));
        pannello.add(sceltaGiocatore1,                    cella(3, 2, 1, 0.0, new Insets(0, 0, 0, 12)));
        pannello.add(new JLabel("Giocatore 2 (Bianco):"), cella(4, 2, 1, 0.0, new Insets(0, 0, 0, 4)));
        pannello.add(sceltaGiocatore2,                    cella(5, 2, 1, 1.0, new Insets(0, 0, 0, 0)));
        return pannello;
    }

    // posizione di un componente nella griglia del GridBagLayout (colonna x, riga y, quante colonne occupa…)
    private GridBagConstraints cella(int x, int y, int larghezza, double pesoX, Insets spazi){
        return new GridBagConstraints(x, y, larghezza, 1, pesoX, 0.0,
                GridBagConstraints.WEST, GridBagConstraints.HORIZONTAL, spazi, 0, 0);
    }

    private JPanel costruisciPannelloBasso(){
        JPanel pannello = new JPanel(new FlowLayout(FlowLayout.CENTER, 10, 8));
        pannello.add(bottoneNuova);
        pannello.add(bottonePassa);
        return pannello;
    }

    // comandi (li usa anche il menu della finestra)

    // nuova partita con le impostazioni scelte nei menu a tendina
    public void newGame(){
        int dimensione = (Integer) sceltaDimensione.getSelectedItem();
        PlayerType primo = (PlayerType) sceltaGiocatore1.getSelectedItem();
        PlayerType secondo = (PlayerType) sceltaGiocatore2.getSelectedItem();
        avviaPartita(dimensione, primo, secondo);
    }

    // avvia una partita con queste impostazioni (non importa da dove arrivano:
    // menu a tendina oggi, magari una schermata iniziale domani)
    public void avviaPartita(int dimensione, PlayerType primo, PlayerType secondo){
        // i menu a tendina mostrano sempre le impostazioni della partita in corso
        sceltaDimensione.setSelectedItem(dimensione);
        sceltaGiocatore1.setSelectedItem(primo);
        sceltaGiocatore2.setSelectedItem(secondo);

        fermaAI();
        partitaNumero++;
        game = new Game(dimensione);
        tipi[0] = primo;
        tipi[1] = secondo;
        strategie[0] = primo.createStrategy();
        strategie[1] = secondo.createStrategy();
        boardPanel.setGame(game);
        scriviMessaggio("");
        prossimoTurno();
    }

    public void showRules(){
        dialogs.showRules(RULES_TEXT);
    }

    // da chiamare quando si chiude la finestra
    public void dispose(){
        fermaAI();
    }

    private void fermaAI(){
        timerAI.stop();
        if (calcoloAI != null){
            calcoloAI.cancel(true);
            calcoloAI = null;
        }
        aiStaPensando = false;
    }

    // flusso della partita 

    // dopo ogni azione: aggiorna lo schermo e decide chi gioca adesso (umano o AI)
    private void prossimoTurno(){
        boardPanel.refresh();
        aggiornaStato();

        if (game.isOver()){
            finePartita();
            return;
        }

        int posto = game.playerIndex(game.getCurrent());
        boolean umano = (strategie[posto] == null);
        boardPanel.setInteractive(umano);

        boolean devePassare = umano && !game.hasLegalMove();
        bottonePassa.setEnabled(devePassare);

        if (umano){
            if (devePassare){
                scriviMessaggio("Non hai mosse legali: devi passare.");
            }
            if (game.canSwap()){
                proponiScambio();
            }
        }
        else{
            timerAI.restart();      // tocca all'AI: tra poco parte il suo calcolo
        }
    }

    private void aggiornaStato(){
        if (game.isOver()){
            Stone vincitore = game.getWinner();
            stato.setText(nomeColore(vincitore) + " ha vinto! (" + nomeGiocatore(game.playerIndex(vincitore)) + ")");
            return;
        }
        String testo = "Turno del " + nomeColore(game.getCurrent())
                     + " – " + nomeGiocatore(game.playerIndex(game.getCurrent()));
        if (aiStaPensando){
            testo = testo + " – sta pensando…";
        }
        stato.setText(testo);
    }

    private void finePartita(){
        bottonePassa.setEnabled(false);
        boardPanel.setInteractive(false);
        Stone vincitore = game.getWinner();
        String testo = nomeColore(vincitore) + " ha vinto la partita!\n"
                     + nomeGiocatore(game.playerIndex(vincitore));

        // il pop-up arriva subito dopo, così prima si vede la scacchiera finale con la catena evidenziata
        int questaPartita = partitaNumero;
        SwingUtilities.invokeLater(() -> {
            if (questaPartita == partitaNumero){
                dialogs.showGameOver(testo);
            }
        });
    }

    // l'umano ha cliccato un incrocio
    private void clicSullaScacchiera(Point p){
        if (game.isOver() || aiStaPensando){
            return;
        }
        if (strategie[game.playerIndex(game.getCurrent())] != null){
            return;     // non è il turno di un umano
        }

        MoveResult risultato = game.play(p.getRow(), p.getCol());
        switch (risultato){
            case OK:
                scriviMessaggio("");
                prossimoTurno();
                break;
            case OCCUPIED:
                scriviMessaggio("Quel punto è già occupato.");
                break;
            case ILLEGAL:
                scriviMessaggio("Mossa illegale: due pietre uguali in diagonale devono avere un vicino comune dello stesso colore.");
                break;
            default:
                break;  // OUT_OF_BOUNDS e GAME_OVER: niente da dire
        }
    }

    private void passa(){
        if (game.isOver() || aiStaPensando){
            return;
        }
        if (game.pass()){
            // dopo il passo il turno è già dell'altro: chi ha passato è l'avversario di chi muove ora
            scriviMessaggio(nomeGiocatore(game.playerIndex(game.getCurrent().opponent())) + " ha passato.");
            prossimoTurno();
        }
        else{
            scriviMessaggio("Puoi passare solo se non hai nessuna mossa legale.");
        }
    }

    // pie rule per un umano: pop-up Sì/No al primo turno del Bianco
    private void proponiScambio(){
        int questaPartita = partitaNumero;
        SwingUtilities.invokeLater(() -> {
            if (questaPartita != partitaNumero || game.isOver() || !game.canSwap()){
                return;
            }
            boolean scambia = dialogs.askSwap();
            if (scambia && questaPartita == partitaNumero && game.swapSides()){
                scriviMessaggio("Lati scambiati: ora " + nomeGiocatore(game.playerIndex(Stone.BLACK)) + " gioca col Nero.");
                prossimoTurno();
            }
        });
    }

    // turno dell'AI:

    private void avviaMossaAI(){
        if (game.isOver()){
            return;
        }
        int posto = game.playerIndex(game.getCurrent());
        Strategy strategia = strategie[posto];
        if (strategia == null){
            return;
        }
        aiStaPensando = true;
        aggiornaStato();

        int questaPartita = partitaNumero;
        Game partita = game;

        calcoloAI = new SwingWorker<Move, Void>(){
            // gira in un thread a parte: qui si pensa
            @Override
            protected Move doInBackground(){
                return strategia.Choose(partita);
            }

            // torna nel thread della finestra: qui si gioca la mossa scelta
            @Override
            protected void done(){
                if (isCancelled() || questaPartita != partitaNumero){
                    return;     // nel frattempo è iniziata un'altra partita: risposta da buttare
                }
                aiStaPensando = false;
                calcoloAI = null;

                Move mossa = null;
                try{
                    mossa = get();
                }
                catch (Exception ex){
                    scriviMessaggio("Errore dell'AI: " + ex.getMessage());
                }

                String descrizione = "";
                if (mossa != null){
                    descrizione = descrivi(mossa, posto);
                }
                applicaOppureRipiega(mossa);
                if (!descrizione.isEmpty()){
                    scriviMessaggio(descrizione);
                }
                prossimoTurno();
            }
        };
        calcoloAI.execute();
    }

    // gioca la mossa dell'AI; se per qualche motivo non fosse valida, gioca la prima mossa legale
    private void applicaOppureRipiega(Move mossa){
        if (mossa != null && game.apply(mossa) == MoveResult.OK){
            return;
        }
        List<Point> legali = game.legalMoves();
        if (legali.isEmpty()){
            game.pass();
        }
        else{
            game.play(legali.get(0).getRow(), legali.get(0).getCol());
        }
    }

    private String descrivi(Move mossa, int posto){
        switch (mossa.getType()){
            case PLACE:
                return nomeGiocatore(posto) + " ha giocato in riga " + (mossa.getRow() + 1)
                     + ", colonna " + (mossa.getCol() + 1) + ".";
            case PASS:
                return nomeGiocatore(posto) + " ha passato.";
            case SWAP:
                return nomeGiocatore(posto) + " ha cambiato lato (pie rule).";
            default:
                return "";
        }
    }

    //  testi:

    private void scriviMessaggio(String testo){
        if (testo.isEmpty()){
            messaggio.setText(" ");     // uno spazio: la riga resta alta anche se vuota
        }
        else{
            messaggio.setText(testo);
        }
    }

    private String nomeGiocatore(int posto){
        return "Giocatore " + (posto + 1) + " (" + tipi[posto] + ")";
    }

    private String nomeColore(Stone pietra){
        if (pietra == Stone.BLACK){
            return "Nero";
        }
        return "Bianco";
    }

    //  per testarlo: (stesso package)

    Game game(){
        return game;
    }

    String statusText(){
        return stato.getText();
    }

    String messageText(){
        return messaggio.getText();
    }

    boolean isAiThinking(){
        return aiStaPensando;
    }

    void click(int row, int col){
        clicSullaScacchiera(new Point(row, col));
    }
}
