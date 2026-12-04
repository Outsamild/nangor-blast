package com.nangorblast.model.event;

import java.util.List;
import java.util.concurrent.CopyOnWriteArrayList;
import java.util.function.Consumer;

import org.slf4j.Logger;
import org.slf4j.LoggerFactory;

/**
 * Event bus generic dan thread-safe (Observer pattern).
 *
 * <pre>
 * bus.subscribe(GameEvent.PlayerOutOfLives.class, e -> state = GameState.LOSE);
 * </pre>
 *
 * Listener dijalankan di thread yang mempublikasikan event, jadi listener harus cepat
 * dan tidak boleh blocking.
 *
 * @param <E> tipe dasar event
 */
public class EventBus<E> {

    private static final Logger LOG = LoggerFactory.getLogger(EventBus.class);

    /**
     * Static nested class: satu pendaftaran listener untuk satu jenis event.
     * Memakai objek Class (materi Reflection) untuk memeriksa jenis event saat runtime.
     */
    private static class Subscription<E, T extends E> {
        private final Class<T> type;
        private final Consumer<T> listener;

        Subscription(Class<T> type, Consumer<T> listener) {
            this.type = type;
            this.listener = listener;
        }

        void deliver(E event) {
            if (type.isInstance(event)) {
                listener.accept(type.cast(event));
            }
        }
    }

    /** CopyOnWriteArrayList: aman di-iterasi satu thread sementara thread lain subscribe. */
    private final List<Subscription<E, ? extends E>> subscriptions = new CopyOnWriteArrayList<>();

    /**
     * Generic method dengan bounded type parameter: T harus turunan E.
     * @return Runnable untuk berhenti berlangganan
     */
    public <T extends E> Runnable subscribe(Class<T> type, Consumer<T> listener) {
        Subscription<E, T> sub = new Subscription<>(type, listener);
        subscriptions.add(sub);
        return () -> subscriptions.remove(sub);
    }

    public void publish(E event) {
        for (Subscription<E, ? extends E> sub : subscriptions) {
            try {
                sub.deliver(event);
            } catch (RuntimeException ex) {
                // satu listener error tidak boleh mematikan thread game loop
                LOG.warn("Listener gagal menangani {}", event, ex);
            }
        }
    }
}
