package quentin.Gui;

import java.awt.AWTEvent;
import java.awt.AlphaComposite;
import java.awt.BasicStroke;
import java.awt.Color;
import java.awt.Composite;
import java.awt.Dimension;
import java.awt.Graphics;
import java.awt.Graphics2D;
import java.awt.RadialGradientPaint;
import java.awt.RenderingHints;
import java.awt.event.MouseEvent;
import java.awt.geom.Ellipse2D;
import java.awt.geom.Line2D;
import java.awt.geom.Point2D;
import java.awt.geom.RoundRectangle2D;
import java.util.ArrayList;
import java.util.List;
import java.util.function.Consumer;

import javax.swing.JComponent;

import quentin.Game;
import quentin.Point;
import quentin.Stone;
import quentin.WinChecker;

// la scacchiera disegnata: griglia, bordi colorati, pietre, ultima mossa, catena vincente.
// Capisce anche dove clicchi e lo comunica a chi è in ascolto.
public class BoardPanel extends JComponent{

    // colori impostazione
    private static final Color SFONDO        = new Color(0x1B2A26);
    private static final Color TAVOLA        = new Color(0x2F5D50);
    private static final Color GRIGLIA       = new Color(0x9CBDB0);
    private static final Color BORDO_BARRE   = new Color(0xC9DDD3);
    private static final Color NERO_BASE     = new Color(0x14181B);
    private static final Color NERO_RIFLESSO = new Color(0x56616A);
    private static final Color BIANCO_BASE   = new Color(0xD5D0C1);
    private static final Color BIANCO_RIFLESSO = new Color(0xFFFFFF);
    private static final Color EVIDENZIA     = new Color(0xE8B04A);
    // Stato:
    private Game game;
    private List<Point> catenaVincente = new ArrayList<>();
    private Consumer<Point> ascoltatore = p -> { };    // chi vuole sapere dove ho cliccato
    private boolean interattiva;                        // true = tocca a un umano: si può cliccare
    private Point sottoIlMouse;                         // incrocio sotto il mouse (anteprima)

    // Geometria
    private double lato;        // lato della tavola quadrata
    private double margine;     // spazio tra il bordo della tavola e la griglia
    private double passo;       // distanza tra due linee della griglia
    private double tavolaX;     // angolo in alto a sinistra della tavola
    private double tavolaY;
    private double sinistra;    // posizione della prima linea verticale
    private double alto;        // posizione della prima linea orizzontale

    public BoardPanel(Game game){
        this.game = game;
        setBackground(SFONDO);
        setOpaque(true);
        // come nelle slide: abilito gli eventi del mouse e li gestisco in processMouseEvent
        enableEvents(AWTEvent.MOUSE_EVENT_MASK | AWTEvent.MOUSE_MOTION_EVENT_MASK);
    }

    // cosa usa la schermata principale 

    public void setGame(Game game){
        this.game = game;
        this.sottoIlMouse = null;
        refresh();
    }

    // da chiamare dopo ogni mossa: ricalcola la catena vincente e ridisegna
    public void refresh(){
        if (game.isOver()){
            catenaVincente = WinChecker.winningChain(game.getBoard(), game.getWinner());
        }
        else{
            catenaVincente = new ArrayList<>();
        }
        repaint();
    }

    // true quando tocca a un player: si può cliccare e si vede l'anteprima della pietra
    public void setInteractive(boolean interattiva){
        this.interattiva = interattiva;
        if (!interattiva){
            sottoIlMouse = null;
        }
        repaint();
    }

    // chi vuole sapere su quale incrocio si è cliccato
    public void setPointListener(Consumer<Point> ascoltatore){
        this.ascoltatore = ascoltatore;
    }

    @Override
    public Dimension getPreferredSize(){
        return new Dimension(640, 640);
    }

    @Override
    public Dimension getMinimumSize(){
        return new Dimension(320, 320);
    }

    // geometria 

    private void calcolaGeometria(){
        int n = game.getSize();
        lato = Math.min(getWidth(), getHeight());
        margine = lato * 0.085;
        passo = (lato - 2 * margine) / Math.max(1, n - 1);
        tavolaX = (getWidth() - lato) / 2.0;
        tavolaY = (getHeight() - lato) / 2.0;
        sinistra = tavolaX + margine;
        alto = tavolaY + margine;
    }

    private double xDi(int col){
        return sinistra + col * passo;
    }

