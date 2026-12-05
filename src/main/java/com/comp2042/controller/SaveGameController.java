package com.comp2042.controller;

import com.comp2042.model.save.GameSnapshot;
import com.comp2042.model.save.SaveGameService;

import java.io.IOException;
import java.util.Objects;
import java.util.UUID;
import java.util.function.BooleanSupplier;
import java.util.function.Supplier;

/**
 * F11 - Coordinates player-initiated saving.
 *
 * Gameplay state must be captured while the game
 * is paused. This controller does not resume or
 * otherwise modify the live gameplay session.
 */
public final class SaveGameController {

    public enum Result {

        SAVED,

        CANCELLED,

        NOT_PAUSED
    }

    private final SaveGameService service;

    private final BooleanSupplier canSave;

    private final Supplier<GameSnapshot> snapshotSupplier;

    private final Supplier<UUID> sessionIdSupplier;

    public SaveGameController(
            SaveGameService service,
            BooleanSupplier canSave,
            Supplier<GameSnapshot> snapshotSupplier,
            Supplier<UUID> sessionIdSupplier) {

        this.service =
                Objects.requireNonNull(service);

        this.canSave =
                Objects.requireNonNull(canSave);

        this.snapshotSupplier =
                Objects.requireNonNull(snapshotSupplier);

        this.sessionIdSupplier =
                Objects.requireNonNull(sessionIdSupplier);
    }

    // =====================================================
    // Check gameplay state
    // =====================================================

    public boolean canSave() {

        return canSave.getAsBoolean();
    }

    // =====================================================
    // Save current gameplay
    // =====================================================

    public Result saveCurrentGame(
            BooleanSupplier confirmOverwrite)
            throws IOException {

        Objects.requireNonNull(confirmOverwrite);

        if (!canSave()) {

            return Result.NOT_PAUSED;
        }

        // Capture the current state only once.
        // The same immutable snapshot is used if
        // overwrite confirmation is required.

        UUID sessionId =
                Objects.requireNonNull(
                        sessionIdSupplier.get()
                );

        GameSnapshot snapshot =
                Objects.requireNonNull(
                        snapshotSupplier.get()
                );

        SaveGameService.SaveResult result =
                service.save(
                        sessionId,
                        snapshot,
                        false
                );

        if (result == SaveGameService.SaveResult.SAVED) {

            return Result.SAVED;
        }

        // An existing save was detected.

        if (!confirmOverwrite.getAsBoolean()) {

            return Result.CANCELLED;
        }

        // Revalidate after the confirmation dialog.

        if (!canSave()) {

            return Result.NOT_PAUSED;
        }

        // Do not save a snapshot belonging to
        // a session that has since been replaced.

        if (!sessionId.equals(
                sessionIdSupplier.get())) {

            return Result.NOT_PAUSED;
        }

        service.save(
                sessionId,
                snapshot,
                true
        );

        return Result.SAVED;
    }
}