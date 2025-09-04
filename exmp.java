import javax.swing.*; // For JFrame, JLabel, JTextArea, JTextField
import java.awt.*;    // For Font
import java.io.*;
import java.awt.event.KeyEvent;     // For KeyEvent
import java.awt.event.KeyListener;  // For KeyListener
import java.net.*;
class Client extends JFrame{

    Socket socket;
    BufferedReader br;
    PrintWriter out;

    //Declare Components

    private JLabel heading=new JLabel("Client Area");
    private JTextArea messageArea=new JTextArea();
    private JTextField messageInput=new JTextField();

    private Font font=new Font("Roboto",Font.PLAIN,20);


    public Client(){
        try{
            System.out.println("Sending request to server");

            socket=new Socket("localhost",7777);
            System.out.println("connection done");

            br=new BufferedReader(new InputStreamReader(socket.getInputStream()));


            out=new PrintWriter(socket.getOutputStream());
            createGUI();
            handleEvents();
            
            startReading();
            startWriting();



        }catch(Exception e){
            e.printStackTrace();
        }


    }

public void handleEvents(){
    messageInput.addKeyListener(new KeyListener(){

        public void keyTyped(KeyEvent e){

        }

        public void keyPressed(KeyEvent e){

        }
        public void keyReleased(KeyEvent e){

            System.out.println("key releases"+e.getKeyCode());
            if(e.getKeyCode()==10){
               // System.out.println("You have pressed enter button");
                    String contentToSend=messageInput.getText();
                    messageArea.append("Me :"+contentToSend+"\n");
                    out.println(contentToSend);
                    out.flush();   
                    messageInput.setText("");   
                    messageInput.requestFocus();     
            }


        }




    });
}


    private void createGUI(){
        this.setTitle("Client Messager");
        this.setSize(600,600);
        this.setLocationRelativeTo(null);
        this.setDefaultCloseOperation(JFrame.EXIT_ON_CLOSE);

    //coding
    heading.setFont(font);
    messageArea.setFont(font);
    messageInput.setFont(font);
    heading.setIcon(new ImageIcon("img.jpg"));
    heading.setHorizontalTextPosition(SwingConstants.CENTER);
       heading.setVerticalTextPosition(SwingConstants.BOTTOM);
    
    heading.setHorizontalAlignment(SwingConstants.CENTER);
    heading.setBorder(BorderFactory.createEmptyBorder(20,20,20,20));
    

    this.setLayout(new BorderLayout());

    this.add(heading,BorderLayout.NORTH);
    this.add(messageArea,BorderLayout.CENTER);
    this.add(messageInput,BorderLayout.SOUTH);


        this.setVisible(true);
    }


      public void startReading(){
        //thread read

        Runnable r1=()->{
            System.out.println("reader started");
    try{ 
            while(true){

                
              String msg= br.readLine();

              if(msg.equals("exit")){
                System.out.println("client terminated chat");
                JOptionPane.showMessageDialog(this,"Server Terminated the chat");
                messageInput.setEnabled(false);
                
                socket.close();
                break;
              }

          //    System.out.println("Client:"+ msg);
          messageArea.append("server:"+msg+"\n");
               

            }
    }catch(Exception e){
        System.out.println("connection closed");

    }
        };
        new Thread(r1).start();

    }


    public void startWriting(){
        //thread for writing and send to client

        Runnable r2=()->{
            System.out.println("writer started");
    try{ 
            while(true){
                

                    BufferedReader br1=new BufferedReader(new InputStreamReader(System.in));
                    String content=br1.readLine();
                    out.println(content);
                    out.flush();

               

            }
    }catch(Exception e){
        
    }

        };
        new Thread(r2).start();
    }
    public static void main(String[] args){
        System.out.println("this is client");
        new Client();

    }



}