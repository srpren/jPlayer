import java.awt.image.BufferedImage;
import javax.swing.filechooser.*;
import javax.sound.sampled.*;
import java.io.IOException;
import java.nio.file.Files;
import java.io.FileWriter;
import java.util.Scanner;
import java.awt.event.*;
import javax.imageio.*;
import javax.swing.*;
import java.io.IOException;
import java.nio.file.Files;
import java.nio.file.Path;
import java.nio.file.StandardCopyOption;
import java.io.File;
import java.awt.*; 
import javax.sound.sampled.AudioInputStream;
import javax.sound.sampled.AudioSystem;
import javax.sound.sampled.Clip;
import javax.sound.sampled.LineUnavailableException;
import javax.sound.sampled.UnsupportedAudioFileException;

public class GUI implements ItemListener, ActionListener, MouseListener, MouseWheelListener {
   private static BufferedImage playReg, playHover, pauseReg, pauseHover, skipReg, skipHover, backReg, backHover, editReg, shuffleReg, shuffleHover, addReg, addHover, playlistReg, playlistHover;
   private static boolean isPlaying, newUser, remember, picturesLoaded, songsLoaded, focus, isShuffle, isAdding, creatingPlaylist, creatingSong, choosingPlaylist, isEditingSong = false;
   
   //Swing objects
   private static JButton button, button1, button2, logout, settingsBack, choosePicture, play, skip, back, profile, shuffle, add, playlist, createPlaylist, createSong, confirmPlaylist, chooseSong, confirmSong, editSubmit, editDelete, deleteYes, deleteNo;
   private static JPanel mainMenu, settings, sidePanel, main, bottomPanel;
   private static JLabel label0, label, label1, label2, label3, label4, createPlaylistLabel, fileLabel, chooseSongLabel, editLabel, deleteConfirm, deleteConfirm2;
   private static JTextField textField, textField2, textField3, createPlaylistName, editName;
   private static JFileChooser fileChooser, songChooser;
   private static JCheckBox checkBox;
   private static JFrame frame;
   
   //Audio objects
   private static Long currentFrame;
   private static Clip clip;
   private static String status;
   private static String songPath = "";
   private static AudioInputStream audioInputStream;
   private static int index = 0;
   private static File addingSong = null;
   private static File currentPlaylist = null;
   private static File currentSong = null;
   
   private static File[] songs;
   private static File[] playlists;
   private static JButton[] songButtons;
   private static JButton[] songButtonsEdit;
   private static JButton[] playlistButtons;
   private static JButton[] playlistButtonsEdit;
   
   private static String userPath = System.getProperty("user.dir") + "\\"; //userpath where MusicPlayer.java was run from

