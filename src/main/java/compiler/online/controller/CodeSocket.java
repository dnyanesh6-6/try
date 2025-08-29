package compiler.online.controller;

import jakarta.websocket.*;
import jakarta.websocket.server.ServerEndpoint;
import java.io.*;

@ServerEndpoint("/CodeSocket")
public class CodeSocket
{
  // static int i=0;
    private Process process;

    @OnOpen
    public void onOpen(Session session)
    {
        System.out.println("✅ Client connected: " + session.getId());

    }

    @OnMessage
    public void onMessage(String message, Session session)
    {
        try
        {

            if (message.startsWith("RUN:"))
            {

                System.out.println("Received RUN request");
                String code = message.substring(4).trim();

                // Save code to Main.java
                try (FileWriter fw = new FileWriter("Main.java"))
                {
                    fw.write(code);
                }

                // Compile====>
                Process compile = new ProcessBuilder("javac", "Main.java").start();
                int compileExit = compile.waitFor();

                if (compileExit != 0)
                {
                    // Send compilation errors
                    try (BufferedReader errReader = new BufferedReader(new InputStreamReader(compile.getErrorStream())))
                    {
                        String errLine;
                        while ((errLine = errReader.readLine()) != null)
                        {
                            session.getBasicRemote().sendText(errLine+"\n");
                        }
                    }
                    return; // stop here if compilation failed
                }

                // Run Java program only if compilation succeeded
                process = new ProcessBuilder("java", "Main").start();

                // Start reading stdout
                new Thread(() -> readStream(process.getInputStream(), session, false)).start();
                // Start reading stderr
                new Thread(() -> readStream(process.getErrorStream(), session, true)).start();
            }
            else if (message.startsWith("INPUT:") && process.isAlive())
            {
                String input = message.substring(6);
                if (process != null)
                {
                    OutputStream os = process.getOutputStream();
                    os.write((input + "\n").getBytes());
                    os.flush();
                }
            }
        } catch (Exception e)
        {
            e.printStackTrace();
        }
    }

    @OnClose
    public void onClose(Session session)
    {
        System.out.println("❌ Client disconnected: " + session.getId());
    }

    @OnError
    public void onError(Session session, Throwable throwable)
    {
        System.err.println("⚠️ Error with client " + session.getId() + ":" + throwable.getMessage());
    }

    private void readStream(InputStream inputStream, Session session, boolean isError)
    {
        try (BufferedReader reader = new BufferedReader(new InputStreamReader(inputStream)))
        {
            String line;
            while ((line = reader.readLine()) != null)
            {
                if (session.isOpen())
                {
                    session.getBasicRemote().sendText(line);
                }
            }
            // only send termination after process finishes reading
            if (session.isOpen() && !isError)
            {
               session.getBasicRemote().sendText("process terminated");
            }
        } catch (IOException e)
        {
            System.err.println("Stream read error: " + e.getMessage());
        }
    }
}