    private double yDi(int row){
        return alto + row * passo;
    }

    // dai pixel del mouse all'incrocio più vicino; null se si è fuori dalla scacchiera
    public Point pointAt(int x, int y){
        calcolaGeometria();
        int n = game.getSize();
        int col = (int) Math.round((x - sinistra) / passo);
        int row = (int) Math.round((y - alto) / passo);
        if (row < 0 || row >= n || col < 0 || col >= n){
            return null;
        }
        return new Point(row, col);
    }

    //  disegno 

    @Override
    protected void paintComponent(Graphics g){
        Graphics2D g2 = (Graphics2D) g.create();
        try{
            g2.setRenderingHint(RenderingHints.KEY_ANTIALIASING, RenderingHints.VALUE_ANTIALIAS_ON);
            g2.setRenderingHint(RenderingHints.KEY_STROKE_CONTROL, RenderingHints.VALUE_STROKE_PURE);
            calcolaGeometria();
            int n = game.getSize();

            // 1. sfondo e tavola
            g2.setColor(getBackground());
            g2.fillRect(0, 0, getWidth(), getHeight());
            g2.setColor(TAVOLA);
            g2.fill(new RoundRectangle2D.Double(tavolaX, tavolaY, lato, lato, 20, 20));

            // 2. griglia e barre colorate dei bordi
            disegnaGriglia(g2, n);
            disegnaBarre(g2, n);

            // 3. le pietre
            double raggio = passo * 0.44;
            for (int r = 0; r < n; r++){
                for (int c = 0; c < n; c++){
                    Stone pietra = game.stoneAt(r, c);
                    if (pietra != null){
                        disegnaPietra(g2, xDi(c), yDi(r), raggio, pietra);
                    }
                }
            }

            // 4. segni sopra le pietre
            disegnaUltimaMossa(g2, raggio);
            disegnaCatenaVincente(g2, raggio);
            disegnaAnteprima(g2, raggio);
        }
        finally{
            g2.dispose();
        }
    }

    private void disegnaGriglia(Graphics2D g2, int n){
        g2.setColor(GRIGLIA);
        g2.setStroke(new BasicStroke(1.2f));
        double fine = (n - 1) * passo;
        for (int i = 0; i < n; i++){
            g2.draw(new Line2D.Double(sinistra, alto + i * passo, sinistra + fine, alto + i * passo));  // orizzontale
            g2.draw(new Line2D.Double(sinistra + i * passo, alto, sinistra + i * passo, alto + fine));  // verticale
        }
    }

    // barre dei bordi: nere sopra e sotto (il Nero le deve collegare), bianche a sinistra e a destra
    private void disegnaBarre(Graphics2D g2, int n){
        double spessore = margine * 0.2;
        double distanza = margine * 0.55;
        double griglia = (n - 1) * passo;
        double sporgenza = Math.min(passo * 0.5, distanza * 0.9);

        riempiBarra(g2, sinistra - sporgenza, alto - distanza - spessore / 2,
                    griglia + 2 * sporgenza, spessore, NERO_BASE);                          // sopra
        riempiBarra(g2, sinistra - sporgenza, alto + griglia + distanza - spessore / 2,
                    griglia + 2 * sporgenza, spessore, NERO_BASE);                          // sotto
        riempiBarra(g2, sinistra - distanza - spessore / 2, alto - sporgenza,
                    spessore, griglia + 2 * sporgenza, BIANCO_BASE);                        // sinistra
        riempiBarra(g2, sinistra + griglia + distanza - spessore / 2, alto - sporgenza,
                    spessore, griglia + 2 * sporgenza, BIANCO_BASE);                        // destra
    }

    private void riempiBarra(Graphics2D g2, double x, double y, double w, double h, Color colore){
        RoundRectangle2D barra = new RoundRectangle2D.Double(x, y, w, h, Math.min(w, h), Math.min(w, h));
        g2.setColor(colore);
        g2.fill(barra);
        g2.setColor(BORDO_BARRE);
        g2.setStroke(new BasicStroke(1f));
        g2.draw(barra);
    }

