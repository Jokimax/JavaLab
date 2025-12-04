package net.jokimax.platformer.Constants;

public final class Constants {
    private Constants() {}

    public static final int VIRTUAL_WIDTH = 320;
    public static final int VIRTUAL_HEIGHT = 176;
    public static final int TILE_SIZE = 16;
    public static final int EDITING_BAR_SIZE = 20;
    public static final int UI_BUTTON_PADDING_SIDE = 4;
    public static final int UI_BUTTON_PADDING_BOTTOM = 2;
    public static final int UI_BUTTON_SIZE = 16;
    public static final int TILEMAP_MIN_WIDTH = 20;
    public static final float HOLD_REPEAT_DELAY = 0.15f;
    public static final float HITBOX_WIDTH = TILE_SIZE * 0.8f;
    public static final float HITBOX_HEIGHT = TILE_SIZE * 0.9f;
    public static final float HITBOX_X_OFFSET = (TILE_SIZE - HITBOX_WIDTH) / 2;
    public static final float HITBOX_Y_OFFSET = 0;
}
