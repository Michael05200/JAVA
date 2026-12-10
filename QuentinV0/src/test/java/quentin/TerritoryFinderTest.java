package quentin;

import java.util.List;

import org.junit.jupiter.api.Test;
import static org.junit.jupiter.api.Assertions.assertEquals;

class TerritoryFinderTest{

    @Test
    void unaScacchieraVuotaEUnaSolaRegione(){
        Board board = new Board(3);
        List<List<Point>> regioni = TerritoryFinder.regions(board);
        assertEquals(1, regioni.size());
        assertEquals(9, regioni.get(0).size());
    }

    @Test
    void lAngoloChiusoDaDuePietreEUnTerritorio(){
        // (0,0) tocca due pietre nere: è un territorio; il resto è una regione aperta
        Board board = Posizioni.crea(".B.",
                                     "B..",
                                     "...");
        List<Territory> territori = TerritoryFinder.territories(board);
        assertEquals(1, territori.size());
        assertEquals(2, territori.get(0).getBlackStones());
        assertEquals(0, territori.get(0).getWhiteStones());
    }

    @Test
    void unaPietraCheToccaDueCelleContaUnaVolta(){
        // la pietra nera in (0,0) tocca due celle del territorio, ma conta 1
        Board board = Posizioni.crea("B.W",
                                     "..W",
                                     "WWW");
        List<Territory> territori = TerritoryFinder.territories(board);
        assertEquals(1, territori.size());
        assertEquals(1, territori.get(0).getBlackStones());
        assertEquals(4, territori.get(0).getWhiteStones());
    }
}