   public GUI() {      
      label0 = new JLabel("jPlayer"); //label to display title of app
      label0.setBounds(115,15,210,50);
      label0.setForeground(new Color(210,210,210));
      label0.setFont(new Font("SansSerif", Font.BOLD, 36));
         
      label = new JLabel("Username:"); //username text field label description
      label.setBounds(60,100,100,20);
      label.setForeground(new Color(210,210,210));
      label.setFont(new Font("Monospaced", Font.PLAIN, 18));
      
      label1 = new JLabel("Password:"); //password text field label description
      label1.setBounds(60,130,100,20);
      label1.setForeground(new Color(210,210,210));
      label1.setFont(new Font("Monospaced", Font.PLAIN, 18));
      
      label2 = new JLabel("Confirm:"); //confirm text field label description
      label2.setBounds(70,160,200,20);
      label2.setForeground(new Color(210,210,210));
      label2.setFont(new Font("Monospaced", Font.PLAIN, 18));
      label2.setVisible(false);
      
      label3 = new JLabel(""); //label to show if there was an error logging in
      label3.setBounds(195,275,400,20);
      label3.setForeground(new Color(227, 95, 106));
      label3.setFont(new Font("Monospaced", Font.BOLD, 18));
      
      label4 = new JLabel("Remember me:");
      label4.setBounds(58,164,150,20);
      label4.setForeground(new Color(210,210,210));
      label4.setFont(new Font("Monospaced", Font.PLAIN, 12));
   
      textField = new JTextField(); //text field for username
      textField.setBounds(160,100,100,20);
      
      textField2 = new JTextField(); //text field for password
      textField2.setBounds(160,130,100,20);
      
      textField3 = new JTextField(); //text field for confirm password
      textField3.setBounds(160,160,100,20);
      textField3.setVisible(false);
      
      button = new JButton("Submit"); //submit button
      button.setBounds(170,160,80,30);
      button.addActionListener(this);
      
      button1 = new JButton("Create new user"); //create new user button
      button1.setBounds(140,200,140,30);
      button1.addActionListener(this);
      
      button2 = new JButton("Back"); //back button on main menu
      button2.setBounds(175,230,70,30);
      button2.setVisible(false);
      button2.addActionListener(this);
      
      checkBox = new JCheckBox();
      checkBox.setBounds(140,165,20,20);
      checkBox.setBackground(new Color(90,90,90));
   
      mainMenu = new JPanel(); //main menu screen to login
      mainMenu.setBackground(new Color(90,90,90));
      mainMenu.setBounds(5,5,424,401);
      mainMenu.setLayout(null);
      
      settings = new JPanel(); //settings screen
      settings.setBackground(new Color(90,90,90));
      settings.setBounds(5,5,424,401);
      settings.setLayout(null);
      settings.setVisible(false);
      
      logout = new JButton("Logout"); //logout button
      logout.setBounds(180,40,80,30);
      logout.setVisible(false);
      logout.addActionListener(this);
      
      settingsBack = new JButton("Back"); //back button on settings menu
      settingsBack.setBounds(185,75,70,30);
      settingsBack.setVisible(false);
      settingsBack.addActionListener(this);
      
      choosePicture = new JButton("Change Profile Picture"); //change profile picture button
      choosePicture.setBounds(135,5,170,30);
      choosePicture.setVisible(false);
      choosePicture.addActionListener(this);
      
      fileChooser = new JFileChooser(); //file chooser for profile picture
      fileChooser.setAcceptAllFileFilterUsed(false);
      FileNameExtensionFilter restrict = new FileNameExtensionFilter("png", "png");
      fileChooser.addChoosableFileFilter(restrict);
      restrict = new FileNameExtensionFilter("jpg", "jpg");
      fileChooser.addChoosableFileFilter(restrict);
      fileChooser.setDialogTitle("Choose file");
      
      deleteConfirm = new JLabel("Are you sure?");
      deleteConfirm.setBounds(115,130,200,20);
      deleteConfirm.setForeground(new Color(210,210,210));
      deleteConfirm.setFont(new Font("Monospaced", Font.PLAIN, 18));
      deleteConfirm.setVisible(false);
      
      deleteConfirm2 = new JLabel("(This CANNOT be undone!)");
      deleteConfirm2.setBounds(87,150,200,20);
      deleteConfirm2.setForeground(new Color(227, 95, 106));
      deleteConfirm2.setFont(new Font("Monospaced", Font.PLAIN, 14));
      deleteConfirm2.setVisible(false);
      
      deleteYes = new JButton("Yes");
      deleteYes.setBounds(100,175,80,30);
      deleteYes.setVisible(false);
      deleteYes.addActionListener(this);
      deleteYes.addMouseListener(this);
      deleteYes.setBackground(new Color(60,60,60));
      deleteYes.setForeground(new Color(195,195,195));
      
      deleteNo = new JButton("No");
      deleteNo.setBounds(185,175,80,30);
      deleteNo.setVisible(false);
      deleteNo.addActionListener(this);
      deleteNo.addMouseListener(this);
      deleteNo.setBackground(new Color(60,60,60));
      deleteNo.setForeground(new Color(195,195,195));
      
      editName = new JTextField();
      editName.setBounds(130,140,100,20);
      editName.setVisible(false);
      
      editLabel = new JLabel("Name:");
      editLabel.setBounds(150,115,100,20);
      editLabel.setForeground(new Color(210,210,210));
      editLabel.setFont(new Font("Monospaced", Font.PLAIN, 18));
      editLabel.setVisible(false);
      
      editSubmit = new JButton("Submit");
      editSubmit.setBounds(100,175,80,30);
      editSubmit.setVisible(false);
      editSubmit.addActionListener(this);
      editSubmit.addMouseListener(this);
      editSubmit.setBackground(new Color(60,60,60));
      editSubmit.setForeground(new Color(195,195,195));
      
      editDelete = new JButton("Delete");
      editDelete.setBounds(185,175,80,30);
      editDelete.setVisible(false);
      editDelete.addActionListener(this);
      editDelete.addMouseListener(this);
      editDelete.setBackground(new Color(60,60,60));
      editDelete.setForeground(new Color(195,195,195));
      
      play = new JButton(); //play button
      play.setBounds(5,5,50,50); 
      play.setVisible(false);
      play.addActionListener(this);
      play.addMouseListener(this);
      
      skip = new JButton(); //skip button
      skip.setBounds(5,60,50,50);
      skip.setVisible(false);
      skip.addActionListener(this);
      skip.addMouseListener(this);
      
      back = new JButton(); //back button
      back.setBounds(5,115,50,50);
      back.setVisible(false);
      back.addActionListener(this);
      back.addMouseListener(this);
      
      shuffle = new JButton();
      shuffle.setBounds(5,170,50,50);
      shuffle.setVisible(false);
      shuffle.addActionListener(this);
      shuffle.addMouseListener(this);
      
      add = new JButton();
      add.setBounds(5,225,50,50);
      add.setVisible(false);
      add.addActionListener(this);
      add.addMouseListener(this);
      
      playlist = new JButton();
      playlist.setBounds(5,280,50,50);
      playlist.setVisible(false);
      playlist.addActionListener(this);
      playlist.addMouseListener(this);
      
      createPlaylist = new JButton("Create playlist");
      createPlaylist.setBounds(5,5,125,50);
      createPlaylist.setVisible(false);
      createPlaylist.addActionListener(this);
      createPlaylist.addMouseListener(this);
      createPlaylist.setBackground(new Color(60,60,60));
      createPlaylist.setForeground(new Color(195,195,195));
      
      createPlaylistName = new JTextField();
      createPlaylistName.setBounds(135,155,100,20);
      createPlaylistName.setVisible(false);
      
      createPlaylistLabel = new JLabel("Playlist name");
      createPlaylistLabel.setBounds(115,130,200,20);
      createPlaylistLabel.setForeground(new Color(210,210,210));
      createPlaylistLabel.setFont(new Font("Monospaced", Font.PLAIN, 18));
      createPlaylistLabel.setVisible(false);
      
      confirmPlaylist = new JButton("Submit");
      confirmPlaylist.setBounds(145,185,80,30);
      confirmPlaylist.setVisible(false);
      confirmPlaylist.addActionListener(this);
      confirmPlaylist.addMouseListener(this);
      confirmPlaylist.setBackground(new Color(60,60,60));
      confirmPlaylist.setForeground(new Color(195,195,195));
      
      createSong = new JButton("Add song");
      createSong.setBounds(135,5,125,50);
      createSong.setVisible(false);
      createSong.addActionListener(this);
      createSong.addMouseListener(this);
      createSong.setBackground(new Color(60,60,60));
      createSong.setForeground(new Color(195,195,195));
      
      songChooser = new JFileChooser(); //file chooser for songs
      songChooser.setAcceptAllFileFilterUsed(false);
      restrict = new FileNameExtensionFilter("wav", "wav");
      songChooser.addChoosableFileFilter(restrict);
      songChooser.setDialogTitle("Choose file");
      
      chooseSong = new JButton("Choose file");
      chooseSong.setBounds(135,155,100,30);
      chooseSong.setVisible(false);
      chooseSong.addActionListener(this);
      chooseSong.addMouseListener(this);
      chooseSong.setBackground(new Color(60,60,60));
      chooseSong.setForeground(new Color(195,195,195));      
      
      confirmSong = new JButton("Submit");
      confirmSong.setBounds(145,215,80,30);
      confirmSong.setVisible(false);
      confirmSong.addActionListener(this);
      confirmSong.addMouseListener(this);
      confirmSong.setBackground(new Color(60,60,60));
      confirmSong.setForeground(new Color(195,195,195));
      
      fileLabel = new JLabel("No file chosen.");
      fileLabel.setBounds(115,188,200,20);
      fileLabel.setForeground(new Color(210,210,210));
      fileLabel.setFont(new Font("Monospaced", Font.PLAIN, 18));
      fileLabel.setVisible(false);
      
      chooseSongLabel = new JLabel("Choose file:");
      chooseSongLabel.setBounds(120,125,200,30);
      chooseSongLabel.setForeground(new Color(210,210,210));
      chooseSongLabel.setFont(new Font("Monospaced", Font.PLAIN, 18));
      chooseSongLabel.setVisible(false);
      
      profile = new JButton(); //profile button
      profile.setBounds(5,356,50,50);
      profile.setVisible(false);
      profile.addActionListener(this);
         
      sidePanel = new JPanel(); //panel where play pause etc buttons are kept
      sidePanel.setBackground(new Color(90,90,90)); 
      sidePanel.setBounds(0, 0, 60, 411); 
      sidePanel.setLayout(null);
      sidePanel.setVisible(false);
      
      main = new JPanel(); //main panel where all the songs are kept
      main.setBackground(new Color(90,90,90));
      main.setBounds(62,0,372,349);
      main.setLayout(null);
      main.setVisible(false);
      main.addMouseListener(this);
      main.addMouseWheelListener(this);
            
      bottomPanel = new JPanel(); //music slider panel
      bottomPanel.setBackground(new Color(90,90,90));
      bottomPanel.setBounds(62,351,372,60);
      bottomPanel.setVisible(false);
   
      JFrame frame = new JFrame(); //init frame
      frame.setTitle("jPlayer"); //frame name
      frame.setDefaultCloseOperation(JFrame.EXIT_ON_CLOSE); //default close operation
      frame.setLayout(null); //null layout for specific positioning
      frame.setResizable(false); //frame resizability
      frame.setSize(450,450); //frame size
      frame.setVisible(true); //frame visibility
      frame.setLocationRelativeTo(null); //sets frame to middle of screen
      main.addMouseListener(this);
      main.add(createPlaylist);
      main.add(createSong);
      main.add(createPlaylistName);
      main.add(confirmPlaylist);
      main.add(createPlaylistLabel);
      main.add(chooseSong);
      main.add(confirmSong);
      main.add(fileLabel);
      main.add(chooseSongLabel);
      main.add(editName);
      main.add(editLabel);
      main.add(editSubmit);
      main.add(editDelete);
      main.add(deleteConfirm);
      main.add(deleteConfirm2);
      main.add(deleteNo);
      main.add(deleteYes);
      mainMenu.add(textField);
      mainMenu.add(textField2);
      mainMenu.add(textField3);
      mainMenu.add(button);
      mainMenu.add(button1);
      mainMenu.add(button2);
      mainMenu.add(label0);
      mainMenu.add(label);
      mainMenu.add(label1);
      mainMenu.add(label2);
      mainMenu.add(label3);
      mainMenu.add(label4);
      mainMenu.add(checkBox);
      settings.add(logout);
      settings.add(settingsBack);
      settings.add(choosePicture);
      sidePanel.add(play);
      sidePanel.add(skip);
      sidePanel.add(back);
      sidePanel.add(shuffle);
      sidePanel.add(add);
      sidePanel.add(playlist);
      sidePanel.add(profile);
      frame.add(settings);
      frame.add(sidePanel);
      frame.add(main);
      frame.add(bottomPanel);
      frame.add(mainMenu);
      frame.getContentPane().setBackground(new Color(70,70,70)); //frame bg color
           
      
      try { //init images for buttons
         Image ptemp = ImageIO.read(new File("images\\logo.png")); //icon for frame
         Image newImage = ptemp.getScaledInstance(50, 50, Image.SCALE_DEFAULT);
         ImageIcon icon = new ImageIcon(newImage);
         label0.setIcon(icon);
         frame.setIconImage(ptemp);
      
         playReg = ImageIO.read(new File("images\\play.png"));
         play.setIcon(new ImageIcon(playReg));
         playHover = ImageIO.read(new File("images\\play2.png"));
         pauseReg = ImageIO.read(new File("images\\pause.png"));
         pauseHover = ImageIO.read(new File("images\\pause2.png"));
         skipReg = ImageIO.read(new File("images\\skip.png"));
         skipHover = ImageIO.read(new File("images\\skip2.png"));
         skip.setIcon(new ImageIcon(skipReg));
         backReg = ImageIO.read(new File("images\\back.png"));
         backHover = ImageIO.read(new File("images\\back2.png"));
         back.setIcon(new ImageIcon(backReg));
         editReg = ImageIO.read(new File("images\\edit.png"));
         shuffleReg = ImageIO.read(new File("images\\shuffle.png"));
         shuffleHover = ImageIO.read(new File("images\\shuffle2.png"));
         shuffle.setIcon(new ImageIcon(shuffleReg));
         addReg = ImageIO.read(new File("images\\add.png"));
         addHover = ImageIO.read(new File("images\\add2.png"));
         add.setIcon(new ImageIcon(addReg));
         playlistReg = ImageIO.read(new File("images\\playlist.png"));
         playlistHover = ImageIO.read(new File("images\\playlist2.png"));
         playlist.setIcon(new ImageIcon(playlistReg));
         picturesLoaded = true;
      } catch (IOException e) {
         e.printStackTrace();
      }
      checkRemember();
   }
   
