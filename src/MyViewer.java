import java.awt.*;
import java.awt.event.*;
import java.io.IOException;
import java.util.function.IntConsumer;

public
    class MyViewer
    extends Frame implements IntConsumer {

    public static void main(String[] args) {
        new MyViewer();
    }

    private int[] circles;
    private int circlesCount;

    private Panel drawPanel;
	
    public MyViewer() {
        this.circles = new int[1000];
        this.circlesCount = 0;

        drawPanel = new Panel() {
            public void paint(Graphics g) {
                for (int i = 0; i < circlesCount; i++) {
                    int[] decoded = PositionAndColor.decode(
                            MyViewer.this.circles[i]
                    );
                    g.setColor(PositionAndColor.byteToColor(decoded[2]));
                    g.fillOval(decoded[0] - 5, decoded[1] - 5, 10, 10);
                }
            }
        };

        this.setLayout(new BorderLayout());
        this.add(drawPanel, BorderLayout.CENTER);

        this.setSize(500, 500);
        this.setVisible(true);

        this.addWindowListener(
            new WindowAdapter() {
                @Override
                public void windowClosing(WindowEvent e) {
                    System.exit(0);
                }
            }
        );

//TODO 2:

        try {
            SocketReceiver socketReceiver = new SocketReceiver("localhost", 36160, this);
        } catch (IOException e) {
            e.printStackTrace();
        }
    }

//TODO 1:

    @Override
    public void accept(int value) {
        circles[circlesCount++] = value;
        drawPanel.repaint();
    }
}
