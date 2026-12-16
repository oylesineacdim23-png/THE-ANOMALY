package com.carter.anomaly.game;

import com.badlogic.gdx.Gdx;
import com.badlogic.gdx.Input;
import com.badlogic.gdx.InputAdapter;
import com.badlogic.gdx.ScreenAdapter;
import com.badlogic.gdx.graphics.*;
import com.badlogic.gdx.graphics.g2d.BitmapFont;
import com.badlogic.gdx.graphics.g2d.SpriteBatch;
import com.badlogic.gdx.graphics.glutils.ShapeRenderer;
import com.badlogic.gdx.graphics.g3d.*;
import com.badlogic.gdx.graphics.g3d.attributes.ColorAttribute;
import com.badlogic.gdx.graphics.g3d.environment.DirectionalLight;
import com.badlogic.gdx.graphics.VertexAttributes;
import com.badlogic.gdx.graphics.g3d.utils.ModelBuilder;
import com.badlogic.gdx.graphics.g3d.ModelBatch;
import com.badlogic.gdx.math.MathUtils;
import com.badlogic.gdx.math.Vector3;
import java.util.ArrayList;
import java.util.List;

public class ChapterOneScreen extends ScreenAdapter {
    private static class Item {
        ModelInstance model;
        Vector3 pos;
        boolean food, anomaly, found;
        Item(ModelInstance m, Vector3 p, boolean f, boolean a) { model=m; pos=p; food=f; anomaly=a; }
    }
    private PerspectiveCamera camera;
    private ModelBatch modelBatch;
    private ModelBuilder builder;
    private Environment environment;
    private Model floorModel, wallModel, monsterModel, foodModel, anomalyModel;
    private ModelInstance monster;
    private final List<ModelInstance> world = new ArrayList<ModelInstance>();
    private final List<Item> items = new ArrayList<Item>();
    private SpriteBatch hud;
    private ShapeRenderer shapes;
    private BitmapFont font;
    private float yaw=0, pitch=0, stamina=100, monsterDistance=24, monsterSpeed=0.7f;
    private float moveX, moveY, lookX, lookY;
    private boolean moving=false, running=false;
    private int photos=0;
    private String notice="10 ANOMALIYI BUL VE FOTOGRAFLA";
    private float noticeTimer=4;
    private final Vector3 monsterPos = new Vector3(8,0,8);
    private final Vector3 forward = new Vector3(), right = new Vector3();
    private int screenW, screenH;

