////
//package compiler.online.controller;
//
//import jakarta.servlet.ServletException;
//import jakarta.servlet.annotation.WebServlet;
//import jakarta.servlet.http.HttpServlet;
//import jakarta.servlet.http.HttpServletRequest;
//import jakarta.servlet.http.HttpServletResponse;
//import java.io.*;
//
//@WebServlet({"/Compiler", "/codeEditor"})
//public class Compiler extends HttpServlet
//{
//    private static final long serialVersionUID = 1L;
//
//    @Override
//    protected void doPost(HttpServletRequest req, HttpServletResponse resp)throws ServletException, IOException
//    {
//        resp.setContentType("text/plain; charset=UTF-8");
//
//        String code = req.getParameter("code");
//
//        if (code == null || code.trim().isEmpty())
//        {
//            resp.getWriter().println("Error: No code received.");
//            return;
//        }
//
//        //file and directory creating for storing the code
//         String className = "Main";
//        File tempDir = new File(System.getProperty("java.io.tmpdir"));
//        File sourceFile = new File(tempDir, className + ".java");
//        FileWriter fw = new FileWriter(sourceFile);
//        // 1) Write the Java source to a temp file
//        try
//        {
//            fw.write(code);
//        }
//        catch(IOException e)
//        {
//            resp.getWriter().println("Error writing source file: " + e.getMessage());
//            return;
//        }
//        finally
//        {
//           fw.close();
//        }
//
//        // 2) Compile with javac
//        ProcessBuilder compile = new ProcessBuilder("javac",sourceFile.getAbsolutePath());
//        compile.directory(tempDir);
//        compile.redirectErrorStream(true);
//        Process compileProc;
//
//        //for reading output and errors too;
//        BufferedReader compReader;
//
//
//        try
//        {
//            compileProc = compile.start();
//
//            // Print compile output/errors
//            compReader = new BufferedReader(new InputStreamReader(compileProc.getInputStream()));
//            String line;
//            while ((line = compReader.readLine()) != null)
//            {
//                resp.getWriter().println(line);
//            }
//            compileProc.waitFor();
//
//            if (compileProc.exitValue() != 0)
//            {
//                // Compilation failed; errors already printed
//                return;
//            }
//
//
//        }
//        catch (IOException e)
//        {
//            resp.getWriter().println("Error starting javac: " + e.getMessage());
//            return;
//        }
//        catch (InterruptedException e)
//        {
//            Thread.currentThread().interrupt();
//            resp.getWriter().println("Compilation interrupted.");
//            return;
//        }
//
//
//
//        // 3) Run the compiled class
//        ProcessBuilder runPb = new ProcessBuilder("java","-cp", tempDir.getAbsolutePath(),className);
//        runPb.directory(tempDir);
//        runPb.redirectErrorStream(true);
//        Process runProc;
//
//        BufferedReader runReader;
//        try
//        {
//            runProc = runPb.start();
//
//
//            // 4) Capture and return program output
//            runReader = new BufferedReader(new InputStreamReader(runProc.getInputStream()));
//            String line;
//            while ((line = runReader.readLine()) != null)
//            {
//                if(line.startsWith("NOTE: Picked up JDK_JAVA_OPTIONS:"))
//                {
//                    continue;
//                }
//                resp.getWriter().println(line.trim());
//            }
//                runProc.waitFor();
//
//
//        } catch (IOException e)
//        {
//            resp.getWriter().println("Error starting program: " + e.getMessage());
//            return;
//        }
//        catch (InterruptedException e)
//        {
//            Thread.currentThread().interrupt();
//            resp.getWriter().println("Execution interrupted.");
//        }
//        // 5) Cleanup
//        sourceFile.delete();
//        resp.getWriter().close();
//    }
//}
//
//
//
//
//
//
//
//
//
//
//
//
//
//
//
//
//
//
//
//
//
//
////==========================================================================================================
////
////import compiler.online.model.CodeExecutor;
////import jakarta.servlet.annotation.WebServlet;
////import jakarta.servlet.http.HttpServlet;
////import jakarta.servlet.http.HttpServletRequest;
////import jakarta.servlet.http.HttpServletResponse;
////
////import java.io.IOException;
////
////@WebServlet("/Compiler")
////public class Compiler extends HttpServlet {
////    @Override
////    protected void doPost(HttpServletRequest req, HttpServletResponse resp) throws IOException {
////        String code = req.getParameter("code");
////        if (code == null || code.isBlank()) {
////            resp.getWriter().println("No code provided");
////            return;
////        }
////
////        // For HTTP, we can pass null for Session and print to response instead
////        resp.setContentType("text/plain; charset=UTF-8");
////        new CodeExecutor().runCode(code, null); // will need a variant that writes to Writer instead of Session
////    }
////}
