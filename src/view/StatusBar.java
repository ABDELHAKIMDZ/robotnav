package view;

import javax.swing.JPanel;
import javax.swing.JLabel;
import javax.swing.BorderFactory;
import java.awt.FlowLayout;
import java.awt.Color;
import java.awt.Font;

public class StatusBar extends JPanel {
    
    private JLabel statusLabel;
    private JLabel pathLabel;
    private JLabel algoLabel;
    private JLabel chronoLabel;
    private JLabel obsLabel;
    private JLabel strLabel;
    private JLabel disLabel;

    public StatusBar() {
        this.setLayout(new FlowLayout(FlowLayout.LEFT, 15, 5));
        this.setBackground(new Color(245, 245, 245));
        this.setBorder(BorderFactory.createMatteBorder(0, 0, 1, 0, Color.GRAY));

        Font f = new Font("SansSerif", Font.PLAIN, 12);

        statusLabel = new JLabel("Status: Ready");
        pathLabel = new JLabel("Path: -");
        algoLabel = new JLabel("Algorithm: A*");
        chronoLabel = new JLabel("Time: 0.00 s");
        obsLabel = new JLabel("Obstacles: 0");
        strLabel  = new JLabel("robot position : (x,y)");
        disLabel  = new JLabel("destination position : (x,y)");
        statusLabel.setFont(f); pathLabel.setFont(f); algoLabel.setFont(f);
        chronoLabel.setFont(f); obsLabel.setFont(f);strLabel.setFont(f);disLabel.setFont(f);

        this.add(statusLabel);
        this.add(createSeparator());
        this.add(pathLabel);
        this.add(createSeparator());
        this.add(algoLabel);
        this.add(createSeparator());
        this.add(chronoLabel); // This is the LIVE stopwatch
        this.add(createSeparator());
        this.add(obsLabel);
         this.add(createSeparator());
        this.add(strLabel); 
        this.add(createSeparator());
        this.add(disLabel);
    }

    private JLabel createSeparator() {
        JLabel sep = new JLabel("|");
        sep.setForeground(Color.LIGHT_GRAY);
        return sep;
    }

    public void setStatus(String text) { statusLabel.setText("Status: " + text); }
    
    public void setPath(int length) {
        pathLabel.setText(length <= 0 ? "Path: NO PATH" : "Path: " + length + " cells");
        pathLabel.setForeground(length <= 0 ? Color.RED : Color.BLACK);
    }
    
    public void setAlgorithm(String algo) { algoLabel.setText("Algorithm: " + algo); }
    
    public void setChronoTime(double seconds) { chronoLabel.setText(String.format("Time: %.2f s", seconds)); }
    
    public void setObstacles(int count) { obsLabel.setText("Obstacles: " + count); }
  
public void setRobotPos(int x, int y) {
    strLabel.setText("robot position : (" + x + "," + y + ")");
}

public void setGoalPos(int x, int y) {
    disLabel.setText("destination position : (" + x + "," + y + ")");
}
     
}