    @Override public void show() {
        screenW=Gdx.graphics.getWidth(); screenH=Gdx.graphics.getHeight();
        camera=new PerspectiveCamera(70,screenW,screenH);
        camera.position.set(0,1.65f,2f); camera.near=.08f; camera.far=90f;
        camera.direction.set(0,0,-1); camera.update();
        modelBatch=new ModelBatch(); builder=new ModelBuilder();
        environment=new Environment();
        environment.set(new ColorAttribute(ColorAttribute.AmbientLight,.72f,.68f,.52f,1));
        environment.add(new DirectionalLight().set(.45f,.42f,.32f,-.4f,-1f,-.25f));
        floorModel=builder.createBox(2,0.12f,2,new Material(ColorAttribute.createDiffuse(new Color(.58f,.53f,.34f,1f))), VertexAttributes.Usage.Position|VertexAttributes.Usage.Normal);
        wallModel=builder.createBox(2.2f,2.8f,.18f,new Material(ColorAttribute.createDiffuse(new Color(.72f,.67f,.42f,1f))),VertexAttributes.Usage.Position|VertexAttributes.Usage.Normal);
        monsterModel=builder.createCapsule(.42f,2.15f,12,new Material(ColorAttribute.createDiffuse(new Color(.045f,.035f,.045f,1f))),VertexAttributes.Usage.Position|VertexAttributes.Usage.Normal);
        foodModel=builder.createBox(.42f,.25f,.42f,new Material(ColorAttribute.createDiffuse(new Color(.25f,.8f,.28f,1f))),VertexAttributes.Usage.Position|VertexAttributes.Usage.Normal);
        anomalyModel=builder.createBox(.9f,.9f,.12f,new Material(ColorAttribute.createDiffuse(new Color(.2f,.12f,.1f,1f))),VertexAttributes.Usage.Position|VertexAttributes.Usage.Normal);
        buildMaze();
        monster=new ModelInstance(monsterModel); monster.transform.setToTranslation(monsterPos.x,1.05f,monsterPos.z);
        hud=new SpriteBatch(); shapes=new ShapeRenderer(); font=new BitmapFont();
        font.getData().setScale(Math.max(.85f,screenH/760f));
        Gdx.input.setInputProcessor(new InputAdapter(){
            @Override public boolean touchDown(int x,int y,int pointer,int button){
                float sy=screenH-y;
                if(x>screenW*.78f && sy<screenH*.30f){ running=true; return true; }
                if(x>screenW*.78f && sy<screenH*.48f){ takePhoto(); return true; }
                if(x>screenW*.62f && sy<screenH*.18f){ eatFood(); return true; }
                if(x<screenW*.48f){ moving=true; moveX=(x-screenW*.22f)/(screenW*.22f); moveY=(screenH-y-screenH*.22f)/(screenH*.22f); }
                else { lookX=x; lookY=y; }
                return true;
            }
            @Override public boolean touchDragged(int x,int y,int pointer){
                if(x<screenW*.48f){ moveX=MathUtils.clamp((x-screenW*.22f)/(screenW*.22f),-1,1); moveY=MathUtils.clamp(((screenH-y)-screenH*.22f)/(screenH*.22f),-1,1); }
                else { yaw-=(x-lookX)*.0032f; pitch=MathUtils.clamp(pitch+(y-lookY)*.0025f,-.8f,.8f); lookX=x; lookY=y; }
                return true;
            }
            @Override public boolean touchUp(int x,int y,int pointer,int button){ moving=false; running=false; moveX=moveY=0; return true; }
        });
    }
    private void buildMaze(){
        for(int x=-5;x<=5;x++) for(int z=-5;z<=5;z++){
            ModelInstance f=new ModelInstance(floorModel); f.transform.setToTranslation(x*2,-.08f,z*2); world.add(f);
            if(x==-5||x==5||z==-5||z==5 || ((x*7+z*11)%9==0 && x!=0 && z!=0)){
                ModelInstance a=new ModelInstance(wallModel); a.transform.setToTranslation(x*2,1.35f,z*2); world.add(a);
            }
        }
        for(int i=0;i<10;i++){
            Vector3 p=new Vector3(((i%5)-2)*3.2f,1.2f,((i/5)-.5f)*9f-3f);
            ModelInstance m=new ModelInstance(anomalyModel); m.transform.setToTranslation(p.x,p.y,p.z-1.1f); world.add(m);
            items.add(new Item(m,p,false,true));
        }
        for(int i=0;i<7;i++){
            Vector3 p=new Vector3(-7+(i*2.3f),.25f,5-(i%3)*4);
            ModelInstance m=new ModelInstance(foodModel); m.transform.setToTranslation(p.x,p.y,p.z); world.add(m);
            items.add(new Item(m,p,true,false));
        }
    }
    private void takePhoto(){
        boolean hit=false;
        Vector3 dir=new Vector3(camera.direction).nor();
        for(Item it:items) if(it.anomaly&&!it.found){
            Vector3 to=new Vector3(it.pos).sub(camera.position);
            float d=to.len();
            if(d<11 && dir.dot(to.nor())>.94f){it.found=true;it.model.transform.setToScaling(new Vector3(0,0,0));photos++;hit=true;break;}
        }
        if(hit) notice="ANOMALI FOTOGRAFLANDI  "+photos+"/10";
        else notice="FOTOGRAF CEKILDI - SES CANAVARI CEKTI";
        noticeTimer=2.5f; monsterSpeed=3.2f;
    }
    private void eatFood(){
        for(Item it:items) if(it.food&&!it.found && camera.position.dst(it.pos)<2.2f){
            it.found=true; it.model.transform.setToScaling(new Vector3(0,0,0)); stamina=Math.min(100,stamina+35);
            notice="YEMEK YENDI - KOSU ENERJISI ARTTI"; noticeTimer=2.2f; return;
        }
        notice="YAKINDA YIYECEK YOK"; noticeTimer=1.5f;
    }
    @Override public void render(float delta){
        float dt=Math.min(delta,.04f);
        yaw += (Gdx.input.isKeyPressed(Input.Keys.LEFT)?1:0)*dt;
        yaw -= (Gdx.input.isKeyPressed(Input.Keys.RIGHT)?1:0)*dt;
        camera.direction.set(-MathUtils.sin(yaw),0,-MathUtils.cos(yaw));
        camera.direction.rotate(Vector3.X,pitch).nor();
        forward.set(camera.direction.x,0,camera.direction.z).nor();
        right.set(forward).crs(Vector3.Y).nor();
        float speed=running&&stamina>0?4.3f:2.0f;
        if(running&&moving&&stamina>0) stamina=Math.max(0,stamina-17*dt); else stamina=Math.min(100,stamina+5*dt);
        float mx=(moving?moveX:0)+(Gdx.input.isKeyPressed(Input.Keys.A)?-1:0)+(Gdx.input.isKeyPressed(Input.Keys.D)?1:0);
        float my=(moving?moveY:0)+(Gdx.input.isKeyPressed(Input.Keys.W)?1:0)+(Gdx.input.isKeyPressed(Input.Keys.S)?-1:0);
        if(Math.abs(mx)+Math.abs(my)>.05f){
            camera.position.mulAdd(right,mx*speed*dt).mulAdd(forward,my*speed*dt);
            monsterSpeed=running?2.5f:.7f;
        }
        Vector3 toPlayer=new Vector3(camera.position.x,0,camera.position.z).sub(monsterPos);
        monsterDistance=toPlayer.len();
        if(monsterDistance>1.7f){toPlayer.nor().scl(monsterSpeed*dt);monsterPos.add(toPlayer);monster.transform.setToTranslation(monsterPos.x,1.05f,monsterPos.z);}
        camera.position.x=MathUtils.clamp(camera.position.x,-9.2f,9.2f);
        camera.position.z=MathUtils.clamp(camera.position.z,-9.2f,9.2f);
        camera.update();
        Gdx.gl.glViewport(0,0,screenW,screenH);
        Gdx.gl.glClearColor(.34f,.29f,.16f,1); Gdx.gl.glClear(GL20.GL_COLOR_BUFFER_BIT|GL20.GL_DEPTH_BUFFER_BIT);
        Gdx.gl.glEnable(GL20.GL_DEPTH_TEST);
        modelBatch.begin(camera); for(ModelInstance m:world)modelBatch.render(m,environment); modelBatch.render(monster,environment); modelBatch.end();
        drawHud(dt);
    }
    private void drawHud(float dt){
        shapes.begin(ShapeRenderer.ShapeType.Filled);
        shapes.setColor(0,0,0,.55f); shapes.rect(0,0,screenW,screenH*.12f);
        shapes.setColor(.2f,.2f,.2f,1); shapes.rect(screenW*.04f,screenH*.91f,screenW*.24f,screenH*.018f);
        shapes.setColor(.2f,.85f,.3f,1); shapes.rect(screenW*.04f,screenH*.91f,screenW*.24f*(stamina/100f),screenH*.018f);
        shapes.setColor(.25f,.25f,.25f,1); shapes.circle(screenW*.22f,screenH*.19f,screenH*.105f);
        shapes.setColor(.7f,.7f,.7f,1); shapes.circle(screenW*.22f+moveX*screenH*.05f,screenH*.19f+moveY*screenH*.05f,screenH*.035f);
        shapes.setColor(.55f,.12f,.1f,1); shapes.rect(screenW*.82f,screenH*.13f,screenW*.14f,screenH*.09f);
        shapes.setColor(.2f,.3f,.45f,1); shapes.rect(screenW*.82f,screenH*.25f,screenW*.14f,screenH*.09f);
        shapes.setColor(.2f,.5f,.25f,1); shapes.rect(screenW*.65f,screenH*.06f,screenW*.14f,screenH*.07f);
        shapes.end();
        hud.begin(); font.setColor(Color.WHITE);
        font.draw(hud,"ENERJI",screenW*.04f,screenH*.95f);
        font.draw(hud,"FOTOGRAF: "+photos+"/10",screenW*.04f,screenH*.87f);
        font.draw(hud,"ANOMALI: "+(int)monsterDistance+" m",screenW*.04f,screenH*.82f);
        font.draw(hud,"KOS",screenW*.86f,screenH*.185f);
        font.draw(hud,"FOTO",screenW*.86f,screenH*.305f);
        font.draw(hud,"YE",screenW*.70f,screenH*.105f);
        if(noticeTimer>0){noticeTimer-=dt;font.draw(hud,notice,screenW*.31f,screenH*.94f);}
        hud.end();
    }
    @Override public void dispose(){
        if(modelBatch!=null)modelBatch.dispose(); if(hud!=null)hud.dispose(); if(shapes!=null)shapes.dispose(); if(font!=null)font.dispose();
        if(floorModel!=null)floorModel.dispose(); if(wallModel!=null)wallModel.dispose(); if(monsterModel!=null)monsterModel.dispose(); if(foodModel!=null)foodModel.dispose(); if(anomalyModel!=null)anomalyModel.dispose();
    }
}