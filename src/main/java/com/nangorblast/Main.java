package com.nangorblast;

import java.io.FileOutputStream;
import java.io.IOException;
import java.io.PrintStream;
import java.nio.file.Path;
import java.util.concurrent.atomic.AtomicBoolean;

import com.googlecode.lanterna.screen.Screen;
import com.googlecode.lanterna.screen.TerminalScreen;
import com.googlecode.lanterna.terminal.DefaultTerminalFactory;
import com.googlecode.lanterna.terminal.Terminal;
import com.nangorblast.controller.GameLoop;
import com.nangorblast.controller.InputHandler;
import com.nangorblast.model.game.Game;
import com.nangorblast.view.CliView;
import com.nangorblast.view.GameView;
import com.nangorblast.view.MainMenu;

public class Main {

    private static final Path MAP_FILE = Path.of("config", "maps", "red_mountain.txt");

    public static void main(String[] args) throws IOException {
        // Log ke file sementara supaya pesan log tidak merusak tampilan terminal.
        // Harus sebelum logger pertama dibuat.
        Path logFile = Path.of(System.getProperty("java.io.tmpdir"), "nangor-blast.log");
        System.setErr(new PrintStream(new FileOutputStream(logFile.toFile(), true), true));

        Game game = new Game(MAP_FILE);
        MainMenu menu = new MainMenu();

        Terminal terminal = new DefaultTerminalFactory().createTerminal();
        Screen screen = new TerminalScreen(terminal);
        screen.startScreen();
        screen.setCursorPosition(null);

        AtomicBoolean running = new AtomicBoolean(true);
        GameView view = new CliView(screen);
        Thread loop = new Thread(new GameLoop(game, view, menu, running), "game-loop");
        Thread input = new Thread(new InputHandler(screen, game, menu, running), "input");
        loop.start();
        input.start();
        try {
            loop.join();
            input.join();
        } catch (InterruptedException e) {
            Thread.currentThread().interrupt();
        } finally {
            screen.stopScreen();
        }
    }
}
