import javax.swing.*;
import java.awt.*;
import java.awt.event.*;
import java.util.ArrayList;
import javax.sound.midi.*;
import javax.sound.sampled.*;
import java.io.ByteArrayInputStream;

public class Game extends JPanel implements KeyListener {

    private final int WIDTH = 900;
    private final int HEIGHT = 600;

    private int playerX = 100;
    private int playerY = 390;

    private int level = 0;
    private int resources = 0;

    private boolean gameStarted = false;
    private boolean gameFinished = false;

    private final String[] areaNames = {
        "Damaged Meadow",
        "Silent Forest",
        "Polluted River",
        "Wasteland",
        "Planet's Heart"
    };

    private final String[] areaDescriptions = {
        "Restore the meadow and help the plants grow.",
        "Bring life back to the silent forest.",
        "Clean the river and protect its water.",
        "Heal the dry land and bring back nature.",
        "Restore the heart of the planet."
    };

    private ArrayList<Task> tasks = new ArrayList<>();

    private Sequencer musicSequencer;
    private Synthesizer musicSynthesizer;
    private boolean musicEnabled = true;

    private class Task {
        int x;
        int y;
        String name;
        String question;
        String[] choices;
        int correctAnswer;

        boolean answered = false;
        boolean completed = false;

        Task(int x, int y, String name, String question,
             String[] choices, int correctAnswer) {
            this.x = x;
            this.y = y;
            this.name = name;
            this.question = question;
            this.choices = choices;
            this.correctAnswer = correctAnswer;
        }
    }

    public Game() {
        setPreferredSize(new Dimension(WIDTH, HEIGHT));
        setBackground(Color.BLACK);
        setFocusable(true);
        addKeyListener(this);

        loadTasks();
        startMusic();
    }

    private void loadTasks() {
        tasks.clear();

        if (level == 0) {
            tasks.add(new Task(170, 370, "Wilted Flower",
                    "What do plants need to grow?",
                    new String[]{"Clean water", "Plastic", "Smoke"}, 0));

            tasks.add(new Task(310, 420, "Dry Soil",
                    "What helps keep soil healthy?",
                    new String[]{"Trash", "Compost", "Oil"}, 1));

            tasks.add(new Task(450, 360, "Broken Fence",
                    "Why should we protect plants?",
                    new String[]{"They clean the air", "They make trash", "They pollute water"}, 0));

            tasks.add(new Task(590, 420, "Dirty Pond",
                    "Which action helps keep water clean?",
                    new String[]{"Throwing trash", "Pouring oil", "Picking up litter"}, 2));

            tasks.add(new Task(730, 370, "Dead Tree",
                    "What should we do when planting trees?",
                    new String[]{"Water them", "Cover them with plastic", "Break their branches"}, 0));
        }

        else if (level == 1) {
            tasks.add(new Task(170, 370, "Damaged Tree",
                    "What do trees provide for people?",
                    new String[]{"Smoke", "Oxygen", "Plastic"}, 1));

            tasks.add(new Task(310, 420, "Forest Trash",
                    "What should you do with litter in the forest?",
                    new String[]{"Leave it there", "Hide it under leaves", "Put it in a proper bin"}, 2));

            tasks.add(new Task(450, 360, "Broken Branch",
                    "Which action protects forest animals?",
                    new String[]{"Destroy their homes", "Protect their habitat", "Make loud noises"}, 1));

            tasks.add(new Task(590, 420, "Dry Plant",
                    "What helps a forest stay healthy?",
                    new String[]{"Planting and protecting trees", "Cutting every tree", "Burning leaves"}, 0));

            tasks.add(new Task(730, 370, "Forest Stream",
                    "Why should we keep streams clean?",
                    new String[]{"Animals need clean water", "Trash makes water healthier", "Dirty water helps plants"}, 0));
        }

        else if (level == 2) {
            tasks.add(new Task(170, 370, "Plastic Bottle",
                    "Where should plastic bottles go?",
                    new String[]{"Into the river", "In a proper bin", "On the ground"}, 1));

            tasks.add(new Task(310, 420, "Oil Spill",
                    "What can oil pollution harm?",
                    new String[]{"Only rocks", "Only clouds", "Water animals"}, 2));

            tasks.add(new Task(450, 360, "Dirty Water",
                    "Which action saves water?",
                    new String[]{"Turning off the tap", "Leaving taps running", "Throwing trash into water"}, 0));

            tasks.add(new Task(590, 420, "River Trash",
                    "What should you do when you see litter?",
                    new String[]{"Kick it into the river", "Pick it up safely", "Push it under a rock"}, 1));

            tasks.add(new Task(730, 370, "Damaged Bridge",
                    "Why do rivers matter?",
                    new String[]{"They provide water for life", "They create plastic", "They need trash"}, 0));
        }

        else if (level == 3) {
            tasks.add(new Task(170, 370, "Cracked Ground",
                    "What can help dry land recover?",
                    new String[]{"More plastic", "Planting suitable plants", "Pouring oil"}, 1));

            tasks.add(new Task(310, 420, "Dead Shrub",
                    "What do plants need to survive?",
                    new String[]{"Smoke", "Plastic bags", "Water and sunlight"}, 2));

            tasks.add(new Task(450, 360, "Trash Pile",
                    "How can we reduce waste?",
                    new String[]{"Reuse and recycle", "Throw everything away", "Burn all waste"}, 0));

            tasks.add(new Task(590, 420, "Dry Well",
                    "Why should we save water?",
                    new String[]{"Water is unlimited", "Living things need water", "Water has no use"}, 1));

            tasks.add(new Task(730, 370, "Rocky Patch",
                    "Which action helps protect the land?",
                    new String[]{"Dumping chemicals", "Leaving trash", "Keeping the land clean"}, 2));
        }

        else {
            tasks.add(new Task(170, 370, "Cracked Crystal",
                    "What is one way to protect our planet?",
                    new String[]{"Reduce waste", "Make more pollution", "Waste clean water"}, 0));

            tasks.add(new Task(310, 420, "Dark Energy",
                    "Which energy source is renewable?",
                    new String[]{"Coal", "Solar energy", "Gasoline"}, 1));

            tasks.add(new Task(450, 360, "Broken Core",
                    "What happens when we care for nature?",
                    new String[]{"Pollution increases", "Animals lose homes", "The environment becomes healthier"}, 2));

            tasks.add(new Task(590, 420, "Lost Light",
                    "Which action saves electricity?",
                    new String[]{"Turn off unused lights", "Leave every light on", "Use more power than needed"}, 0));

            tasks.add(new Task(730, 370, "Planet's Heart",
                    "Who can help protect the planet?",
                    new String[]{"Only scientists", "Everyone", "Nobody"}, 1));
        }
    }

