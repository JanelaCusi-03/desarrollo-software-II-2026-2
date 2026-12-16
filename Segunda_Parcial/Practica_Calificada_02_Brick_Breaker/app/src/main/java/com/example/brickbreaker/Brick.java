package com.example.brickbreaker;

public class Brick {
    public final float x, y, hw, hh;
    public int hits;                 // golpes restantes (2 = ladrillo duro)
    public final float[] color;

    public Brick(float x, float y, float hw, float hh, int hits, float[] color) {
        this.x = x; this.y = y; this.hw = hw; this.hh = hh;
        this.hits = hits; this.color = color;
    }
    public boolean alive() { return hits > 0; }
}
