package com.carter.anomaly.game;

import com.badlogic.gdx.Game;

public class TheAnomalyGame extends Game {
    @Override public void create() { setScreen(new ChapterSelectScreen(this)); }
    public void startChapterOne() { setScreen(new ChapterOneScreen()); }
}