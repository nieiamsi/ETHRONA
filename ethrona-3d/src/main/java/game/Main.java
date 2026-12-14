package game;

import com.jme3.app.SimpleApplication;
import com.jme3.font.BitmapText;
import com.jme3.light.DirectionalLight;
import com.jme3.material.Material;
import com.jme3.math.ColorRGBA;
import com.jme3.math.Vector3f;
import com.jme3.scene.Geometry;
import com.jme3.scene.shape.Box;
import com.jme3.system.AppSettings;

public class Main extends SimpleApplication {

    public static void main(String[] args) {
        Main app = new Main();
        AppSettings settings = new AppSettings(true);
        settings.setTitle("ETHRONA 3D - Chronicles of Ethiopia");
        settings.setResolution(1280, 720);
        settings.setVSync(true);
        app.setSettings(settings);
        app.setShowSettings(false);
        app.start();
    }

    @Override
    public void simpleInitApp() {
        viewPort.setBackgroundColor(new ColorRGBA(0.06f, 0.08f, 0.12f, 1.0f));

        // Arena ground slab
        Box groundMesh = new Box(12f, 0.2f, 6f);
        Geometry ground = new Geometry("ArenaGround", groundMesh);
        Material groundMat = new Material(assetManager, "Common/MatDefs/Light/Lighting.j3md");
        groundMat.setBoolean("UseMaterialColors", true);
        groundMat.setColor("Diffuse", new ColorRGBA(0.22f, 0.26f, 0.32f, 1f));
        ground.setMaterial(groundMat);
        ground.setLocalTranslation(0f, -0.2f, 0f);
        rootNode.attachChild(ground);

        // Directional sunlight
        DirectionalLight sun = new DirectionalLight();
        sun.setDirection(new Vector3f(-0.4f, -1f, -0.5f).normalizeLocal());
        sun.setColor(ColorRGBA.White);
        rootNode.addLight(sun);

        // Camera angle for 3D side/arena combat
        cam.setLocation(new Vector3f(0f, 3.2f, 11f));
        cam.lookAt(new Vector3f(0f, 1.0f, 0f), Vector3f.UNIT_Y);

        // HUD header text
        BitmapText hudTitle = new BitmapText(guiFont);
        hudTitle.setSize(guiFont.getCharSet().getRenderedSize() * 1.4f);
        hudTitle.setColor(ColorRGBA.Yellow);
        hudTitle.setText("ETHRONA 3D  |  STAGE 01: BATTLE OF ADWA (1896)");
        hudTitle.setLocalTranslation(20f, settings.getHeight() - 20f, 0f);
        guiNode.attachChild(hudTitle);
    }
}
