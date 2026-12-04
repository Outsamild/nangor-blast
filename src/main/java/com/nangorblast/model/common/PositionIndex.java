package com.nangorblast.model.common;

import java.util.ArrayList;
import java.util.List;
import java.util.Map;
import java.util.concurrent.ConcurrentHashMap;

/**
 * Generic class dengan bounded type parameter: menyimpan objek bertipe T (harus Positioned),
 * maksimal satu objek per tile, dan bisa dicari berdasarkan posisinya.
 *
 * Memakai ConcurrentHashMap (implementasi Map untuk concurrency), sehingga thread lain
 * (misalnya enemy loop) bisa bertanya hasAt(p) tanpa menunggu lock.
 *
 * @param <T> tipe objek yang disimpan, misalnya Bomb
 */
public class PositionIndex<T extends Positioned> {

    private final Map<Position, T> byPosition = new ConcurrentHashMap<>();

    /** @return false bila tile sudah ditempati objek lain */
    public boolean add(T item) {
        return byPosition.putIfAbsent(item.getPosition(), item) == null;
    }

    public boolean remove(T item) {
        return byPosition.remove(item.getPosition(), item);
    }

    /**
     * Pindahkan item dari tile from ke tile to (dipakai B02 Bomb Kick).
     * Pemanggil yang mengubah posisi di dalam objeknya setelah method ini berhasil.
     * @return false bila tile tujuan sudah ditempati
     */
    public boolean relocate(T item, Position from, Position to) {
        if (byPosition.putIfAbsent(to, item) != null) {
            return false;
        }
        byPosition.remove(from, item);
        return true;
    }

    /** @return objek di tile p, atau null bila kosong */
    public T get(Position p) {
        return byPosition.get(p);
    }

    public boolean hasAt(Position p) {
        return byPosition.containsKey(p);
    }

    /** Salinan isi saat ini; aman di-iterasi walaupun isi aslinya berubah. */
    public List<T> toList() {
        return new ArrayList<>(byPosition.values());
    }

    public int size() {
        return byPosition.size();
    }

    public void clear() {
        byPosition.clear();
    }
}
