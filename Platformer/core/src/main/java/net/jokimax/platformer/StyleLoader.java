package net.jokimax.platformer;

import com.badlogic.gdx.Gdx;
import com.badlogic.gdx.graphics.Color;
import com.badlogic.gdx.graphics.Pixmap;
import com.badlogic.gdx.graphics.Texture;
import com.badlogic.gdx.graphics.g2d.BitmapFont;
import com.badlogic.gdx.graphics.g2d.freetype.FreeTypeFontGenerator;
import com.badlogic.gdx.scenes.scene2d.ui.Skin;
import com.badlogic.gdx.scenes.scene2d.ui.TextButton;
import com.badlogic.gdx.scenes.scene2d.utils.TextureRegionDrawable;

import static net.jokimax.platformer.Constants.Constants.UI_BUTTON_SIZE;

public class StyleLoader {
    private final Skin styles;

    public StyleLoader(Skin styles) {
        this.styles = styles;
    }

    public void loadBasicButton() {
        Pixmap pixmap = new Pixmap(UI_BUTTON_SIZE, UI_BUTTON_SIZE, Pixmap.Format.RGBA8888);
        pixmap.setColor(Color.DARK_GRAY);
        pixmap.fill();
        pixmap.setColor(Color.BLACK);
        pixmap.drawRectangle(0, 0, UI_BUTTON_SIZE, UI_BUTTON_SIZE);
        Texture upTexture = new Texture(pixmap);
        upTexture.setFilter(Texture.TextureFilter.Nearest, Texture.TextureFilter.Nearest);

        pixmap.setColor(Color.GRAY);
        pixmap.fill();
        pixmap.setColor(Color.BLACK);
        pixmap.drawRectangle(0, 0, UI_BUTTON_SIZE, UI_BUTTON_SIZE);
        Texture downTexture = new Texture(pixmap);
        downTexture.setFilter(Texture.TextureFilter.Nearest, Texture.TextureFilter.Nearest);

        pixmap.dispose();

        FreeTypeFontGenerator generator = new FreeTypeFontGenerator(Gdx.files.internal("hack.ttf"));
        FreeTypeFontGenerator.FreeTypeFontParameter parameter = new FreeTypeFontGenerator.FreeTypeFontParameter();
        parameter.size = 64;
        BitmapFont font = generator.generateFont(parameter);
        float scaleFactor = (float) UI_BUTTON_SIZE / 128;
        font.getData().setScale(scaleFactor);
        generator.dispose();


        TextButton.TextButtonStyle basicButton = new TextButton.TextButtonStyle();
        basicButton.up = new TextureRegionDrawable(upTexture);
        basicButton.down = new TextureRegionDrawable(downTexture);
        basicButton.font = font;
        basicButton.fontColor = Color.WHITE;
        styles.add("basic_button", basicButton);
    }
}
