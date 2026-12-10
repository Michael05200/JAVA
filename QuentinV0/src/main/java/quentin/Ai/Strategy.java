package quentin.Ai;

import quentin.Game;
import quentin.Move;

public interface Strategy{

    public Move Choose(Game game);
    String name(); // nome da mostrare alla finestra (livello di difficoltà)
}