 public void startReading(){
        //thread read

        Runnable r1=()->{
            System.out.println("reader started");
    try{ 
            while(true){

                
              String msg= br.readLine();

              if(msg.equals("exit")){
                System.out.println("client terminated chat");
                break;
              }

              System.out.println("Client:"+ msg);
               

            }
    }catch(Exception e){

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