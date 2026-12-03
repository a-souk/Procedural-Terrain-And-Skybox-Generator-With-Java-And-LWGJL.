package terrainControlPanel;

import java.awt.GridLayout;

import javax.swing.BorderFactory;
import javax.swing.JPanel;

//Path settings sub-panel (Z-position, width, transition zone, curve width/frequency) and path texture selection.
@SuppressWarnings("serial")
public class TerrainPathPanel extends JPanel {

    public TerrainPathPanel(ControlPanel.Settings settings) {
        setLayout(new GridLayout(6, 1, 6, 6));
        setBorder(BorderFactory.createTitledBorder("Path & Curve"));

        // Central position of the path on the Z-axis
        add(ControlPanel.createSlider(
            "Path Center (Z)", 0, 500, (int) settings.pathZCenter,
            val -> String.valueOf(val),
            val -> {
                settings.pathZCenter = val;
                settings.changeParameter = true;
            }
        ));

        // Width of the flat section of the path
        add(ControlPanel.createSlider(
            "Path Width", 10, 200, (int) settings.pathWidth,
            val -> String.valueOf(val),
            val -> {
                settings.pathWidth = val;
                settings.changeParameter = true;
            }
        ));

        // Range of smooth transition from the path to the natural ground
        add(ControlPanel.createSlider(
            "Hill Blend Width", 10, 250, (int) settings.pathBlendWidth,
            val -> String.valueOf(val),
            val -> {
                settings.pathBlendWidth = val;
                settings.changeParameter = true;
            }
        ));

        // Amplitude of the sinusoidal path curve
        add(ControlPanel.createSlider(
            "Curve Amplitude", 0, 300, (int) settings.pathCurveAmplitude,
            val -> String.valueOf(val),
            val -> {
                settings.pathCurveAmplitude = val;
                settings.changeParameter = true;
            }
        ));

        // Path curve frequency
        add(ControlPanel.createSlider(
            "Curve Frequency", 1, 20, (int) (settings.pathCurveFrequency * 1000.0f),
            val -> String.format("%.3f", val / 1000.0f),
            val -> {
                settings.pathCurveFrequency = val / 1000.0f;
                settings.changeParameter = true;
            }
        ));

        // Path texture selector
        add(ControlPanel.createTextureSelectorPanel(this, "Path", newPath -> {
            settings.pathTextureResource = newPath;
            settings.pathTexture = true;
        }));
    }
}