    @Override
    protected void paintComponent(Graphics g) {
        super.paintComponent(g);

        Graphics2D g2 = (Graphics2D) g.create();
        g2.setRenderingHint(RenderingHints.KEY_ANTIALIASING,
                RenderingHints.VALUE_ANTIALIAS_ON);

        if (!gameStarted) {
            drawStartScreen(g2);
        } else if (gameFinished) {
            drawEndingScreen(g2);
        } else {
            drawBackground(g2);
            drawScenery(g2);
            drawTasks(g2);
            drawPlayer(g2);
            drawInformation(g2);
        }

        g2.dispose();
    }

    private void drawStartScreen(Graphics2D g2) {
        g2.setPaint(new GradientPaint(
                0, 0, new Color(13, 35, 65),
                0, HEIGHT, new Color(39, 105, 111)));
        g2.fillRect(0, 0, WIDTH, HEIGHT);

        drawStars(g2);

        g2.setColor(new Color(80, 190, 180, 45));
        g2.fillOval(235, 100, 430, 430);

        g2.setColor(new Color(100, 210, 170));
        g2.fillOval(300, 165, 300, 300);

        g2.setColor(new Color(70, 155, 125));
        g2.fillOval(350, 205, 80, 55);
        g2.fillOval(450, 300, 100, 65);
        g2.fillOval(375, 350, 60, 45);

        g2.setColor(Color.WHITE);
        g2.setFont(new Font("SansSerif", Font.BOLD, 46));
        drawCenteredString(g2, "TINY PLANET RESCUE", 100);

        g2.setFont(new Font("SansSerif", Font.PLAIN, 20));
        drawCenteredString(g2, "Help Lumi restore a damaged planet", 145);

        g2.setFont(new Font("SansSerif", Font.BOLD, 22));
        drawCenteredString(g2, "Press ENTER to begin", 510);

        g2.setFont(new Font("SansSerif", Font.PLAIN, 15));
        drawCenteredString(g2, "Move with WASD or arrow keys  •  Press E to interact", 550);
    }

    private void drawBackground(Graphics2D g2) {
        Color skyTop;
        Color skyBottom;

        if (level == 0) {
            skyTop = new Color(160, 185, 194);
            skyBottom = new Color(235, 207, 157);
        } else if (level == 1) {
            skyTop = new Color(30, 51, 65);
            skyBottom = new Color(95, 126, 115);
        } else if (level == 2) {
            skyTop = new Color(100, 170, 190);
            skyBottom = new Color(210, 220, 190);
        } else if (level == 3) {
            skyTop = new Color(183, 116, 76);
            skyBottom = new Color(235, 185, 119);
        } else {
            skyTop = new Color(25, 24, 63);
            skyBottom = new Color(100, 63, 117);
        }

        g2.setPaint(new GradientPaint(0, 0, skyTop, 0, HEIGHT, skyBottom));
        g2.fillRect(0, 0, WIDTH, HEIGHT);

        if (level == 4) {
            drawStars(g2);
        } else {
            drawCloud(g2, 110, 85, 1.0);
            drawCloud(g2, 690, 105, 0.8);
        }

        drawSunOrCore(g2);

        g2.setColor(new Color(25, 45, 52, 75));
        g2.fillOval(-100, 205, 500, 180);
        g2.fillOval(250, 185, 450, 200);
        g2.fillOval(600, 210, 430, 180);

        g2.setColor(new Color(20, 35, 40, 65));
        g2.fillOval(-80, 260, 420, 150);
        g2.fillOval(320, 250, 420, 150);
        g2.fillOval(650, 265, 400, 150);

        Color groundTop;
        Color groundBottom;

        if (level == 0) {
            groundTop = new Color(100, 86, 62);
            groundBottom = new Color(55, 69, 49);
        } else if (level == 1) {
            groundTop = new Color(42, 68, 55);
            groundBottom = new Color(20, 43, 37);
        } else if (level == 2) {
            groundTop = new Color(70, 105, 85);
            groundBottom = new Color(36, 72, 67);
        } else if (level == 3) {
            groundTop = new Color(150, 102, 58);
            groundBottom = new Color(100, 65, 43);
        } else {
            groundTop = new Color(66, 53, 93);
            groundBottom = new Color(28, 29, 58);
        }

        g2.setPaint(new GradientPaint(0, 300, groundTop, 0, HEIGHT, groundBottom));
        g2.fillRect(0, 300, WIDTH, HEIGHT - 300);

        drawGroundTexture(g2);
    }

