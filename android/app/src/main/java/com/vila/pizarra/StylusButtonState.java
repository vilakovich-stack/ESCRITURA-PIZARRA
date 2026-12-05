package com.vila.pizarra;
/** Turns repeated hover/touch reports into one pulse per physical press. */
public final class StylusButtonState {
 private boolean down;
 public boolean isDown(){return down;}
 public boolean update(boolean pressed){boolean rising=pressed&&!down;down=pressed;return rising;}
}