   public void mouseWheelMoved(MouseWheelEvent evt) {
      if(focus && songsLoaded) {
         if(choosingPlaylist) {
            if(playlistButtons.length != 0) {
               if(!(playlistButtons[playlistButtons.length - 1].getBounds().y <= 320 && evt.getWheelRotation() > 0)) {
                  if(!(playlistButtons[0].getBounds().y >= 5 && evt.getWheelRotation() < 0)) {
                     int move = evt.getScrollAmount() * 6;
                     for(int i = 0; i < playlistButtons.length; i++) {
                        if(evt.getWheelRotation() > 0) {
                           playlistButtons[i].setBounds(playlistButtons[i].getBounds().x, playlistButtons[i].getBounds().y - move, 327,30);
                           playlistButtonsEdit[i].setBounds(playlistButtonsEdit[i].getBounds().x, playlistButtonsEdit[i].getBounds().y - move, 30,30);
                        } else {
                           playlistButtons[i].setBounds(playlistButtons[i].getBounds().x, playlistButtons[i].getBounds().y + move, 327,30);
                           playlistButtonsEdit[i].setBounds(playlistButtonsEdit[i].getBounds().x, playlistButtonsEdit[i].getBounds().y + move, 30,30);
                        }
                     }
                  }
               }
            }
         } else {
            if(songButtons.length != 0) {
               if(!(songButtons[songButtons.length - 1].getBounds().y <= 320 && evt.getWheelRotation() > 0)) {
                  if(!(songButtons[0].getBounds().y >= 5 && evt.getWheelRotation() < 0)) {
                     int move = evt.getScrollAmount() * 6;
                     for(int i = 0; i < songButtons.length; i++) {
                        if(evt.getWheelRotation() > 0) {
                           songButtons[i].setBounds(songButtons[i].getBounds().x, songButtons[i].getBounds().y - move, 327,30);
                           songButtonsEdit[i].setBounds(songButtonsEdit[i].getBounds().x, songButtonsEdit[i].getBounds().y - move, 30,30);
                        } else {
                           songButtons[i].setBounds(songButtons[i].getBounds().x, songButtons[i].getBounds().y + move, 327,30);
                           songButtonsEdit[i].setBounds(songButtonsEdit[i].getBounds().x, songButtonsEdit[i].getBounds().y + move, 30,30);
                        }
                     }
                  }
               }
            }
         }
      }
   }
   