    private void drawSunOrCore(Graphics2D g2) {
        if (level == 4) {
            g2.setColor(new Color(255, 110, 180, 35));
            g2.fillOval(340, 70, 220, 220);

            g2.setColor(new Color(255, 155, 210, 90));
            g2.fillOval(375, 105, 150, 150);

            g2.setPaint(new GradientPaint(
                    390, 120, new Color(255, 225, 155),
                    510, 260, new Color(230, 80, 160)));
            g2.fillOval(395, 125, 110, 110);

            g2.setColor(new Color(255, 245, 210, 150));
            g2.fillOval(415, 145, 35, 35);
        } else {
            g2.setColor(new Color(255, 220, 145, 55));
            g2.fillOval(660, 35, 150, 150);

            g2.setColor(new Color(255, 226, 164));
            g2.fillOval(685, 60, 100, 100);
        }
    }

    private void drawCloud(Graphics2D g2, int x, int y, double scale) {
        g2.setColor(new Color(255, 255, 255, 65));

        int w = (int) (65 * scale);
        int h = (int) (32 * scale);

        g2.fillOval(x, y, w, h);
        g2.fillOval(x + w / 3, y - h / 2, w, h);
        g2.fillOval(x + w, y, w, h);
    }

    private void drawGroundTexture(Graphics2D g2) {
        int completed = getCompletedCount();

        if (level == 0) {
            g2.setColor(new Color(35, 35, 25, 70));
            for (int i = 0; i < 16; i++) {
                int x = (i * 67 + 22) % WIDTH;
                int y = 320 + (i * 29) % 250;
                g2.fillOval(x, y, 45, 12);
            }

            if (completed > 0) {
                g2.setColor(new Color(95, 165, 85));
                for (int i = 0; i < completed * 3; i++) {
                    int x = (i * 83 + 30) % WIDTH;
                    int y = 350 + (i * 37) % 210;
                    drawSmallPlant(g2, x, y, true);
                }
            }
        }

        else if (level == 1) {
            for (int i = 0; i < 7; i++) {
                int x = 40 + i * 130;
                drawTree(g2, x, 295, 0.7, completed > i / 2);
            }
        }

        else if (level == 2) {
            g2.setColor(new Color(80, 160, 185, 180));
            g2.fillOval(-30, 360, 960, 175);

            g2.setColor(new Color(185, 225, 220, 130));
            for (int i = 0; i < 12; i++) {
                int x = (i * 91 + 20) % WIDTH;
                int y = 390 + (i * 17) % 100;
                g2.drawLine(x, y, x + 35, y - 3);
            }

            if (completed > 1) {
                g2.setColor(new Color(60, 190, 180, 180));
                for (int i = 0; i < completed * 2; i++) {
                    int x = (i * 79 + 25) % WIDTH;
                    g2.fillOval(x, 430 + (i * 19) % 65, 24, 8);
                }
            }
        }

        else if (level == 3) {
            g2.setColor(new Color(75, 44, 31, 100));
            for (int i = 0; i < 12; i++) {
                int x = (i * 77 + 15) % WIDTH;
                int y = 330 + (i * 31) % 220;
                g2.drawLine(x, y, x + 25, y + 16);
                g2.drawLine(x + 25, y + 16, x + 45, y + 4);
            }

            if (completed > 0) {
                for (int i = 0; i < completed * 2; i++) {
                    int x = (i * 103 + 35) % WIDTH;
                    int y = 360 + (i * 29) % 190;
                    drawSmallPlant(g2, x, y, true);
                }
            }
        }

        else {
            g2.setColor(new Color(130, 95, 160, 100));
            for (int i = 0; i < 10; i++) {
                int x = (i * 95 + 20) % WIDTH;
                int y = 330 + (i * 27) % 210;
                g2.fillOval(x, y, 35, 14);
            }

            g2.setColor(new Color(255, 150, 220, 100));
            for (int i = 0; i < completed * 2; i++) {
                int x = (i * 117 + 40) % WIDTH;
                int y = 350 + (i * 43) % 190;
                g2.fillOval(x, y, 7, 7);
            }
        }
    }

