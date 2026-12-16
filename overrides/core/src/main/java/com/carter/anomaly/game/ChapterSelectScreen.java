package com.carter.anomaly.game;

import com.badlogic.gdx.Gdx;
import com.badlogic.gdx.ScreenAdapter;
import com.badlogic.gdx.graphics.GL20;
import com.badlogic.gdx.graphics.g2d.BitmapFont;
import com.badlogic.gdx.graphics.g2d.SpriteBatch;
import com.badlogic.gdx.graphics.glutils.ShapeRenderer;
import com.badlogic.gdx.InputAdapter;
import com.badlogic.gdx.graphics.Color;

public class ChapterSelectScreen extends ScreenAdapter {
    private SpriteBatch batch;
    private ShapeRenderer shapes;
    private BitmapFont font;
    private float w, h;
    private String message = "BOLUM SEC";
    private float messageTime = 0;

    @Override public void show() {
        w = Gdx.graphics.getWidth(); h = Gdx.graphics.getHeight();
        batch = new SpriteBatch();
        shapes = new ShapeRenderer();
        font = new BitmapFont();
        font.getData().setScale(Math.max(1f, h / 620f));
        Gdx.input.setInputProcessor(new InputAdapter() {
            @Override public boolean touchDown(int x, int y, int pointer, int button) {
                float sy = h - y;
                float top = h * .70f;
                float row = h * .075f;
                for (int i = 0; i < 10; i++) {
                    float cy = top - i * row;
                    if (sy > cy - row * .38f && sy < cy + row * .38f) {
                        if (i == 0) {
                            disposeUi();
                            Gdx.input.setInputProcessor(null);
                            Gdx.app.postRunnable(() -> Gdx.app.getApplicationListener());
                            ((TheAnomalyGame)Gdx.app.getApplicationListener()).startChapterOne();
                        } else {
                            message = "CHAPTER " + (i + 1) + " - YAKINDA GELECEK";
                            messageTime = 2.4f;
                        }
                        return true;
                    }
                }
                return true;
            }
        });
    }

    @Override public void render(float delta) {
        Gdx.gl.glClearColor(.025f, .018f, .025f, 1);
        Gdx.gl.glClear(GL20.GL_COLOR_BUFFER_BIT);
        shapes.begin(ShapeRenderer.ShapeType.Filled);
        shapes.setColor(.12f,.025f,.035f,1); shapes.rect(0,0,w,h);
        for(int i=0;i<10;i++){
            float cy=h*.70f-i*h*.075f;
            shapes.setColor(i==0?.42f:.13f,i==0?.055f:.035f,i==0?.07f:.045f,1);
            shapes.rect(w*.19f,cy-h*.025f,w*.62f,h*.052f);
        }
        shapes.end();
        batch.begin();
        font.setColor(Color.WHITE);
        font.draw(batch,"THE ANOMALY",w*.36f,h*.91f);
        font.setColor(new Color(.9f,.78f,.72f,1));
        font.draw(batch,"KARANLIGIN ICINDE NE OLDUGUNU BUL",w*.25f,h*.85f);
        for(int i=0;i<10;i++){
            float cy=h*.70f-i*h*.075f;
            font.setColor(i==0?Color.WHITE:new Color(.55f,.50f,.50f,1));
            font.draw(batch,"CHAPTER "+(i+1)+(i==0?"  -  OYNA":"  -  YAKINDA GELECEK"),w*.25f,cy+h*.008f);
        }
        if(messageTime>0){messageTime-=delta;font.setColor(Color.WHITE);font.draw(batch,message,w*.32f,h*.08f);}
        batch.end();
    }
    private void disposeUi(){ if(batch!=null)batch.dispose(); if(shapes!=null)shapes.dispose(); if(font!=null)font.dispose(); }
    @Override public void dispose(){disposeUi();}
}