   public void mouseEntered(java.awt.event.MouseEvent evt) { //Mouse hovering effect entered method
      if(picturesLoaded && songsLoaded) {
         if(songButtons != null) {
            boolean btemp = false;
            for(int i = 0; i < songButtons.length; i++) {
               if(evt.getSource() == songButtons[i] || evt.getSource() == songButtonsEdit[i]) {
                  btemp = true;
               }
            }
            for(int i = 0; i < playlistButtons.length; i++) {
               if(evt.getSource() == playlistButtons[i] || evt.getSource() == playlistButtonsEdit[i]) {
                  btemp = true;
               }
            }
            if(evt.getSource() == main || btemp) {
               focus = true;
            }
         }
         if(evt.getSource() == play) { //play button entered
            if(isPlaying) {
               play.setIcon(new ImageIcon(pauseHover));
            } else {
               play.setIcon(new ImageIcon(playHover));
            }
         }
      
         if(evt.getSource() == skip) { //skip button entered
            skip.setIcon(new ImageIcon(skipHover));
         }
      
         if(evt.getSource() == back) { //back button entered
            back.setIcon(new ImageIcon(backHover));
         }
         
         if(evt.getSource() == shuffle) {
            shuffle.setIcon(new ImageIcon(shuffleHover));
         }
         
         if(evt.getSource() == add) {
            add.setIcon(new ImageIcon(addHover));
         }
         
         if(evt.getSource() == playlist) {
            playlist.setIcon(new ImageIcon(playlistHover));
         }
      }
   }
   
   public void mouseExited(java.awt.event.MouseEvent evt) { //Mouse hovering effect exited method
      if(picturesLoaded && songsLoaded) {
         if(songButtons != null) {
            boolean btemp = false;
            for(int i = 0; i < songButtons.length; i++) {
               if(evt.getSource() == songButtons[i] || evt.getSource() == songButtonsEdit[i]) {
                  btemp = true;
               }
            }
            for(int i = 0; i < playlistButtons.length; i++) {
               if(evt.getSource() == playlistButtons[i] || evt.getSource() == playlistButtonsEdit[i]) {
                  btemp = true;
               }
            }
            if(evt.getSource() == main && !btemp) {
               focus = false;
            }
         }
         if(evt.getSource() == play) { //play button exited
            if(isPlaying) {
               play.setIcon(new ImageIcon(pauseReg));
            } else {
               play.setIcon(new ImageIcon(playReg));
            }
         }
      
         if(evt.getSource() == skip) { //skip button exited
            skip.setIcon(new ImageIcon(skipReg));
         }
      
         if(evt.getSource() == back) { //back button exited
            back.setIcon(new ImageIcon(backReg));
         }
         
         if(evt.getSource() == shuffle) {
            shuffle.setIcon(new ImageIcon(shuffleReg));
         }
         
         if(evt.getSource() == add) {
            add.setIcon(new ImageIcon(addReg));
         }
         
         if(evt.getSource() == playlist) {
            playlist.setIcon(new ImageIcon(playlistReg));
         }
      }
   }
   
   public void mouseReleased(java.awt.event.MouseEvent evt) {}
   public void mouseClicked(java.awt.event.MouseEvent evt) {}  //unused mouse listener methods
   public void mousePressed(java.awt.event.MouseEvent evt) {}
   
   public void itemStateChanged(ItemEvent ie) { //Checkbox state change
      try {
         FileWriter writer = new FileWriter("remember.txt", false);
         if(remember) {
            remember = false;
            writer.write("false");
         } else {
            remember = true;
            writer.write("true");
         }
         writer.close();
      } catch (IOException e) {
         e.printStackTrace();
      }
   }
   
