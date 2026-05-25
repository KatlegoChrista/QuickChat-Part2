package com.mycompany.part2poeprog1a;


import javax.swing.*;
import java.util.*;
import java.io.FileWriter;
import java.io.IOException;

public class Part2POEprog1A {
    
    static String registeredUsername;
    static String registeredPassword;
    static String registeredPhone;
    static int totalMessagesSent = 0;
    static int messageNumber = 0;

    public static void main(String[] args) {
         String[] Option = {"Register"}; 
                
       //Display a Welcome message to user before app registration//
     JOptionPane.showOptionDialog(null, "Welcome to QuickChat App!" + "\nPlease press the button below to register.",
             "QuickChat",
             JOptionPane.DEFAULT_OPTION,
             JOptionPane.INFORMATION_MESSAGE,
             null,
             Option,
             0);
     registerUser();
     
     if(loginUser()){
          JOptionPane.showMessageDialog(null, "Login successful. \nRedirecting to QuickChat...");
          
          runMessageSystem();
    } 
      else{
         JOptionPane.showMessageDialog(null, "Login failed. Exiting app");  
      }
    }
    
     //Registration
    public static void registerUser(){
        boolean valid = false;
        
        while(!valid){
            //validate username  
             registeredUsername = JOptionPane.showInputDialog("Create a username: (must contain _ and 5 chars max) ");
             if(!(registeredUsername.contains("_") && registeredUsername.length() <=5)) {
                 JOptionPane.showMessageDialog(null, "Invalid username.");
                 continue;
             }
             
             //validate password
             registeredPassword = JOptionPane.showInputDialog("Create a password: (1 Capital, 1 num, 8+ chars)");
             if(!registeredPassword.matches("^(?=.*[A-Z])(?=.*\\d)(?=.*[@#$%^&+=!]).{8,}$")){
                 JOptionPane.showMessageDialog(null, "Invalid password.");
                 continue;
             }
                 
             //validate phone number
             registeredPhone = JOptionPane.showInputDialog("Enter your cellphone number (+27********): ");
             if(!registeredPhone.matches("^\\+27[6-8]\\d{8}$")){
            JOptionPane.showMessageDialog(null, "Invalid cellphone number.");
            continue;
        }
                        
        String[] Option = {"Login"}; 
        JOptionPane.showOptionDialog(null, "You are now registered! Proceed to login",
             "Registered successfully",
             JOptionPane.DEFAULT_OPTION,
             JOptionPane.INFORMATION_MESSAGE,
             null,
             Option,
             0);
  
     valid = true;
     
        }
    }
    
    //To check if credentials match
    public static boolean loginUser(){
        String userName = JOptionPane.showInputDialog("login \nEnter your username:");
        String password = JOptionPane.showInputDialog("Enter your password:");
        
     /* 
     to prevent code from crashing incase no value is entered 
     */   
    if (userName == null || password == null) {
        return false;
    }
        return registeredUsername != null &&registeredPassword != null && 
               userName.equals(registeredUsername) && password.equals(registeredPassword);
    }


//Main menu for chat
public static void runMessageSystem(){
    boolean keepRunning = true;
    
    while (keepRunning) {
      String[] options = {"Send Messages", "Coming Soon", "Quit"};
      int choice = JOptionPane.showOptionDialog(null,
              "Choose an option:",
              "Main menu",
              JOptionPane.DEFAULT_OPTION,
              JOptionPane.INFORMATION_MESSAGE,
              null,
              options,
              options[0]);
    
       switch(choice) {
           case 0 -> sendMessages();
           case 1 -> JOptionPane.showMessageDialog(null,"Coming Soon.");
           case 2 -> {
               keepRunning = false;
               JOptionPane.showMessageDialog(null, "Hope to see you again.\nGoodbye!");
           }
       }   
    }   
}

public static void sendMessages(){
    int count= Integer.parseInt(JOptionPane.showInputDialog("How many messages would you like to send?"));
    
   for (int i=0; i< count; i++){
       messageNumber++;
       String messageID = generateMessageID();
       //validate recipient's number
       String recipient = JOptionPane.showInputDialog("Enter recipient number (+27...)");
       if (!recipient.matches("^\\+27[6-8]\\d{8}$")){
           JOptionPane.showMessageDialog(null, "Invalid number");
           i--;
           continue;
       }
       
       //limit messages to 250 characters
       String message = JOptionPane.showInputDialog("Type message(max 250 characters):");
       if (message.length() > 250){
           JOptionPane.showMessageDialog(null, "Message too long by " + (message.length() - 250) + " characters.");
           i--;
           continue;
       }
       
       String hash = generateMessageHash(messageID, messageNumber, message);
   
       //Options for user to choose what to do with the message
       String[] actions = {"Send", "Disregard", "Store"};
       int action = JOptionPane.showOptionDialog(null, 
               "What would you like to do?",
               "Message Options",
               JOptionPane.DEFAULT_OPTION,
               JOptionPane.INFORMATION_MESSAGE,
               null,
               actions,
               actions[0]);
       
       switch (action){
           case 0 -> {
               totalMessagesSent++;
               displayMessageDetails(messageID, hash, recipient, message);
               JOptionPane.showMessageDialog(null, "Message successfully sent.");
           }
           case 1 -> JOptionPane.showMessageDialog(null, "Message disregarded.");
           case 2 -> {
               writeMessageToJSON(messageID, hash, recipient, message);
               JOptionPane.showMessageDialog(null, "Message stored.");
           }
       }   
   }
    JOptionPane.showMessageDialog(null, "Total messages sent: " + totalMessagesSent);
}
   //generate random 10-digit message ID
   public static String generateMessageID(){
       return String.format("%010d", new Random().nextInt(1_000_000_000));
   }
   
    //create a sample hash for each message
   public static String generateMessageHash(String id, int num, String msg){
       String[] words = msg.trim().split(" ");
       String first = words[0];
       String last = words[words.length - 1];
       return (id.substring(0, 2) + ":" + num + ":" + first + last).toUpperCase();
   }
   
   //display message details
   public static void displayMessageDetails(String id, String hash, String recipient, String message){
       JOptionPane.showMessageDialog(null,
               "Message ID: " + id +
                       "\nHash: " + hash +
                       "\nRecipient: " + recipient +
                       "\nMessage: " + message
       );
   }
   
   public static void writeMessageToJSON(String messageID, String hash, String recipient, String message){
       StringBuilder jsonEntry = new StringBuilder();
       jsonEntry.append("{\n");
       jsonEntry.append(" \"MessageID\": \"").append(messageID).append("\",\n");
       jsonEntry.append(" \"MessageHash\": \"").append(hash).append("\",\n");
       jsonEntry.append(" \"Recipient\": \"").append(recipient).append("\",\n");
       jsonEntry.append(" \"Message\": \"").append(message.replace("\"","\\\"")).append("\"\n");
       jsonEntry.append("},\n");
       
       try (FileWriter file = new FileWriter("Jsonnew.json", true)){
           file.write(jsonEntry.toString());
       } catch (IOException e){
           JOptionPane.showMessageDialog(null, "Error writing file: " + e.getMessage());
       }
   }
}