    private void disegnaPietra(Graphics2D g2, double cx, double cy, double raggio, Stone pietra){
        Color base;
        Color riflesso;
        if (pietra == Stone.BLACK){
            base = NERO_BASE;
            riflesso = NERO_RIFLESSO;
        }
        else{
            base = BIANCO_BASE;
            riflesso = BIANCO_RIFLESSO;
        }

        // ombra leggera, spostata in basso a destra
        g2.setColor(new Color(0, 0, 0, 70));
        g2.fill(new Ellipse2D.Double(cx - raggio + raggio * 0.1, cy - raggio + raggio * 0.14, 2 * raggio, 2 * raggio));

        // la pietra, con una sfumatura che parte dal riflesso in alto a sinistra
        g2.setPaint(new RadialGradientPaint(
                new Point2D.Double(cx - raggio * 0.3, cy - raggio * 0.3), (float) (raggio * 1.5),
                new float[] {0f, 1f}, new Color[] {riflesso, base}));
        g2.fill(new Ellipse2D.Double(cx - raggio, cy - raggio, 2 * raggio, 2 * raggio));

        // contorno sottile
        g2.setColor(new Color(0, 0, 0, 90));
        g2.setStroke(new BasicStroke(1f));
        g2.draw(new Ellipse2D.Double(cx - raggio, cy - raggio, 2 * raggio, 2 * raggio));
    }

    // un cerchietto dorato sull'ultima pietra giocata
    private void disegnaUltimaMossa(Graphics2D g2, double raggio){
        Point ultima = game.getLastMove();
        if (ultima == null){
            return;
        }
        double r = raggio * 0.42;
        g2.setColor(EVIDENZIA);
        g2.setStroke(new BasicStroke(2.2f));
        g2.draw(new Ellipse2D.Double(xDi(ultima.getCol()) - r, yDi(ultima.getRow()) - r, 2 * r, 2 * r));
    }

    // un anello dorato attorno a ogni pietra della catena vincente
    private void disegnaCatenaVincente(Graphics2D g2, double raggio){
        g2.setColor(EVIDENZIA);
        g2.setStroke(new BasicStroke(3.2f));
        double r = raggio + 3.5;
        for (Point p : catenaVincente){
            g2.draw(new Ellipse2D.Double(xDi(p.getCol()) - r, yDi(p.getRow()) - r, 2 * r, 2 * r));
        }
    }

    // la pietra "fantasma" semitrasparente sotto il mouse, quando tocca a un umano
    private void disegnaAnteprima(Graphics2D g2, double raggio){
        if (!interattiva || sottoIlMouse == null || game.isOver()){
            return;
        }
        if (game.stoneAt(sottoIlMouse.getRow(), sottoIlMouse.getCol()) != null){
            return;     // incrocio occupato: niente anteprima
        }
        Composite prima = g2.getComposite();
        g2.setComposite(AlphaComposite.getInstance(AlphaComposite.SRC_OVER, 0.45f));
        disegnaPietra(g2, xDi(sottoIlMouse.getCol()), yDi(sottoIlMouse.getRow()), raggio, game.getCurrent());
        g2.setComposite(prima);
    }

    //  mouse (come nelle slide: processMouseEvent / processMouseMotionEvent) 

    @Override
    protected void processMouseEvent(MouseEvent e){
        // clic sinistro rilasciato: dico all'ascoltatore su quale incrocio
        if (e.getID() == MouseEvent.MOUSE_RELEASED && interattiva && e.getButton() == MouseEvent.BUTTON1){
            Point p = pointAt(e.getX(), e.getY());
            if (p != null){
                ascoltatore.accept(p);
            }
        }
        // il mouse è uscito dalla scacchiera: tolgo l'anteprima
        if (e.getID() == MouseEvent.MOUSE_EXITED && sottoIlMouse != null){
            sottoIlMouse = null;
            repaint();
        }
        super.processMouseEvent(e);
    }

    @Override
    protected void processMouseMotionEvent(MouseEvent e){
        if (e.getID() == MouseEvent.MOUSE_MOVED && interattiva){
            Point p = pointAt(e.getX(), e.getY());
            if (!stessoPunto(p, sottoIlMouse)){
                sottoIlMouse = p;
                repaint();      // ridisegno solo se l'incrocio sotto il mouse è cambiato
            }
        }
        super.processMouseMotionEvent(e);
    }

    // Point non ha equals: confronto riga e colonna a mano (gestendo i null)
    private boolean stessoPunto(Point a, Point b){
        if (a == null || b == null){
            return a == b;
        }
        return a.getRow() == b.getRow() && a.getCol() == b.getCol();
    }
}