   public void actionPerformed(ActionEvent e) { //Action performed   
      if(e.getSource() == play) { //play button pressed
         if(isPlaying) {
            pause();
            play.setIcon(new ImageIcon(playHover));
            isPlaying = false;
         } else {
            try {
               play();
            } catch (UnsupportedAudioFileException|IOException|LineUnavailableException z) {
               System.out.println(z);
            }
            play.setIcon(new ImageIcon(pauseHover));
            isPlaying = true;
         }
      }
   
      if(e.getSource() == skip) { //skip button pressed
         System.out.println("Skip");
      }
   
      if(e.getSource() == back) { //back button pressed
         //if(currentFrame < 5000000) {
            //Back a song
         //} else {
            //restart();
         //}
         try {
            jump(1180022);
         } catch (UnsupportedAudioFileException|IOException|LineUnavailableException z) {
            System.out.println(z);
         }  
      }
      
      if(e.getSource() == shuffle) {
         if(isShuffle) {
            shuffle.setBorder(BorderFactory.createLineBorder(new Color(122,138,153),1));
            isShuffle = false;
         } else {
            shuffle.setBorder(BorderFactory.createLineBorder(Color.GREEN,1));
            isShuffle = true;
         }
      }
      
      if(e.getSource() == add) {
         if(isAdding) {
            showSongs();
            createPlaylist.setVisible(false);
            createSong.setVisible(false);
            createPlaylistName.setVisible(false);
            confirmPlaylist.setVisible(false);
            createPlaylistLabel.setVisible(false);
            chooseSong.setVisible(false);
            confirmSong.setVisible(false);
            fileLabel.setVisible(false);
            chooseSongLabel.setVisible(false);
            isAdding = false;
         } else {
            hideSongs();
            if(choosingPlaylist) {
               hidePlaylists();
               playlist.setBorder(BorderFactory.createLineBorder(new Color(122,138,153),1));
               choosingPlaylist = false;
            }
            fileLabel.setText("No file chosen.");
            addingSong = null;
            createPlaylist.setVisible(true);
            createSong.setVisible(true);
            isAdding = true;
         }
      }
      
      if(e.getSource() == createPlaylist) {
         creatingPlaylist = true;
         if(creatingSong) {
            creatingSong = false;
            chooseSong.setVisible(false);
            confirmSong.setVisible(false);
            fileLabel.setVisible(false);
            chooseSongLabel.setVisible(false);
         }
         createPlaylistLabel.setVisible(true);
         createPlaylistName.setVisible(true);
         confirmPlaylist.setVisible(true);
      }
      
      if(e.getSource() == confirmPlaylist) {
         if(!createPlaylistName.getText().equals("") && !createPlaylistName.getText().equals(" ")) {
            String name = createPlaylistName.getText();
            File folderPath = new File(userPath + "\\" + name);
            if(!name.equals("Already exists!") && !folderPath.exists()) {
               folderPath.mkdirs();
               currentPlaylist = folderPath;
               showSongs();
               initPlaylists();
               hidePlaylists();
               createPlaylist.setVisible(false);
               createSong.setVisible(false);
               createPlaylistName.setVisible(false);
               confirmPlaylist.setVisible(false);  
               createPlaylistLabel.setVisible(false);
               isAdding = false;
               creatingPlaylist = false;
            } else {
               createPlaylistName.setText("Already exists!");
            }
         }
      }
      
      if(e.getSource() == createSong) {
         creatingSong = true;
         if(creatingPlaylist) {
            creatingPlaylist = false;
            createPlaylistName.setVisible(false);
            confirmPlaylist.setVisible(false);  
            createPlaylistLabel.setVisible(false);
         }
         chooseSong.setVisible(true);
         confirmSong.setVisible(true);
         fileLabel.setVisible(true);
         chooseSongLabel.setVisible(true);
      }
      
      if(e.getSource() == chooseSong) { //choose picture button pressed
         int r = songChooser.showOpenDialog(null);
         if(r == JFileChooser.APPROVE_OPTION) {
            addingSong = songChooser.getSelectedFile();
            fileLabel.setText(addingSong.getName());
         }
      }
      
      if(e.getSource() == confirmSong) {
         try {
            if(addingSong != null && currentPlaylist != null) {
               Path sourceFile = addingSong.toPath();
               Path destinationDirectory = currentPlaylist.toPath();
               String fileName = addingSong.getName();
               Path destinationFile = destinationDirectory.resolve(fileName);
               Files.copy(sourceFile, destinationFile, StandardCopyOption.REPLACE_EXISTING);
               loadSongsDir(currentPlaylist);
               chooseSong.setVisible(false);
               confirmSong.setVisible(false);
               fileLabel.setVisible(false);
               chooseSongLabel.setVisible(false);
               createPlaylist.setVisible(false);
               createSong.setVisible(false);
               for(int i = 0; i < songButtons.length; i++) {
                  songButtons[i].setVisible(true);
                  songButtonsEdit[i].setVisible(true);
               }
               isAdding = false;
               creatingSong = false;
            }
         } catch (IOException z) {
            System.out.println(z);
         }
      }
      
      if(e.getSource() == playlist) {
         if(isAdding) {
            createPlaylist.setVisible(false);
            createSong.setVisible(false);
            createPlaylistName.setVisible(false);
            confirmPlaylist.setVisible(false);  
            createPlaylistLabel.setVisible(false);
            chooseSong.setVisible(false);
            confirmSong.setVisible(false);
            fileLabel.setVisible(false);
            chooseSongLabel.setVisible(false);
            isAdding = false;
            creatingPlaylist = false;
         }
         if(choosingPlaylist) {
            playlist.setBorder(BorderFactory.createLineBorder(new Color(122,138,153),1));
            choosingPlaylist = false;
            hidePlaylists();
            showSongs();
         } else {
            playlist.setBorder(BorderFactory.createLineBorder(Color.GREEN,3));
            choosingPlaylist = true;
            hideSongs();
            showPlaylists();
         }
      }
      
      if(e.getSource() == editSubmit) {
         if(isEditingSong) {
            File rename = new File(currentSong.getParent() + "\\" + editName.getText() + ".wav");
            currentSong.renameTo(rename);
            loadSongsDir(currentPlaylist);
            editSubmit.setVisible(false);
            editName.setVisible(false);
            editLabel.setVisible(false);
            editDelete.setVisible(false);
            isEditingSong = false;
            showSongs();
         } else {
            File rename = new File(currentPlaylist.getParent() + "\\" + editName.getText());
            currentPlaylist.renameTo(rename);
            initPlaylists();
            editSubmit.setVisible(false);
            editName.setVisible(false);
            editLabel.setVisible(false);
            editDelete.setVisible(false);
            showPlaylists();
         }
      }
      
      if(e.getSource() == editDelete) {
         deleteConfirm.setVisible(true);
         deleteConfirm2.setVisible(true);
         deleteYes.setVisible(true);
         deleteNo.setVisible(true);
         editSubmit.setVisible(false);
         editName.setVisible(false);
         editLabel.setVisible(false);
         editDelete.setVisible(false);
      }
      
      if(e.getSource() == deleteYes) {
         if(isEditingSong) {
            
         } else {                                                                   //todo
            deleteConfirm.setVisible(false);
            deleteConfirm2.setVisible(false);
            deleteYes.setVisible(false);
            deleteNo.setVisible(false);
            initPlaylists();
            showPlaylists();
         }
      }
      
      if(e.getSource() == deleteNo) {
         deleteConfirm.setVisible(false);
         deleteConfirm2.setVisible(false);
         deleteYes.setVisible(false);
         deleteNo.setVisible(false);
         editSubmit.setVisible(true);
         editName.setVisible(true);
         editLabel.setVisible(true);
         editDelete.setVisible(true);
      }
      
      if(e.getSource() == button) { //submit button pressed
         label3.setVisible(false);
         if(textField.getText().equals("") || textField.getText().equals("")) {
            label3.setVisible(true);
            label3.setText("One or more fields has no input!");
            label3.setBounds(45,275,400,20);
         } else {
            String path = System.getProperty("user.dir") + "\\";
            String userFolder = path + textField.getText() + "\\";
            userPath = userFolder;
            File f1 = new File(userFolder);
            if(!newUser && !f1.isDirectory()) {
               label3.setVisible(true);
               label3.setText("User does not exist!");
               label3.setBounds(100,275,400,20);
            } else {
               if(newUser) {
                  if(textField2.getText().equals(textField3.getText()) && !textField.getText().equals("")) {
                     boolean temp = f1.mkdirs();
                     if(temp) {
                        String songsFolder = userFolder + "songs\\";
                        f1 = new File(songsFolder);
                        temp = f1.mkdirs();
                        try { 
                           File pass = new File(userFolder + "pass.txt");
                           if(pass.createNewFile()) {
                              FileWriter writer = new FileWriter(userFolder + "pass.txt");
                              writer.write(textField2.getText());
                              writer.close();
                              textField.setText("");
                              textField2.setText("");
                              textField3.setText("");
                              textField3.setVisible(false);
                              button1.setVisible(true);
                              button2.setVisible(false);
                              label2.setVisible(false);
                              label4.setVisible(true);
                              checkBox.setVisible(true);
                              newUser = false;
                              button.setBounds(170,160,80,30);
                           }
                        } catch (IOException z) {
                           z.printStackTrace();
                        }
                     } else {
                        label3.setVisible(true);
                        label3.setText("User already exists!");
                        label3.setBounds(105,275,400,20);
                     }
                  } else {
                     label3.setVisible(true);
                     label3.setText("Passwords do not match!");
                     label3.setBounds(85,275,400,20);
                  }
               } else {
                  if(f1.exists() && !newUser) {
                     File pass = new File(userFolder + "pass.txt");
                     try {
                        Scanner reader = new Scanner(pass);
                        if(reader.hasNextLine()) {
                           String password = reader.nextLine();
                           reader.close();
                           if(textField2.getText().trim().equals(password.trim())) {
                              textField.setVisible(false);
                              textField2.setVisible(false);
                              textField3.setVisible(false);
                              button.setVisible(false);
                              button1.setVisible(false);
                              button2.setVisible(false);
                              mainMenu.setVisible(false);
                              play.setVisible(true);
                              skip.setVisible(true);
                              back.setVisible(true);
                              shuffle.setVisible(true);
                              add.setVisible(true);
                              playlist.setVisible(true);
                              profile.setVisible(true);
                              sidePanel.setVisible(true);
                              main.setVisible(true);
                              bottomPanel.setVisible(true);
                              File ftemp = new File(userPath + "pfp.png");
                              if(ftemp.exists() && !ftemp.isDirectory()) {
                                 Image ptemp = ImageIO.read(new File(userPath + "pfp.png"));
                                 Image newImage = ptemp.getScaledInstance(50, 50, Image.SCALE_DEFAULT);
                                 ImageIcon pfp = new ImageIcon(newImage);
                                 profile.setIcon(pfp);
                              } else {
                                 Image ptemp = ImageIO.read(new File("images\\default.png"));
                                 Image newImage = ptemp.getScaledInstance(50, 50, Image.SCALE_DEFAULT);
                                 ImageIcon pfp = new ImageIcon(newImage);
                                 profile.setIcon(pfp);
                              }
                              if(checkBox.isSelected()) {
                                 reader = new Scanner(new File(System.getProperty("user.dir") + "\\remember.txt"));
                                 String boolTemp = reader.nextLine();
                                 String name = textField.getText();
                                 FileWriter writer = new FileWriter("remember.txt");
                                 writer.write("true");
                                 writer.write(System.lineSeparator());
                                 writer.write(name);
                                 writer.close();
                                 remember = true;
                              } else {
                                 FileWriter writer = new FileWriter("remember.txt");
                                 writer.write("false");
                                 writer.close();
                                 remember = false;
                              }
                              loadSongs();  //LOAD SONGS
                              initSongs();
                              initPlaylists();
                              hidePlaylists();
                              songsLoaded = true;
                           } else { 
                              label3.setVisible(true);
                              label3.setText("Incorrect password!");
                              label3.setBounds(115,275,400,20);
                           }
                        }
                     } catch (IOException z) {
                        z.printStackTrace();
                     }
                  } else {
                     System.out.println("Error occurred!");
                  }
               }  
            }
         }
      }
   
      if(e.getSource() == button1) { //create user button pressed
         label3.setVisible(false);
         newUser = true;
         button.setBounds(170,190,80,30);
         textField3.setVisible(true);
         button2.setVisible(true);
         label2.setVisible(true);
         button1.setVisible(false);
         label4.setVisible(false);
         checkBox.setVisible(false);
         textField.setText("");
         textField2.setText("");
      }
   
      if(e.getSource() == button2) { //back button pressed on create user screen
         label3.setVisible(false);
         newUser = false;
         button.setBounds(170,160,80,30);
         textField3.setVisible(false);
         button2.setVisible(false);
         button1.setVisible(true);
         label2.setVisible(false);
         label4.setVisible(true);
         checkBox.setVisible(true);
         textField.setText("");
         textField2.setText("");
         textField3.setText("");      
      }
   
      if(e.getSource() == profile) { //profile button pressed
         settings.setVisible(true);
         sidePanel.setVisible(false);
         main.setVisible(false);
         bottomPanel.setVisible(false);
         play.setVisible(false);
         skip.setVisible(false);
         back.setVisible(false);
         shuffle.setVisible(false);
         add.setVisible(false);
         playlist.setVisible(false);
         profile.setVisible(false);
         logout.setVisible(true);
         choosePicture.setVisible(true);
         settingsBack.setVisible(true);
      }
   
      if(e.getSource() == logout) { //logout button pressed
         if(songButtons != null) {
            for(int i = 0; i < songButtons.length; i++) {
               songButtons[i].setVisible(false);
               songButtonsEdit[i].setVisible(false);
            }
         }
         songs = null;
         songButtons = null;
         songButtonsEdit = null;  
         textField.setText("");
         textField2.setText("");
         textField3.setText("");
         settings.setVisible(false);
         mainMenu.setVisible(true);
         button.setVisible(true);
         button1.setVisible(true);
         textField.setVisible(true);
         textField2.setVisible(true);
         label0.setVisible(true);
         label1.setVisible(true);
         label2.setVisible(false);
         songsLoaded = false;       
         try {
            Scanner reader = new Scanner(new File(System.getProperty("user.dir") + "\\remember.txt"));
            String boolTemp = reader.nextLine();
            String name = textField.getText();
            FileWriter writer = new FileWriter("remember.txt");
            writer.write("false");
            writer.write(System.lineSeparator());
            writer.write(name);
            writer.close();
            remember = false;
         } catch (IOException z) {
            z.printStackTrace();
         }  
      }
      
      if(e.getSource() == settingsBack) { //back button pressed in settings screen
         logout.setVisible(false);
         settingsBack.setVisible(false);
         settings.setVisible(false);
         choosePicture.setVisible(false);
         main.setVisible(true);
         sidePanel.setVisible(true);
         bottomPanel.setVisible(true);
         profile.setVisible(true);
         play.setVisible(true);
         back.setVisible(true);
         skip.setVisible(true);
         shuffle.setVisible(true);
         add.setVisible(true);
         playlist.setVisible(true);
      }
      
      if(e.getSource() == choosePicture) { //choose picture button pressed
         int r = fileChooser.showOpenDialog(null);
         if(r == JFileChooser.APPROVE_OPTION) {
            try {
               BufferedImage temp = ImageIO.read(fileChooser.getSelectedFile());
               Image temp1 = temp.getScaledInstance(50, 50, Image.SCALE_DEFAULT);
               ImageIcon temp2 = new ImageIcon(temp1);
               profile.setIcon(temp2);
               ImageIO.write(temp, "png", new File(userPath + "\\pfp.png"));
            } catch (IOException z) {
               z.printStackTrace();
            }
         }
      }
      
      if(songButtons != null) {
         for(int i = 0; i < songButtons.length; i++) {
            if(e.getSource() == songButtons[i]) {                    //PLAY SONG
               songPath = songs[i].getPath();
               try {
                  play();
                  play.setIcon(new ImageIcon(pauseReg));
                  isPlaying = true;
               } catch (UnsupportedAudioFileException|IOException|LineUnavailableException z) {
                  System.out.println(z);
               }
            }
            if(e.getSource() == songButtonsEdit[i]) {
               hideSongs();
               editName.setVisible(true);
               editLabel.setVisible(true);
               editSubmit.setVisible(true);
               editDelete.setVisible(true);
               currentSong = songs[i];
               editName.setText(songButtons[i].getText());
               isEditingSong = true;
            }
         }
      }
      
      if(playlistButtons != null) {
         for(int i = 0; i < playlistButtons.length; i++) {
            if(e.getSource() == playlistButtons[i]) {
               currentPlaylist = playlists[i];
               loadSongsDir(currentPlaylist);
               hidePlaylists();
               showSongs();
               playlist.setBorder(BorderFactory.createLineBorder(new Color(122,138,153),1));
               choosingPlaylist = false;
            }
            if(e.getSource() == playlistButtonsEdit[i]) {
               hidePlaylists();
               editName.setVisible(true);
               editLabel.setVisible(true);
               editSubmit.setVisible(true);
               editDelete.setVisible(true);
               currentPlaylist = playlists[i];
               editName.setText(playlistButtons[i].getText());
               isEditingSong = false;
            }
         }
      }
   }
   