    private void drawScenery(Graphics2D g2) {
        if (level == 0) {
            drawTree(g2, 60, 300, 0.9, getCompletedCount() >= 4);
            drawTree(g2, 825, 300, 0.8, getCompletedCount() >= 5);
        } else if (level == 1) {
            drawTree(g2, 80, 280, 1.2, getCompletedCount() >= 2);
            drawTree(g2, 820, 280, 1.15, getCompletedCount() >= 4);
        } else if (level == 2) {
            drawReeds(g2, 60, 390);
            drawReeds(g2, 830, 390);
            drawRock(g2, 80, 470);
            drawRock(g2, 790, 470);
        } else if (level == 3) {
            drawRock(g2, 90, 430);
            drawRock(g2, 800, 445);
            drawDeadBush(g2, 70, 365);
            drawDeadBush(g2, 830, 365);
        } else {
            drawCrystal(g2, 90, 410, getCompletedCount() >= 2);
            drawCrystal(g2, 800, 420, getCompletedCount() >= 4);
        }
    }

    private void drawTree(Graphics2D g2, int x, int y, double scale, boolean healthy) {
        int trunkW = (int) (30 * scale);
        int trunkH = (int) (125 * scale);

        g2.setColor(new Color(55, 39, 30));
        g2.fillRoundRect(x, y, trunkW, trunkH, 12, 12);

        g2.setColor(new Color(95, 65, 42));
        g2.drawLine(x + trunkW / 2, y + 20, x - 15, y + 60);
        g2.drawLine(x + trunkW / 2, y + 40, x + trunkW + 20, y + 75);

        if (healthy) {
            g2.setColor(new Color(62, 135, 78));
            g2.fillOval(x - 35, y - 45, 75, 70);
            g2.fillOval(x - 15, y - 80, 80, 75);
            g2.fillOval(x + 15, y - 45, 70, 65);

            g2.setColor(new Color(105, 180, 95));
            g2.fillOval(x - 10, y - 65, 40, 35);
        } else {
            g2.setColor(new Color(73, 77, 57));
            g2.fillOval(x - 35, y - 45, 75, 70);
            g2.fillOval(x - 15, y - 80, 80, 75);
            g2.fillOval(x + 15, y - 45, 70, 65);

            g2.setColor(new Color(135, 125, 85));
            g2.drawLine(x - 15, y - 35, x - 28, y - 15);
            g2.drawLine(x + 35, y - 20, x + 48, y - 5);
        }
    }

    private void drawSmallPlant(Graphics2D g2, int x, int y, boolean healthy) {
        g2.setColor(new Color(52, 82, 47));
        g2.drawLine(x, y, x, y - 18);

        if (healthy) {
            g2.setColor(new Color(105, 185, 95));
            g2.fillOval(x - 12, y - 17, 15, 9);
            g2.fillOval(x + 1, y - 22, 15, 9);
        } else {
            g2.setColor(new Color(125, 105, 60));
            g2.drawLine(x, y - 10, x - 10, y - 18);
            g2.drawLine(x, y - 12, x + 10, y - 15);
        }
    }

    private void drawReeds(Graphics2D g2, int x, int y) {
        g2.setColor(new Color(55, 105, 70));
        for (int i = 0; i < 5; i++) {
            int xPos = x + i * 12;
            g2.drawLine(xPos, y, xPos - 3, y - 35 - (i % 2) * 12);
            g2.drawLine(xPos, y, xPos + 8, y - 25);
        }
    }

    private void drawRock(Graphics2D g2, int x, int y) {
        g2.setColor(new Color(72, 77, 78));
        int[] xs = {x, x + 18, x + 45, x + 58, x + 12};
        int[] ys = {y, y - 28, y - 20, y, y + 9};
        g2.fillPolygon(xs, ys, 5);

        g2.setColor(new Color(130, 137, 135));
        g2.drawLine(x + 12, y - 1, x + 20, y - 22);
    }

    private void drawDeadBush(Graphics2D g2, int x, int y) {
        g2.setColor(new Color(90, 65, 45));
        g2.drawLine(x, y, x - 18, y - 30);
        g2.drawLine(x, y, x + 20, y - 35);
        g2.drawLine(x, y, x + 2, y - 43);
        g2.drawLine(x - 8, y - 18, x - 25, y - 25);
    }

    private void drawCrystal(Graphics2D g2, int x, int y, boolean bright) {
        Color crystalColor = bright
                ? new Color(105, 235, 220)
                : new Color(95, 90, 135);

        g2.setColor(new Color(crystalColor.getRed(), crystalColor.getGreen(),
                crystalColor.getBlue(), 70));
        g2.fillOval(x - 12, y - 65, 65, 75);

        g2.setColor(crystalColor);
        int[] xs = {x, x + 18, x + 30, x + 18, x + 4};
        int[] ys = {y, y - 50, y - 15, y + 5, y - 18};
        g2.fillPolygon(xs, ys, 5);

        g2.setColor(Color.WHITE);
        g2.drawLine(x + 18, y - 40, x + 18, y - 5);
    }

