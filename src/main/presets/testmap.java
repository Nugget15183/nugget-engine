package main.presets;

import engine.graphics.Material;
import engine.gui.*;
import engine.gui.text.FontAtlas;
import engine.math.Vector2f;
import engine.math.Vector3f;
import engine.math.Vector4f;
import engine.objects.GameObject;
import engine.objects.settings.ObjectSettings;
import engine.objects.ParticleEmitter;
import engine.utils.FileUtils;
import main.Managers.MeshManager;

public class testmap {
    public static ParticleEmitter testEmitter = null;

    public static void load() {

        Material gm = new Material(new Vector4f(0.5f,0.5f,0.5f,1f));

        GameObject monke = MeshManager.instantiateMesh("models/models/monkey.obj",
                new ObjectSettings(
                        new Vector3f(1,1,1),
                        new Vector3f(0,0,0),
                        new Vector3f(0,100,0),
                        gm,
                        false,
                        false,
                        true,
                        1,
                        0.5f
                ),
                GameObject.class
        );

        GameObject floor = MeshManager.instantiateMesh("models/models/cube.obj",
                new ObjectSettings(
                        new Vector3f(10,10,10),
                        new Vector3f(90,0,0),
                        new Vector3f(0,-.5f,0),
                        gm,
                        true,
                        true,
                        true,
                        1,
                        0.5f
                ),
                GameObject.class
        );
        /*
        ParticleEmitter particleEmitter = MeshManager.instantiateMesh("models/models/cube.obj",
                new ParticleEmitterSettings(
                        new Vector3f(1,1,1),
                        new Vector3f(90,0,0),
                        new Vector3f(5,15f,0),
                        gm,
                        true,
                        true,
                        false,
                        1,
                        0f,
                        gm,
                        "models/models/cube.obj",
                        100,
                        new Vector3f(.1f,.1f,.1f),
                        1000,
                        22,
                        300,
                        new Vector3f(0,0,1)
                ),
                ParticleEmitter.class
        );

        particleEmitter.start();

         */

        GuiButton testitem = new GuiButton(
                new Vector2f(0f, 0f),
                new Vector2f(0.2f, 0.2f),
                new Material("textures/choco.png", new Vector4f(1.0f, 1.0f, 1.0f, 0.5f)),
                new Vector2f(0.22f,0.22f),
                true,
                true
        );

        testitem.getMaterial().create();


        Material fontMaterial = new Material("textures/Sans Mono.png");
        fontMaterial.create();

        FontAtlas atlas = new FontAtlas(fontMaterial, "textures/Sans Mono.png", 16, 16);

        /*
        GuiText t = new GuiText(
                new Vector2f(0f, 0.5f),
                0.04f,
                atlas,
                "TEST TEST 1234!"
        );

        GuiRenderer.guiItems.add(t);

         */

        GuiTextBox txb = new GuiTextBox(
                new Vector2f(0f, 0.5f),
                new Vector2f(0.2f, 0.2f),
                new Material(new Vector4f(0f,0f,0f,0.5f)),
                1f,
                atlas,
                "This is a test textbox! Hello world!"
        );

        GuiRenderer.guiItems.add(txb);

        GuiRenderer.guiItems.add(testitem);
    }
}