   private boolean checkRemember() {
      File temp = new File(userPath + "remember.txt");
      if(temp.exists() && !temp.isDirectory()) {
         try {
            Scanner reader = new Scanner(temp);
            String bool = reader.nextLine();
            boolean check = Boolean.parseBoolean(bool);
            if(check) {
               checkBox.setSelected(false);
               remember = false;
               String name = reader.nextLine();
               File tempPath = new File(userPath + name.trim());
               if(tempPath.exists()) {
                  userPath = userPath + name;
                  textField.setVisible(false);
                  textField2.setVisible(false);
                  textField3.setVisible(false);
                  button.setVisible(false);
                  button1.setVisible(false);
                  button2.setVisible(false);
                  mainMenu.setVisible(false);
                  play.setVisible(true);
                  skip.setVisible(true);
                  back.setVisible(true);
                  shuffle.setVisible(true);
                  add.setVisible(true);
                  playlist.setVisible(true);
                  profile.setVisible(true);
                  sidePanel.setVisible(true);
                  main.setVisible(true);
                  bottomPanel.setVisible(true);
                  File ftemp = new File(userPath + "\\pfp.png");
                  if(ftemp.exists() && !ftemp.isDirectory()) {
                     Image ptemp = ImageIO.read(new File(userPath + "\\pfp.png"));
                     Image newImage = ptemp.getScaledInstance(50, 50, Image.SCALE_DEFAULT);
                     ImageIcon pfp = new ImageIcon(newImage);
                     profile.setIcon(pfp);
                  } else {
                     Image ptemp = ImageIO.read(new File("images\\default.png"));
                     Image newImage = ptemp.getScaledInstance(50, 50, Image.SCALE_DEFAULT);
                     ImageIcon pfp = new ImageIcon(newImage);
                     profile.setIcon(pfp);
                  }
                  loadSongs();  //LOAD SONGS
                  initSongs();
                  initPlaylists();
                  hidePlaylists();
                  songsLoaded = true;
                  return true;
               }
            }
         } catch (IOException e) {
            e.printStackTrace();
         }
      }
      return false;
   }
   
