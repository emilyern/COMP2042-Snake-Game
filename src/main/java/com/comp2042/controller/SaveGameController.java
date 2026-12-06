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
 * <p>Gameplay state must be captured while the game
 * is paused. This controller does not resume or
 * otherwise modify the live gameplay session.</p>
 *
 * <p>Saving is delegated to {@link SaveGameService},
 * while gameplay eligibility, snapshot creation and
 * session identification are supplied through injected
 * callbacks.</p>
 *
 * <p>When replacement of an existing save requires
 * confirmation, the original immutable snapshot is
 * retained. Gameplay eligibility and session identity
 * are checked again before the confirmed save proceeds.</p>
 *
 * <p>This separation allows save coordination to be
 * tested without requiring a JavaFX confirmation dialog
 * or a running gameplay session.</p>
 *
 * @see GameSnapshot
 * @see SaveGameService
 * @see GameController
 */
public final class SaveGameController {

    /**
     * Represents the outcome of a player-initiated save request.
     */
    public enum Result {

        /** The gameplay snapshot was successfully saved. */
        SAVED,

        /** The player declined replacement of an existing save. */
        CANCELLED,

        /**
         * Gameplay is no longer eligible for saving,
         * or the original session has been replaced.
         */
        NOT_PAUSED
    }

    /** Service responsible for persistent saved-game operations. */
    private final SaveGameService service;

    /** Supplier determining whether gameplay can currently be saved. */
    private final BooleanSupplier canSave;

    /** Supplier creating an immutable snapshot of the current game. */
    private final Supplier<GameSnapshot> snapshotSupplier;

    /** Supplier providing the current gameplay session identifier. */
    private final Supplier<UUID> sessionIdSupplier;

    /**
     * Creates a controller for player-initiated saving.
     *
     * <p>Dependencies are supplied through constructor
     * injection, allowing the controller to remain
     * independent of concrete graphical controls and
     * live gameplay implementation details.</p>
     *
     * @param service the service responsible for storing saved games
     * @param canSave the supplier determining whether saving is permitted
     * @param snapshotSupplier the supplier capturing the current game
     * @param sessionIdSupplier the supplier of the current session identifier
     * @throws NullPointerException if any argument is null
     */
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

    /**
     * Determines whether gameplay is currently eligible for saving.
     *
     * <p>The decision is delegated to the configured
     * eligibility supplier. This controller does not
     * independently inspect or modify gameplay state.</p>
     *
     * @return {@code true} if saving is currently permitted;
     *         otherwise {@code false}
     */
    public boolean canSave() {

        return canSave.getAsBoolean();
    }

    // =====================================================
    // Save current gameplay
    // =====================================================

    /**
     * Attempts to save the current gameplay session.
     *
     * <p>Gameplay eligibility is checked before obtaining
     * the session identifier and capturing an immutable
     * gameplay snapshot.</p>
     *
     * <p>The first save request does not authorise replacement
     * of an existing save. If the service reports that
     * replacement confirmation is required, the supplied
     * confirmation callback is invoked.</p>
     *
     * <p>Declining confirmation leaves the existing save
     * unchanged and returns {@link Result#CANCELLED}.</p>
     *
     * <p>After confirmation, eligibility and session identity
     * are checked again. If gameplay is no longer eligible,
     * or the original session has been replaced, the operation
     * returns {@link Result#NOT_PAUSED} without submitting
     * the confirmed replacement.</p>
     *
     * <p>The same immutable snapshot is used for the
     * initial and confirmed save attempts, preventing
     * inconsistent state capture during confirmation.</p>
     *
     * @param confirmOverwrite the callback determining whether
     *                         replacement of an existing save
     *                         is authorised
     * @return the outcome of the save operation
     * @throws NullPointerException if the confirmation callback
     *         is null, or the initial session identifier
     *         or snapshot supplier returns null
     * @throws IOException if a persistent save operation fails
     *         or the session is rejected by the save service
     */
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