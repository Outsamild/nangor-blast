package com.nangorblast;

import java.io.FileOutputStream;
import java.io.IOException;
import java.io.PrintStream;
import java.nio.file.Path;
import java.util.Arrays;
import java.util.concurrent.atomic.AtomicBoolean;

import com.googlecode.lanterna.screen.Screen;
import com.googlecode.lanterna.screen.TerminalScreen;
import com.googlecode.lanterna.terminal.DefaultTerminalFactory;
import com.googlecode.lanterna.terminal.Terminal;
import com.nangorblast.controller.GameInput;
import com.nangorblast.controller.GameLoop;
import com.nangorblast.controller.InputHandler;
import com.nangorblast.model.game.Game;
import com.nangorblast.view.CliView;
import com.nangorblast.view.GameView;
import com.nangorblast.view.MainMenu;
import com.nangorblast.view.gui.SwingView;

/** Titik masuk program. Tanpa argumen: CLI (Lanterna). Dengan --gui: GUI Swing (B01). */
public class Main {

    private static final Path MAP_FILE = Path.of("config", "maps", "red_mountain.txt");

    public static void main(String[] args) throws IOException {
        // (A) Log ke file sementara supaya pesan log tidak merusak tampilan terminal.
        Path logFile = Path.of(System.getProperty("java.io.tmpdir"), "nangor-blast.log");
        System.setErr(new PrintStream(new FileOutputStream(logFile.toFile(), true), true));

        // (B) Objek yang dipakai CLI maupun GUI
        Game game = new Game(MAP_FILE);
        MainMenu menu = new MainMenu();
        AtomicBoolean running = new AtomicBoolean(true);

        // Pilih mode: "make gui" mengirim argumen --gui
        if (Arrays.asList(args).contains("--gui")) {
            runGui(game, menu, running);
        } else {
            runCli(game, menu, running);
        }
    }

    /** (C) Mode CLI: isi lama main(), dipindah ke sini tanpa diubah. */
    private static void runCli(Game game, MainMenu menu, AtomicBoolean running) throws IOException {
        Terminal terminal = new DefaultTerminalFactory().createTerminal();
        Screen screen = new TerminalScreen(terminal);
        screen.startScreen();
        screen.setCursorPosition(null);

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

    /** Mode GUI: hanya satu thread game-loop; keyboard dibaca Swing (EDT) lewat SwingView. */
    private static void runGui(Game game, MainMenu menu, AtomicBoolean running) {
        GameInput input = new GameInput(game, menu, running);
        SwingView view = SwingView.open(game, input, menu, running);
        Thread loop = new Thread(new GameLoop(game, view, menu, running), "game-loop");
        loop.start();
        try {
            loop.join();                 // tunggu sampai thread game-loop selesai
        } catch (InterruptedException e) {
            Thread.currentThread().interrupt();
        } finally {
            view.close();               // tutup jendela setelah game berhenti
        }
    }
}