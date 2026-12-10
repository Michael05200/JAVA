package quentin.Gui;

import java.util.Random;

import quentin.Ai.Strategy;
import quentin.Ai.MiniMaxStrategy;
import quentin.Ai.RandomStrategy;

public enum PlayerType{
    HUMAN("umano"),
    RANDOM("Aiccasuale"), 
    EASY("Ai Facile"), 
    MEDIUM("Ai Media"), 
    HARD("Ai forte");

    private String label;

    PlayerType(String a){
        this.label = a;
    }

    public String toString(){
        return label;
    }

    public Strategy createStrategy(){
        switch(this){
            case HUMAN:
                return null;
            
            case RANDOM:
                return new RandomStrategy();
            
            case EASY:
                return new MiniMaxStrategy(label, 1, 1, new Random());
            
            case MEDIUM:
                return new MiniMaxStrategy(label, 2, 10, new Random());
            
            case HARD:
                return new MiniMaxStrategy(label, 4, 6, new Random());
            
            default:
                throw new IllegalStateException("Tipo di giocatore sconosciuto"+ this);
        }

    }
}






    

