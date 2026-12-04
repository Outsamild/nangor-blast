package com.nangorblast.view;

import java.util.List;

/** F09.1: data menu utama (pilihan, pilihan terpilih, layar How to Play, pesan kesalahan). */
public class MainMenu {

    public static final List<String> ITEMS = List.of("Start Game", "Multiplayer", "How to Play", "Exit");

    private int selected;
    private boolean showingHelp;
    private String message = "";

    public synchronized void up() {
        selected = (selected + ITEMS.size() - 1) % ITEMS.size();
    }

    public synchronized void down() {
        selected = (selected + 1) % ITEMS.size();
    }

    public synchronized int getSelected() { return selected; }
    public synchronized boolean isShowingHelp() { return showingHelp; }
    public synchronized void setShowingHelp(boolean showingHelp) { this.showingHelp = showingHelp; }
    public synchronized String getMessage() { return message; }
    public synchronized void setMessage(String message) { this.message = message; }
}
