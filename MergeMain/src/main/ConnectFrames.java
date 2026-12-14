//ONLY RUN THIS, DONT RUN ON OTHER FILES
//this is the main run, this is using a card layout for a smooth transition animation navigation

package main;

import java.awt.CardLayout;
import java.awt.Graphics;
import java.awt.Graphics2D;
import java.awt.AlphaComposite;
import java.awt.Dimension;
import java.awt.image.BufferedImage;
import javax.swing.JFrame;
import javax.swing.JPanel;
import javax.swing.Timer;

public class ConnectFrames extends JFrame{

    private static ConnectFrames mainFrame;

    private CardLayout cardLayout;
    private FadePanel cardPanel;

    private Login login;
    private Dashboard dashboard;
    private FoodManagement food;
    private RiderFrame rider;
    private CDOFrame cdo;
    private DeliveryRecords records;

    public ConnectFrames(){

        mainFrame = this;

        setTitle("Titikman Restaurant Delivery Tracker");
        setSize(1366, 768);
        setLocationRelativeTo(null);
        setResizable(false);
        setDefaultCloseOperation(JFrame.EXIT_ON_CLOSE);

        cardLayout = new CardLayout();
        cardPanel = new FadePanel(cardLayout);

        login = new Login();
        dashboard = new Dashboard();
        food = new FoodManagement();
        rider = new RiderFrame();
        cdo = new CDOFrame();
        records = new DeliveryRecords();

        cardPanel.add(login.getContentPane(), "Login");
        cardPanel.add(dashboard.getContentPane(), "Dashboard");
        cardPanel.add(food.getContentPane(), "Food");
        cardPanel.add(rider.getContentPane(), "Rider");
        cardPanel.add(cdo.getContentPane(), "CDO");
        cardPanel.add(records.getContentPane(), "Records");

        add(cardPanel);
        cardLayout.show(cardPanel, "Login");
    }

    public static void showPage(String pageName){

        if (mainFrame == null) {
            System.out.println("ERROR: ConnectFrames is not running!");
            return;
        }

        if (!pageName.equals("Login")
                && !pageName.equals("Dashboard")
                && !pageName.equals("Food")
                && !pageName.equals("Rider")
                && !pageName.equals("CDO")
                && !pageName.equals("Records")) {

            System.out.println("ERROR: Page not found: " + pageName);
            return;
        }

        mainFrame.cardPanel.showWithFade(pageName);
    }

    public static void main(String[] args){
        java.awt.EventQueue.invokeLater(() -> {
            new ConnectFrames().setVisible(true);
        });
    }

    private class FadePanel extends JPanel{
        private CardLayout layout;
        private BufferedImage previousPage;
        private float fadeValue = 1.0f;
        private Timer fadeTimer;

        public FadePanel(CardLayout layout){
            this.layout = layout;
            setLayout(layout);
            setPreferredSize(new Dimension(1366, 768));
        }

        public void showWithFade(String pageName){
            previousPage = new BufferedImage( getWidth(), getHeight(), BufferedImage.TYPE_INT_ARGB);
            Graphics2D imageGraphics = previousPage.createGraphics();
            printAll(imageGraphics);
            imageGraphics.dispose();
            layout.show(this, pageName);
            fadeValue = 1.0f;

            if (fadeTimer != null && fadeTimer.isRunning()){
                fadeTimer.stop();
            }

            fadeTimer = new Timer(15, e -> {
                fadeValue -= 0.08f;

                if (fadeValue <= 0.0f) {
                    fadeValue = 0.0f;
                    previousPage = null;
                    fadeTimer.stop();
                }

                repaint();
            });

            fadeTimer.start();
        }

        @Override
        protected void paintChildren(Graphics g){
            super.paintChildren(g);

            if (previousPage != null && fadeValue > 0.0f){
                Graphics2D g2 = (Graphics2D) g.create();
                g2.setComposite(AlphaComposite.getInstance(AlphaComposite.SRC_OVER,fadeValue));

                g2.drawImage(previousPage, 0, 0, getWidth(), getHeight(), this);
                g2.dispose();
            }
        }
    }
}