   private void loadSongsDir(File path) {
      int count = 0;
      int offset = 5;
      currentPlaylist = path;
      for(File f : path.listFiles()) {
         if(f.isFile() && (f.getName().endsWith(".mp3") || f.getName().endsWith(".wav"))) {
            count++;
         }
      }
      songs = new File[count];
      songButtons = new JButton[count];
      songButtonsEdit = new JButton[count];
      if(songs.length > 0) {
         int i = 0;
         for(File f : path.listFiles()) {
            if(f.isFile() && (f.getName().endsWith(".mp3") || f.getName().endsWith(".wav"))) {
               songs[i] = f;
            }
            i++;
         }
      }
      for(int i = 0; i < songButtons.length; i++) {
         songButtons[i] = new JButton(songs[i].getName().trim().substring(0, songs[i].getName().length() - 4));
         songButtons[i].setBounds(5,offset,327,30);
         songButtons[i].setHorizontalAlignment(SwingConstants.LEFT);
         main.add(songButtons[i]);
         songButtons[i].setVisible(false);
         songButtons[i].addActionListener(this);
         songButtons[i].addMouseListener(this);
         songButtons[i].addMouseWheelListener(this);
         songButtons[i].setVisible(false);
         songButtons[i].setBackground(new Color(60,60,60));
         songButtons[i].setForeground(new Color(195,195,195));
         songButtonsEdit[i] = new JButton();
         songButtonsEdit[i].setBounds(337,offset,30,30);
         main.add(songButtonsEdit[i]);
         songButtonsEdit[i].setVisible(false);
         songButtonsEdit[i].addActionListener(this);
         songButtonsEdit[i].addMouseListener(this);
         songButtonsEdit[i].addMouseWheelListener(this);
         songButtonsEdit[i].setIcon(new ImageIcon(editReg));
         offset += 35;
      }
   }
   
