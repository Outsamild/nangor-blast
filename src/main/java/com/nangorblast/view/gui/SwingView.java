package com.nangorblast.view.gui;

import java.awt.CardLayout;
import java.awt.KeyboardFocusManager;
import java.awt.event.KeyEvent;
import java.awt.event.WindowAdapter;
import java.awt.event.WindowEvent;
import java.lang.reflect.InvocationTargetException;
import java.util.concurrent.atomic.AtomicBoolean;

import javax.swing.JFrame;
import javax.swing.JPanel;
import javax.swing.SwingUtilities;

import com.nangorblast.controller.GameInput;
import com.nangorblast.controller.command.SpecialKey;
import com.nangorblast.model.game.Game;
import com.nangorblast.model.game.GameState;
import com.nangorblast.view.GameView;
import com.nangorblast.view.MainMenu;

/**
 * Tampilan GUI Swing (B01). Dipanggil GameLoop dari thread game-loop, jadi semua perubahan
 * komponen dititipkan ke Event Dispatch Thread lewat invokeLater.
 */
public class SwingView implements GameView {
    /** Ukuran logis: peta 14x10 tile x 64 px + HUD 96 px. */
    static final int WIDTH = 896;
    static final int HEIGHT = 736;

    private static final String MENU = "menu";
    private static final String HOW_TO = "howto";
    private static final String GAME = "game";

    private final JFrame frame = new JFrame("Nangor Blast - Red Mountain");
    private final CardLayout cards = new CardLayout();
    private final JPanel root = new JPanel(cards);
    private final SpriteSheet sprites = new SpriteSheet();
    private final GameInput input;
    private String shown = MENU;

    private SwingView(GameInput input) {
        this.input = input;
    }

    /** Membuat jendela di EDT dan menunggu sampai siap. */
    public static SwingView open(Game game, GameInput input, MainMenu menu, AtomicBoolean running) {
        SwingView view = new SwingView(input);
        try {
            SwingUtilities.invokeAndWait(() -> view.build(game, menu, running));   // menu diteruskan ke build
        } catch (InterruptedException e) {
            Thread.currentThread().interrupt();
            throw new IllegalStateException("Dihentikan saat membuka jendela", e);
        } catch (InvocationTargetException e) {
            throw new IllegalStateException("Gagal membuka jendela GUI", e.getCause());
        }
        return view;
    }

    private void build(Game game, MainMenu menu, AtomicBoolean running) {
        root.add(new MenuPanel(sprites, menu), MENU);
        root.add(new PlaceholderPanel("HOW TO PLAY"), HOW_TO);
        root.add(new GamePanel(sprites, game), GAME);
        frame.setContentPane(root);
        frame.setDefaultCloseOperation(JFrame.DISPOSE_ON_CLOSE);
        frame.addWindowListener(new WindowAdapter() {
            @Override
            public void windowClosing(WindowEvent e) {
                running.set(false);                          // tombol X = keluar dari game
            }
        });
        KeyboardFocusManager.getCurrentKeyboardFocusManager().addKeyEventDispatcher(e -> {
            if (e.getID() == KeyEvent.KEY_PRESSED) {
                handleKey(e);
            }
            return false;
        });
        frame.pack();
        frame.setLocationRelativeTo(null);
        frame.setVisible(true);
    }

    /** Tombol Swing -> GameInput (padanan InputHandler.dispatch pada CLI). */
    private void handleKey(KeyEvent e) {
        switch (e.getKeyCode()) {
            case KeyEvent.VK_ENTER -> input.onEnter();
            case KeyEvent.VK_ESCAPE -> input.onEscape();
            case KeyEvent.VK_UP -> input.onSpecial(SpecialKey.ARROW_UP);
            case KeyEvent.VK_DOWN -> input.onSpecial(SpecialKey.ARROW_DOWN);
            case KeyEvent.VK_LEFT -> input.onSpecial(SpecialKey.ARROW_LEFT);
            case KeyEvent.VK_RIGHT -> input.onSpecial(SpecialKey.ARROW_RIGHT);
            default -> {
                char c = e.getKeyChar();
                if (c != KeyEvent.CHAR_UNDEFINED && !Character.isISOControl(c)) {
                    input.onChar(Character.toLowerCase(c));          // sama seperti CLI: huruf kecil
                }
            }
        }
    }

    @Override
    public void render(Game game, MainMenu menu) {
        String card = game.getState() == GameState.MENU
                ? (menu.isShowingHelp() ? HOW_TO : MENU)
                : GAME;
        SwingUtilities.invokeLater(() -> {                       // jangan menunggu: game loop harus terus jalan
            if (!card.equals(shown)) {
                cards.show(root, card);
                shown = card;
            }
            root.repaint();
        });
    }

    /** Menutup jendela setelah game loop berhenti (misalnya memilih Exit). */
    public void close() {
        SwingUtilities.invokeLater(frame::dispose);
    }
}