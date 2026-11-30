package com.nangorblast.model.bomb;

import java.util.List;

/**
 * Apa yang terjadi ketika bomb meledak (Dependency Inversion Principle).
 *
 * BombManager mengurus kapan bomb meledak: menandainya meledak (tepat sekali) dan menghapusnya
 * dari map. Setelah itu bomb diserahkan ke handler. Di PR F02 handler-nya sederhana (kapasitas
 * kembali ke pemilik). Di PR F03, ExplosionManager mengimplementasikan interface ini untuk
 * membuat ledakan sungguhan, tanpa mengubah BombManager.
 */
public interface DetonationHandler {

    /** @param bombs bomb yang baru saja meledak; sudah dihapus dari map dan tidak akan dikirim lagi */
    void onDetonated(List<Bomb> bombs);
}