    private void drawTasks(Graphics2D g2) {
        for (Task task : tasks) {
            if (task.completed) {
                g2.setColor(new Color(75, 220, 140, 65));
                g2.fillOval(task.x - 28, task.y - 28, 56, 56);

                g2.setColor(new Color(55, 190, 115));
                g2.fillOval(task.x - 17, task.y - 17, 34, 34);

                g2.setColor(Color.WHITE);
                g2.setStroke(new BasicStroke(4));
                g2.drawLine(task.x - 8, task.y, task.x - 1, task.y + 7);
                g2.drawLine(task.x - 1, task.y + 7, task.x + 10, task.y - 8);
                g2.setStroke(new BasicStroke(1));
            } else {
                g2.setColor(new Color(20, 25, 30, 70));
                g2.fillOval(task.x - 23, task.y - 15, 46, 35);

                g2.setColor(new Color(245, 190, 95));
                g2.fillOval(task.x - 17, task.y - 23, 34, 34);

                g2.setColor(new Color(255, 238, 185));
                g2.fillOval(task.x - 9, task.y - 15, 10, 10);

                g2.setColor(new Color(105, 70, 35));
                g2.drawOval(task.x - 17, task.y - 23, 34, 34);
            }

            g2.setFont(new Font("SansSerif", Font.BOLD, 12));
            g2.setColor(Color.WHITE);
            g2.drawString(task.name, task.x - 38, task.y + 37);
        }
    }

    private void drawPlayer(Graphics2D g2) {
        // Shadow
        g2.setColor(new Color(0, 0, 0, 75));
        g2.fillOval(playerX - 19, playerY + 24, 42, 13);

        // Backpack
        g2.setColor(new Color(70, 100, 110));
        g2.fillRoundRect(playerX - 20, playerY - 14, 13, 28, 7, 7);

        // Body
        g2.setPaint(new GradientPaint(
                playerX - 15, playerY - 10, new Color(115, 230, 215),
                playerX + 15, playerY + 25, new Color(35, 135, 155)));
        g2.fillRoundRect(playerX - 15, playerY - 12, 30, 38, 14, 14);

        // Head
        g2.setPaint(new GradientPaint(
                playerX - 12, playerY - 31, new Color(255, 225, 185),
                playerX + 12, playerY - 5, new Color(220, 160, 120)));
        g2.fillOval(playerX - 13, playerY - 32, 26, 27);

        
        g2.setColor(new Color(65, 45, 40));
        g2.fillArc(playerX - 14, playerY - 35, 28, 22, 0, 180);

        
        g2.setColor(new Color(45, 55, 65));
        g2.fillOval(playerX - 6, playerY - 21, 3, 4);
        g2.fillOval(playerX + 4, playerY - 21, 3, 4);

        g2.setColor(new Color(150, 80, 75));
        g2.drawArc(playerX - 4, playerY - 17, 8, 5, 200, 140);

        
        g2.setColor(new Color(225, 165, 125));
        g2.drawLine(playerX - 12, playerY + 1, playerX - 21, playerY + 14);
        g2.drawLine(playerX + 12, playerY + 1, playerX + 21, playerY + 14);

        g2.setColor(new Color(45, 65, 85));
        g2.drawLine(playerX - 7, playerY + 23, playerX - 11, playerY + 34);
        g2.drawLine(playerX + 7, playerY + 23, playerX + 11, playerY + 34);

        
        g2.setColor(new Color(130, 255, 230, 45));
        g2.fillOval(playerX - 25, playerY - 38, 50, 75);
    }

    private void drawInformation(Graphics2D g2) {
        g2.setColor(new Color(10, 20, 28, 190));
        g2.fillRoundRect(20, 18, 410, 105, 22, 22);

        g2.setColor(new Color(130, 230, 205));
        g2.setStroke(new BasicStroke(2));
        g2.drawRoundRect(20, 18, 410, 105, 22, 22);
        g2.setStroke(new BasicStroke(1));

        g2.setColor(Color.WHITE);
        g2.setFont(new Font("SansSerif", Font.BOLD, 21));
        g2.drawString(areaNames[level], 38, 49);

        g2.setFont(new Font("SansSerif", Font.PLAIN, 14));
        g2.drawString(areaDescriptions[level], 38, 73);

        g2.setFont(new Font("SansSerif", Font.BOLD, 14));
        g2.drawString("Tasks: " + getCompletedCount() + " / 5", 38, 101);
        g2.drawString("Resources: " + resources, 180, 101);

        g2.setColor(new Color(255, 255, 255, 60));
        g2.fillRoundRect(460, 24, 420, 42, 18, 18);

        g2.setColor(Color.WHITE);
        g2.setFont(new Font("SansSerif", Font.PLAIN, 14));
        g2.drawString("WASD / Arrow Keys: Move     E: Interact     ENTER: Continue",
                475, 50);

        Task nearest = getNearestTask();

        if (nearest != null && distance(playerX, playerY, nearest.x, nearest.y) < 75) {
            g2.setColor(new Color(10, 20, 28, 190));
            g2.fillRoundRect(300, 520, 300, 45, 18, 18);

            g2.setColor(Color.WHITE);
            g2.setFont(new Font("SansSerif", Font.BOLD, 16));

            if (nearest.completed) {
                drawCenteredString(g2, "This area is already restored!", 548);
            } else if (nearest.answered) {
                drawCenteredString(g2, "Press E to use a resource and clean it", 548);
            } else {
                drawCenteredString(g2, "Press E to help: " + nearest.name, 548);
            }
        }
    }

