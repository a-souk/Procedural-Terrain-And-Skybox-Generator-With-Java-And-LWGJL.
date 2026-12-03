package terrainControlPanel;

import java.awt.GridLayout;

import javax.swing.BorderFactory;
import javax.swing.JPanel;


//In this class, we create a sub-panel for relief settings (Scale, Roughness, Height Multiplier)
//and for selecting height textures.
@SuppressWarnings("serial")
public class TerrainNoisePanel extends JPanel {

    public TerrainNoisePanel(ControlPanel.Settings settings) {
        setLayout(new GridLayout(6, 1, 6, 6));
        setBorder(BorderFactory.createTitledBorder("Terrain Noise"));

        // Noise scale slider
        add(ControlPanel.createSlider(
            "Scale", 1, 200, (int) settings.scale,
            val -> String.valueOf(val),
            val -> {
                settings.scale = val;
                settings.changeParameter = true;
            }
        ));

        // Roughness slider
        add(ControlPanel.createSlider(
            "Roughness", 0, 10, (int) (settings.roughness * 10.0f),
            val -> String.format("%.1f", val / 10.0f),
            val -> {
                settings.roughness = val / 10.0f;
                settings.changeParameter = true;
            }
        ));

        // Vertex height multiplier slider
        add(ControlPanel.createSlider(
            "Height Multiplier", 1, 40, (int) settings.heightMultiplier,
            val -> String.valueOf(val),
            val -> {
                settings.heightMultiplier = val;
                settings.changeParameter = true;
            }
        ));

        // Texture selectors by elevation zone
        add(ControlPanel.createTextureSelectorPanel(this, "Low", newPath -> {
            settings.lowTextureResource = newPath;
            settings.lowTerrainTextures = true;
        }));

        add(ControlPanel.createTextureSelectorPanel(this, "Mid", newPath -> {
            settings.midTextureResource = newPath;
            settings.midTerrainTextures = true;
        }));

        add(ControlPanel.createTextureSelectorPanel(this, "High", newPath -> {
            settings.highTextureResource = newPath;
            settings.highTerrainTextures = true;
        }));
    }
}