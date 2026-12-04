
package com.comp2042.event;

// R13 - Common Observer interface.
@FunctionalInterface
public interface GameEventListener {

    void onGameEvent(GameEvent event);
}
