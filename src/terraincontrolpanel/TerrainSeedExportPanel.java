package terrainControlPanel;

import java.awt.BorderLayout;
import java.awt.GridLayout;
import java.io.File;
import java.util.Random;

import javax.swing.BorderFactory;
import javax.swing.JButton;
import javax.swing.JFileChooser;
import javax.swing.JPanel;
import javax.swing.filechooser.FileNameExtensionFilter;

//Action panel for generating a random seed and terrain/path parameters, as well as selecting a 
//route for export to an OBJ file.@SuppressWarnings("serial")
@SuppressWarnings("serial")
public class TerrainSeedExportPanel extends JPanel {

    private final Random random = new Random();

    public TerrainSeedExportPanel(ControlPanel.Settings settings) {
        setLayout(new BorderLayout(5, 5));
        setBorder(BorderFactory.createEmptyBorder(8, 15, 10, 15));

    	// Button for the random generation of a seed, a relief, and a path
        JButton randomSeedBtn = new JButton("Generate Random Seed");
        randomSeedBtn.addActionListener(e -> {
            int newSeed = random.nextInt(100_000) + 1;
            settings.seed = newSeed;

            // Random relief values ​​within safe limits
            settings.scale = 3.0f + random.nextFloat() * 40.0f;
            settings.roughness = 0.2f + random.nextFloat() * 0.6f; 
            settings.heightMultiplier = 10.0f + random.nextFloat() * 25.0f;

            // Random path & curve values
            settings.pathZCenter = 200.0f + random.nextFloat() * 400.0f;
            settings.pathWidth = 35.0f + random.nextFloat() * 65.0f;
            settings.pathBlendWidth = 40.0f + random.nextFloat() * 90.0f;
            settings.pathCurveAmplitude = random.nextFloat() * 180.0f;
            settings.pathCurveFrequency = 0.002f + random.nextFloat() * 0.012f;

            settings.changeParameter = true;
        });

        // Destination selection and OBJ export request button
        JButton exportBtn = new JButton("Export OBJ");
        exportBtn.addActionListener(e -> {
            File desktopDir = new File(System.getProperty("user.home"), "Desktop");
            JFileChooser chooser = new JFileChooser(desktopDir);
            chooser.setDialogTitle("Export Terrain to OBJ");
            chooser.setSelectedFile(new File(desktopDir, "terrain_export.obj"));
            chooser.setFileFilter(new FileNameExtensionFilter("Wavefront OBJ (*.obj)", "obj"));

            if (chooser.showSaveDialog(this) == JFileChooser.APPROVE_OPTION) {
                File selectedFile = chooser.getSelectedFile();
                String path = selectedFile.getAbsolutePath();
                if (!path.toLowerCase().endsWith(".obj")) {
                    path += ".obj";
                }
                settings.exportFilePath = path;
                settings.exportRequested = true;
            }
        });

        JPanel buttonsRow = new JPanel(new GridLayout(1, 2, 8, 0));
        buttonsRow.add(randomSeedBtn);
        buttonsRow.add(exportBtn);

        add(buttonsRow, BorderLayout.CENTER);
    }
}