    private void drawEndingScreen(Graphics2D g2) {
        g2.setPaint(new GradientPaint(
                0, 0, new Color(20, 65, 85),
                0, HEIGHT, new Color(70, 155, 130)));
        g2.fillRect(0, 0, WIDTH, HEIGHT);

        g2.setColor(new Color(255, 240, 180, 50));
        g2.fillOval(320, 20, 260, 260);

        g2.setColor(new Color(115, 220, 155));
        g2.fillOval(350, 50, 200, 200);

        g2.setColor(new Color(60, 165, 110));
        g2.fillOval(385, 95, 75, 45);
        g2.fillOval(435, 145, 70, 45);
        g2.fillOval(385, 175, 55, 35);

        g2.setColor(Color.WHITE);
        g2.setFont(new Font("SansSerif", Font.BOLD, 34));
        drawCenteredString(g2, "THE PLANET IS HEALED!", 295);

        g2.setFont(new Font("SansSerif", Font.PLAIN, 17));
        drawCenteredString(g2, "Lumi restored every area. Thank you for helping!", 330);

        g2.setFont(new Font("SansSerif", Font.BOLD, 16));
        drawCenteredString(g2, "Before and After", 365);

        int startX = 75;
        int cardY = 385;
        int cardW = 145;
        int gap = 25;

        for (int i = 0; i < 5; i++) {
            int x = startX + i * (cardW + gap);

            g2.setColor(new Color(10, 35, 40, 180));
            g2.fillRoundRect(x, cardY, cardW, 125, 15, 15);

            g2.setColor(new Color(210, 240, 220));
            g2.drawRoundRect(x, cardY, cardW, 125, 15, 15);

          
            g2.setColor(new Color(95, 85, 75));
            g2.fillRoundRect(x + 10, cardY + 10, 55, 55, 8, 8);
            g2.setColor(new Color(115, 105, 90));
            g2.fillOval(x + 20, cardY + 23, 24, 16);
            g2.setColor(new Color(60, 55, 50));
            g2.drawLine(x + 20, cardY + 53, x + 50, cardY + 17);

          
            g2.setColor(new Color(80, 170, 125));
            g2.fillRoundRect(x + 80, cardY + 10, 55, 55, 8, 8);
            g2.setColor(new Color(150, 220, 130));
            g2.fillOval(x + 90, cardY + 18, 25, 25);
            g2.setColor(new Color(225, 245, 170));
            g2.fillOval(x + 105, cardY + 35, 15, 15);

            g2.setColor(Color.WHITE);
            g2.setFont(new Font("SansSerif", Font.BOLD, 10));
            g2.drawString("BEFORE", x + 17, cardY + 78);
            g2.drawString("AFTER", x + 92, cardY + 78);

            g2.setFont(new Font("SansSerif", Font.PLAIN, 11));
            drawCenteredString(g2, areaNames[i], cardY + 103, x + cardW / 2);
        }

        g2.setFont(new Font("SansSerif", Font.BOLD, 18));
        drawCenteredString(g2, "Press ENTER to play again", 550);
    }

    private void drawStars(Graphics2D g2) {
        g2.setColor(new Color(255, 255, 220, 170));

        for (int i = 0; i < 45; i++) {
            int x = (i * 173 + 37) % WIDTH;
            int y = (i * 97 + 15) % 260;
            int size = (i % 3) + 1;
            g2.fillOval(x, y, size, size);
        }
    }

    private int getCompletedCount() {
        int count = 0;

        for (Task task : tasks) {
            if (task.completed) {
                count++;
            }
        }

        return count;
    }

    private Task getNearestTask() {
        Task nearest = null;
        double shortestDistance = Double.MAX_VALUE;

        for (Task task : tasks) {
            double currentDistance = distance(playerX, playerY, task.x, task.y);

            if (currentDistance < shortestDistance) {
                shortestDistance = currentDistance;
                nearest = task;
            }
        }

        return nearest;
    }

    private double distance(int x1, int y1, int x2, int y2) {
        int dx = x1 - x2;
        int dy = y1 - y2;

        return Math.sqrt(dx * dx + dy * dy);
    }

    private void interact() {
        Task nearest = getNearestTask();

        if (nearest == null) {
            return;
        }

        if (distance(playerX, playerY, nearest.x, nearest.y) > 75) {
            return;
        }

        if (nearest.completed) {
            JOptionPane.showMessageDialog(this,
                    "This task is already completed!");
            return;
        }

        if (!nearest.answered) {
            int answer = JOptionPane.showOptionDialog(
                    this,
                    nearest.question,
                    nearest.name,
                    JOptionPane.DEFAULT_OPTION,
                    JOptionPane.QUESTION_MESSAGE,
                    null,
                    nearest.choices,
                    nearest.choices[0]
            );

            if (answer == -1) {
                return;
            }

            if (answer == nearest.correctAnswer) {
                playSoundEffect(true);
                nearest.answered = true;
                resources++;

                JOptionPane.showMessageDialog(this,
                        "Correct! You earned 1 resource.\nPress E again to clean this area.");
            } else {
                playSoundEffect(false);
                JOptionPane.showMessageDialog(this,
                        "Not quite! Try again.");
            }
        } else {
            if (resources > 0) {
                resources--;
                nearest.completed = true;

                JOptionPane.showMessageDialog(this,
                        "Great job! You restored " + nearest.name + ".");

                if (getCompletedCount() == 5) {
                    JOptionPane.showMessageDialog(this,
                            "Area restored!\nPress ENTER to continue.");
                }
            } else {
                JOptionPane.showMessageDialog(this,
                        "You need a resource first.\nAnswer another task to earn one.");
            }
        }

        requestFocusInWindow();
        repaint();
    }