   private void loadSongs() {
      int count = 0;
      int offset = 5;
      File[] directories = new File(userPath).listFiles(File::isDirectory);
      if(directories.length != 0) {
         File dir = new File(userPath + "\\" + directories[0].getName());
         currentPlaylist = dir;
         for(File f : dir.listFiles()) {
            if(f.isFile() && (f.getName().endsWith(".mp3") || f.getName().endsWith(".wav"))) {
               count++;
            }
         }
         songs = new File[count];
         songButtons = new JButton[count];
         songButtonsEdit = new JButton[count];
         if(songs.length > 0) {
            int i = 0;
            for(File f : dir.listFiles()) {
               if(f.isFile() && (f.getName().endsWith(".mp3") || f.getName().endsWith(".wav"))) {
                  songs[i] = f;
               }
               i++;
            }
         }
      }
   }
   
   private void showSongs() {
      if(songButtons != null) {
         for(int i = 0; i < songs.length; i++) {
            songButtons[i].setVisible(true);
            songButtonsEdit[i].setVisible(true);
         }
      }
   }
   
   private void hideSongs() {
      if(songButtons != null) {
         for(int i = 0; i < songs.length; i++) {
            songButtons[i].setVisible(false);
            songButtonsEdit[i].setVisible(false);
         }
      }
   }
   
   private void showPlaylists() {
      if(playlistButtons != null) {
         for(int i = 0; i < playlists.length; i++) {
            playlistButtons[i].setVisible(true);
            playlistButtonsEdit[i].setVisible(true);
         }
      }
   }
   
   private void hidePlaylists() {
      if(playlistButtons != null) {
         for(int i = 0; i < playlists.length; i++) {
            playlistButtons[i].setVisible(false);
            playlistButtonsEdit[i].setVisible(false);
         }
      }
   }
   
   private void initPlaylists() {
      playlists = new File(userPath).listFiles(File::isDirectory);
      playlistButtons = new JButton[playlists.length];
      playlistButtonsEdit = new JButton[playlists.length];
      int offset = 5;
      if(playlistButtons != null) {
         for(int i = 0; i < playlistButtons.length; i++) {
            playlistButtons[i] = new JButton(playlists[i].getName().trim());
            playlistButtons[i].setBounds(5,offset,327,30);
            playlistButtons[i].setHorizontalAlignment(SwingConstants.LEFT);
            main.add(playlistButtons[i]);
            playlistButtons[i].setVisible(false);
            playlistButtons[i].addActionListener(this);
            playlistButtons[i].addMouseListener(this);
            playlistButtons[i].addMouseWheelListener(this);
            playlistButtons[i].setVisible(false);
            playlistButtons[i].setBackground(new Color(60,60,60));
            playlistButtons[i].setForeground(new Color(195,195,195));
            playlistButtonsEdit[i] = new JButton();
            playlistButtonsEdit[i].setBounds(337,offset,30,30);
            main.add(playlistButtonsEdit[i]);
            playlistButtonsEdit[i].setVisible(false);
            playlistButtonsEdit[i].addActionListener(this);
            playlistButtonsEdit[i].addMouseListener(this);
            playlistButtonsEdit[i].addMouseWheelListener(this);
            playlistButtonsEdit[i].setIcon(new ImageIcon(editReg));
            offset += 35;
         }
         showPlaylists();
      }
   }
   
   private void initSongs() {
      int offset = 5;
      if(songButtons != null) {
         for(int i = 0; i < songButtons.length; i++) {
            songButtons[i] = new JButton(songs[i].getName().trim().substring(0, songs[i].getName().length() - 4));
            songButtons[i].setBounds(5,offset,327,30);
            songButtons[i].setHorizontalAlignment(SwingConstants.LEFT);
            main.add(songButtons[i]);
            songButtons[i].setVisible(false);
            songButtons[i].addActionListener(this);
            songButtons[i].addMouseListener(this);
            songButtons[i].addMouseWheelListener(this);
            songButtons[i].setVisible(false);
            songButtons[i].setBackground(new Color(60,60,60));
            songButtons[i].setForeground(new Color(195,195,195));
            songButtonsEdit[i] = new JButton();
            songButtonsEdit[i].setBounds(337,offset,30,30);
            main.add(songButtonsEdit[i]);
            songButtonsEdit[i].setVisible(false);
            songButtonsEdit[i].addActionListener(this);
            songButtonsEdit[i].addMouseListener(this);
            songButtonsEdit[i].addMouseWheelListener(this);
            songButtonsEdit[i].setIcon(new ImageIcon(editReg));
            offset += 35;
         }
         showSongs();
      }
   }
   
   //Music playing methods
   
   private void play() throws UnsupportedAudioFileException, IOException, LineUnavailableException {
      if(currentFrame != null && status != "play" && currentFrame > 0) {
         resumeAudio();
      }
      if(songPath.equals("") && songs.length != 0) {
         audioInputStream = AudioSystem.getAudioInputStream(songs[0].getAbsoluteFile());
         songPath = songs[0].getPath();
         clip = AudioSystem.getClip();
         clip.open(audioInputStream);
         clip.start();
         status = "play";
      } else if(!songPath.equals("") && songs.length != 0) {
         audioInputStream = AudioSystem.getAudioInputStream(new File(songPath).getAbsoluteFile());
         clip = AudioSystem.getClip();
         clip.open(audioInputStream);
         clip.start();
         status = "play";
      } else {
         System.out.println("Error playing song");
      }
   }
   
   private void pause() {
      if(status.equals("paused")) {
         System.out.println("audio is already paused");
         return;
      }
      currentFrame = clip.getMicrosecondPosition();
      System.out.println(currentFrame);
      clip.stop();
      status = "paused";
   }
   
   private void resumeAudio() throws UnsupportedAudioFileException, IOException, LineUnavailableException {
      if(status.equals("play")) {
         System.out.println("Audio is already being played");
         return;
      }
      clip.close();
      resetAudioStream();
      System.out.println(currentFrame);
      clip.setMicrosecondPosition(currentFrame);
      status = "play";
      play();
   }
   
   private void restart() throws IOException, LineUnavailableException, UnsupportedAudioFileException {
      clip.stop();
      clip.close();
      resetAudioStream();
      currentFrame = 0L;
      clip.setMicrosecondPosition(0);
      play();
   }
   
   private void jump(long c) throws UnsupportedAudioFileException, IOException, LineUnavailableException  {
      if(c > 0 && c < clip.getMicrosecondLength()) {
         clip.stop();
         clip.close();
         resetAudioStream();
         currentFrame = c;
         clip.setMicrosecondPosition(c);
         play();
      }
   }
   
   private void resetAudioStream() throws UnsupportedAudioFileException, IOException, LineUnavailableException {
      System.out.println("yep");
      audioInputStream = AudioSystem.getAudioInputStream(new File(songPath));
      clip.open(audioInputStream);
   }
}