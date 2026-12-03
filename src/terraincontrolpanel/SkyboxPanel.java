package terrainControlPanel;

import java.awt.GridLayout;

import javax.swing.BorderFactory;
import javax.swing.JPanel;

import system.skybox.Skybox;

// Sub-panel for live Skybox parameters (cloud coverage, cloud speed, day/night cycle speed)
@SuppressWarnings("serial")
public class SkyboxPanel extends JPanel {

    public SkyboxPanel(Skybox skybox) {
        setLayout(new GridLayout(3, 1, 6, 6));
        setBorder(BorderFactory.createTitledBorder("Skybox"));

        // Cloud coverage slider (0.00 - 1.00)
        add(ControlPanel.createSlider(
            "Cloud Coverage", 0, 100, Math.round(skybox.getCloudCoverange() * 100.0f),
            val -> String.format("%.2f", val / 100.0f),
            val -> skybox.setCloudCoverange(val / 100.0f)
        ));

        // Cloud speed slider (0.00 - 2.00)
        add(ControlPanel.createSlider(
            "Cloud Speed", 0, 200, Math.round(skybox.getCloudSpeed() * 100.0f),
            val -> String.format("%.2f", val / 100.0f),
            val -> skybox.setCloudSpeed(val / 100.0f)
        ));

        // Day/Night transition speed slider (0.00 - 2.00)
        add(ControlPanel.createSlider(
            "Day/Night Speed", 0, 200, Math.round(skybox.getDayNightSpeed() * 100.0f),
            val -> String.format("%.2f", val / 100.0f),
            val -> skybox.setDayNightSpeed(val / 100.0f)
        ));
    }
}