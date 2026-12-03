package terrainControlPanel;

import javax.swing.*;
import javax.swing.filechooser.FileNameExtensionFilter;

import system.skybox.Skybox;

import java.awt.*;
import java.io.File;
import java.util.function.Consumer;
import java.util.function.Function;

//Central control window (Swing UI) that coordinates the relief, path, and seed/export panels.
@SuppressWarnings("serial")
public class ControlPanel extends JFrame {


    public static class Settings extends TerrainSettings {
    } 

    public ControlPanel(Settings settings, Skybox skybox) {
        setTitle("Terrain And Skybox Generator Controls");
        setSize(460, 830);
        setDefaultCloseOperation(JFrame.EXIT_ON_CLOSE);
        setLayout(new BorderLayout());

        // Κάθετη διάταξη για τα δύο βασικά θεματικά panels
        JPanel contentPanel = new JPanel();
        contentPanel.setLayout(new BoxLayout(contentPanel, BoxLayout.Y_AXIS));
        contentPanel.setBorder(BorderFactory.createEmptyBorder(10, 10, 10, 10));

        contentPanel.add(new TerrainNoisePanel(settings));
        contentPanel.add(Box.createVerticalStrut(10));
        contentPanel.add(new TerrainPathPanel(settings));
        contentPanel.add(Box.createVerticalStrut(10));
        contentPanel.add(new SkyboxPanel(skybox));

        // ScrollPane so that all controls remain accessible on smaller screens
        JScrollPane scrollPane = new JScrollPane(contentPanel);
        scrollPane.setBorder(null);
        scrollPane.getVerticalScrollBar().setUnitIncrement(16);

        add(scrollPane, BorderLayout.CENTER);
        add(new TerrainSeedExportPanel(settings), BorderLayout.SOUTH);

        setLocationRelativeTo(null);
        setVisible(true);
    }

    //Creates a texture image (PNG/JPG) selection panel with a file existence check.
    static JPanel createTextureSelectorPanel(Component parent, String labelName, Consumer<String> onSelected) {
        JPanel panel = new JPanel(new BorderLayout(5, 5));
        panel.setBorder(BorderFactory.createTitledBorder(labelName + " Texture (Resources)"));

        JButton selectBtn = new JButton("Select " + labelName + " from Resources...");
        selectBtn.addActionListener(e -> {
            JFileChooser chooser = new JFileChooser(new File("."));
            chooser.setDialogTitle("Select " + labelName + " Texture");
            chooser.setFileFilter(new FileNameExtensionFilter("Images (PNG, JPG)", "png", "jpg", "jpeg"));

            if (chooser.showOpenDialog(parent) == JFileChooser.APPROVE_OPTION) {
                File chosen = chooser.getSelectedFile();
                if (chosen == null || !chosen.exists() || !chosen.isFile()) {
                    JOptionPane.showMessageDialog(
                        parent,
                        "Το επιλεγμένο αρχείο δεν βρέθηκε.",
                        "Σφάλμα",
                        JOptionPane.ERROR_MESSAGE
                    );
                    return;
                }
                onSelected.accept(chosen.getAbsolutePath());
            }
        });

        panel.add(selectBtn, BorderLayout.CENTER);
        return panel;
    }


    //Creates a consistent slider with a dynamic value label and a safe clamp within the `[min, max]` range.
    static JPanel createSlider(String labelText, int min, int max, int initial,
                               Function<Integer, String> formatter, SliderListener listener) {
        int clampedInitial = Math.max(min, Math.min(max, initial));

        JPanel panel = new JPanel(new BorderLayout());
        JLabel label = new JLabel(labelText + ": " + formatter.apply(clampedInitial), JLabel.CENTER);
        JSlider slider = new JSlider(min, max, clampedInitial);

        slider.addChangeListener(e -> {
            int value = slider.getValue();
            label.setText(labelText + ": " + formatter.apply(value));
            listener.onValueChanged(value);
        });

        panel.add(label, BorderLayout.NORTH);
        panel.add(slider, BorderLayout.CENTER);
        return panel;
    }

    @FunctionalInterface
    interface SliderListener {
        void onValueChanged(int value);
    }
}