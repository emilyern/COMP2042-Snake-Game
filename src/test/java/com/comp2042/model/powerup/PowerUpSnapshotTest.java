
package com.comp2042.model.powerup;

import org.junit.jupiter.api.Test;

import java.util.ArrayList;
import java.util.Arrays;
import java.util.List;

import static org.junit.jupiter.api.Assertions.*;

class PowerUpSnapshotTest {

    // Test 1 - Empty snapshot.

    @Test
    void shouldSupportEmptySnapshot() {

        PowerUpSnapshot snapshot =
                new PowerUpSnapshot(List.of());

        assertTrue(
                snapshot.isEmpty()
        );

        assertTrue(
                snapshot.effects().isEmpty()
        );

        assertFalse(
                snapshot.isActive(PowerUpType.SHIELD)
        );

        assertTrue(
                snapshot.find(PowerUpType.SHIELD).isEmpty()
        );
    }

    // Test 2 - Find an existing effect.

    @Test
    void shouldFindActiveEffects() {

        ActivePowerUp shield =
                ActivePowerUp.start(
                        PowerUpType.SHIELD
                );

        ActivePowerUp ghost =
                ActivePowerUp.start(
                        PowerUpType.GHOST
                );

        PowerUpSnapshot snapshot =
                new PowerUpSnapshot(
                        List.of(shield, ghost)
                );

        assertFalse(
                snapshot.isEmpty()
        );

        assertTrue(
                snapshot.isActive(PowerUpType.SHIELD)
        );

        assertTrue(
                snapshot.isActive(PowerUpType.GHOST)
        );

        assertEquals(
                shield,
                snapshot.find(
                        PowerUpType.SHIELD
                ).orElseThrow()
        );

        assertEquals(
                ghost,
                snapshot.find(
                        PowerUpType.GHOST
                ).orElseThrow()
        );

        assertFalse(
                snapshot.isActive(PowerUpType.RAINBOW)
        );
    }

    // Test 3 - Defensive copying.

    @Test
    void shouldNotBeAffectedByOriginalListChanges() {

        List<ActivePowerUp> original =
                new ArrayList<>();

        original.add(
                ActivePowerUp.start(
                        PowerUpType.SHIELD
                )
        );

        PowerUpSnapshot snapshot =
                new PowerUpSnapshot(original);

        original.clear();

        original.add(
                ActivePowerUp.start(
                        PowerUpType.GHOST
                )
        );

        assertEquals(
                1,
                snapshot.effects().size()
        );

        assertTrue(
                snapshot.isActive(PowerUpType.SHIELD)
        );

        assertFalse(
                snapshot.isActive(PowerUpType.GHOST)
        );
    }

    // Test 4 - Prevent snapshot modification.

    @Test
    void snapshotEffectsShouldBeImmutable() {

        PowerUpSnapshot snapshot =
                new PowerUpSnapshot(
                        List.of(
                                ActivePowerUp.start(
                                        PowerUpType.SHIELD
                                )
                        )
                );

        assertThrows(
                UnsupportedOperationException.class,
                () -> snapshot.effects().add(
                        ActivePowerUp.start(
                                PowerUpType.GHOST
                        )
                )
        );

        assertThrows(
                UnsupportedOperationException.class,
                () -> snapshot.effects().clear()
        );

        assertThrows(
                UnsupportedOperationException.class,
                () -> snapshot.effects().remove(0)
        );
    }

    // Test 5 - Null validation.

    @Test
    void shouldRejectNullSnapshotInputs() {

        assertThrows(
                NullPointerException.class,
                () -> new PowerUpSnapshot(null)
        );

        assertThrows(
                NullPointerException.class,
                () -> new PowerUpSnapshot(
                        Arrays.asList(
                                ActivePowerUp.start(
                                        PowerUpType.SHIELD
                                ),
                                null
                        )
                )
        );

        PowerUpSnapshot snapshot =
                new PowerUpSnapshot(List.of());

        assertThrows(
                NullPointerException.class,
                () -> snapshot.find(null)
        );

        assertThrows(
                NullPointerException.class,
                () -> snapshot.isActive(null)
        );
    }
}