    private void movePlayer(int dx, int dy) {
        playerX += dx;
        playerY += dy;

        if (playerX < 35) {
            playerX = 35;
        }

        if (playerX > WIDTH - 35) {
            playerX = WIDTH - 35;
        }

        if (playerY < 165) {
            playerY = 165;
        }

        if (playerY > HEIGHT - 70) {
            playerY = HEIGHT - 70;
        }

        repaint();
    }

    private void nextLevel() {
        if (getCompletedCount() == 5) {
            if (level < 4) {
                level++;
                playerX = 100;
                playerY = 390;
                loadTasks();
            } else {
                gameFinished = true;
            }
        } else {
            JOptionPane.showMessageDialog(this,
                    "Complete all 5 tasks before moving to the next area.");
        }

        repaint();
    }

    private void restartGame() {
        level = 0;
        resources = 0;
        playerX = 100;
        playerY = 390;
        gameFinished = false;
        gameStarted = true;
        loadTasks();
        repaint();
    }

    private void drawCenteredString(Graphics2D g2, String text, int y) {
        FontMetrics fm = g2.getFontMetrics();
        int x = (WIDTH - fm.stringWidth(text)) / 2;
        g2.drawString(text, x, y);
    }

    private void drawCenteredString(Graphics2D g2, String text, int y, int centerX) {
        FontMetrics fm = g2.getFontMetrics();
        int x = centerX - fm.stringWidth(text) / 2;
        g2.drawString(text, x, y);
    }

    @Override
    public void keyPressed(KeyEvent e) {
        int key = e.getKeyCode();

        if (key == KeyEvent.VK_M) {
            toggleMusic();
            return;
        }

        if (!gameStarted) {
            if (key == KeyEvent.VK_ENTER) {
                gameStarted = true;
                requestFocusInWindow();
                repaint();
            }
            return;
        }

        if (gameFinished) {
            if (key == KeyEvent.VK_ENTER) {
                restartGame();
            }
            return;
        }

        if (key == KeyEvent.VK_UP || key == KeyEvent.VK_W) {
            movePlayer(0, -12);
        } else if (key == KeyEvent.VK_DOWN || key == KeyEvent.VK_S) {
            movePlayer(0, 12);
        } else if (key == KeyEvent.VK_LEFT || key == KeyEvent.VK_A) {
            movePlayer(-12, 0);
        } else if (key == KeyEvent.VK_RIGHT || key == KeyEvent.VK_D) {
            movePlayer(12, 0);
        } else if (key == KeyEvent.VK_E) {
            interact();
        } else if (key == KeyEvent.VK_ENTER) {
            nextLevel();
        }
    }

    @Override
    public void keyReleased(KeyEvent e) {
    }

    @Override
    public void keyTyped(KeyEvent e) {
    }


    private void startMusic() {
        try {
            musicSynthesizer = MidiSystem.getSynthesizer();
            musicSynthesizer.open();

            // Separate instruments are reserved for answer sound effects.
            musicSynthesizer.getChannels()[3].programChange(10);
            musicSynthesizer.getChannels()[4].programChange(80);

            musicSequencer = MidiSystem.getSequencer(false);
            musicSequencer.open();
            musicSequencer.getTransmitter().setReceiver(musicSynthesizer.getReceiver());

            Sequence sequence = new Sequence(Sequence.PPQ, 24);
            Track track = sequence.createTrack();

            int beat = 24;
            int bar = beat * 4;

           
            addProgramChange(track, 0, 81);
            addProgramChange(track, 1, 38);
            addProgramChange(track, 2, 88);


            addController(track, 0, 7, 105);
            addController(track, 1, 7, 115);
            addController(track, 2, 7, 75);

            
            int[][] chords = {
                {60, 64, 67},
                {55, 59, 62},
                {57, 60, 64},
                {53, 57, 60}
            };

            int[] bassRoots = {36, 31, 33, 29};

            for (int measure = 0; measure < 4; measure++) {
                int start = measure * bar;

               
                for (int b = 0; b < 4; b++) {
                    addNote(track, 9, 36, 115, start + b * beat, 8);
                    addNote(track, 9, 42, 75, start + b * beat, 5);
                    addNote(track, 9, 42, 65, start + b * beat + 12, 5);
                }

               
                addNote(track, 9, 38, 110, start + beat, 8);
                addNote(track, 9, 38, 110, start + beat * 3, 8);

               
                addNote(track, 9, 46, 85, start + beat * 3 + 12, 8);

                
                for (int b = 0; b < 4; b++) {
                    addNote(track, 1, bassRoots[measure], 105,
                            start + b * beat, 16);
                    addNote(track, 1, bassRoots[measure] + 12, 85,
                            start + b * beat + 12, 8);
                }

               
                for (int note : chords[measure]) {
                    addNote(track, 2, note, 65, start, 34);
                    addNote(track, 2, note, 65, start + beat * 2, 34);
                }
            }

            
            int[][] melody = {
                {72, 76, 79, 76, 84, 79, 76, 74},
                {71, 74, 79, 74, 83, 79, 74, 71},
                {72, 76, 81, 76, 84, 81, 79, 76},
                {69, 72, 77, 72, 81, 77, 76, 72}
            };

            for (int measure = 0; measure < 4; measure++) {
                int start = measure * bar;

                for (int i = 0; i < melody[measure].length; i++) {
                    int note = melody[measure][i];
                    int tick = start + i * 12;
                    int velocity = (i % 2 == 0) ? 105 : 88;
                    addNote(track, 0, note, velocity, tick, 10);
                }
            }

            
            MetaMessage end = new MetaMessage();
            end.setMessage(0x2F, new byte[0], 0);
            track.add(new MidiEvent(end, bar * 4));

            musicSequencer.setSequence(sequence);
            musicSequencer.setTempoInBPM(132);
            musicSequencer.setLoopStartPoint(0);
            musicSequencer.setLoopEndPoint(bar * 4);
            musicSequencer.setLoopCount(Sequencer.LOOP_CONTINUOUSLY);
            musicSequencer.start();

        } catch (Exception ex) {
            System.out.println("Music could not start: " + ex.getMessage());
            musicEnabled = false;
        }
    }

