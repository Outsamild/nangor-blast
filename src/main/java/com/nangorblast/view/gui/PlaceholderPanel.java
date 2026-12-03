package com.nangorblast.view.gui;

import java.awt.Graphics2D;

/** Panel sementara (Pelajaran 4) untuk menguji Ui dan ScaledPanel. Nanti diganti. */
final class PlaceholderPanel extends ScaledPanel {
    private final String title;

    PlaceholderPanel(String title) {
        super(SwingView.WIDTH, SwingView.HEIGHT);
        this.title = title;
    }

    @Override
    protected void paintLogical(Graphics2D g) {
        g.setColor(Ui.VOID);
        g.fillRect(0, 0, logicalWidth(), logicalHeight());
        Ui.plate(g, 248, 268, 400, 200);
        g.setColor(Ui.GOLD);
        g.setFont(Ui.display(40f));
        g.drawString(title, 290, 360);
        g.setColor(Ui.TEXT_DIM);
        g.setFont(Ui.body(16f));
        g.drawString("Panel sementara, tekan 1 / Enter / P / M untuk uji", 290, 400);
    }
}