    private void playSoundEffect(boolean correct) {
    
        Thread soundThread = new Thread(() -> {
            try {
                final float sampleRate = 44100f;
                final int duration = correct ? 550 : 420;
                int totalSamples = (int) (sampleRate * duration / 1000);
                byte[] audioData = new byte[totalSamples * 2];

                for (int i = 0; i < totalSamples; i++) {
                    double time = i / sampleRate;
                    double seconds = duration / 1000.0;
                    double value;

                    if (correct) {
                        // A clear, bright two-note "ting!" sound.
                        double firstEnvelope = Math.exp(-time * 7.0);
                        double secondTime = time - 0.12;
                        double secondEnvelope = secondTime >= 0
                                ? Math.exp(-secondTime * 6.0) : 0;

                        value = Math.sin(2 * Math.PI * 1046.5 * time) * firstEnvelope;
                        value += 0.75 * Math.sin(2 * Math.PI * 1568.0 * secondTime)
                                * secondEnvelope;
                        value += 0.25 * Math.sin(2 * Math.PI * 2093.0 * time)
                                * firstEnvelope;
                    } else {
                        // A short, rough, descending buzzer sound.
                        double progress = time / seconds;
                        double frequency = 190 - (progress * 65);
                        double wave = Math.sin(2 * Math.PI * frequency * time);
                        double squareWave = wave >= 0 ? 1.0 : -1.0;
                        double envelope = Math.min(1.0, time * 35)
                                * Math.max(0.0, 1.0 - progress * 0.65);
                        value = (0.75 * squareWave
                                + 0.25 * Math.sin(2 * Math.PI * frequency * 2 * time))
                                * envelope;
                    }

                    int sample = (int) (Math.max(-1.0, Math.min(1.0, value)) * 14000);
                    audioData[i * 2] = (byte) (sample & 0xFF);
                    audioData[i * 2 + 1] = (byte) ((sample >> 8) & 0xFF);
                }

                AudioFormat format = new AudioFormat(sampleRate, 16, 1, true, false);
                try (AudioInputStream audioStream = new AudioInputStream(
                        new ByteArrayInputStream(audioData), format, totalSamples)) {
                    Clip clip = AudioSystem.getClip();
                    clip.open(audioStream);
                    clip.addLineListener(event -> {
                        if (event.getType() == LineEvent.Type.STOP) {
                            clip.close();
                        }
                    });
                    clip.start();
                }
            } catch (Exception ex) {
                System.out.println("Sound effect could not play: " + ex.getMessage());
            }
        });

        soundThread.setDaemon(true);
        soundThread.start();
    }

    private void toggleMusic() {
        if (musicSequencer == null) {
            startMusic();
            return;
        }

        if (musicSequencer.isRunning()) {
            musicSequencer.stop();
            musicEnabled = false;
        } else {
            musicSequencer.start();
            musicEnabled = true;
        }
    }

    private void addProgramChange(Track track, int channel, int instrument)
            throws InvalidMidiDataException {
        ShortMessage message = new ShortMessage();
        message.setMessage(ShortMessage.PROGRAM_CHANGE, channel, instrument, 0);
        track.add(new MidiEvent(message, 0));
    }

    private void addController(Track track, int channel, int controller, int value)
            throws InvalidMidiDataException {
        ShortMessage message = new ShortMessage();
        message.setMessage(ShortMessage.CONTROL_CHANGE, channel, controller, value);
        track.add(new MidiEvent(message, 0));
    }

    private void addNote(Track track, int channel, int note, int velocity,
                         int start, int duration) throws InvalidMidiDataException {
        ShortMessage noteOn = new ShortMessage();
        noteOn.setMessage(ShortMessage.NOTE_ON, channel, note, velocity);
        track.add(new MidiEvent(noteOn, start));

        ShortMessage noteOff = new ShortMessage();
        noteOff.setMessage(ShortMessage.NOTE_OFF, channel, note, 0);
        track.add(new MidiEvent(noteOff, start + duration));
    }

    public static void main(String[] args) {
        JFrame frame = new JFrame("Tiny Planet Rescue");
        Game game = new Game();

        frame.add(game);
        frame.pack();
        frame.setDefaultCloseOperation(JFrame.EXIT_ON_CLOSE);
        frame.setLocationRelativeTo(null);
        frame.setResizable(false);
        frame.setVisible(true);

        game.requestFocusInWindow();
    }
}