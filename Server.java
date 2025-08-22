
import java.io.*;
import java.net.*;

public class Server {
    public static void main(String[] args) throws IOException {
        final int PORT = 5000;
        ServerSocket serverSocket = new ServerSocket(PORT);
        System.out.println("Server started, waiting for client...");

        Socket clientSocket = serverSocket.accept();
        System.out.println("Client connected.");

        InputStream in = clientSocket.getInputStream();
        OutputStream out = clientSocket.getOutputStream();

        byte[] buffer = new byte[5]; 
        int seq = 0;

        while (true) {
            int bytesRead = 0;
            while (bytesRead < 5) {
                int result = in.read(buffer, bytesRead, 5 - bytesRead);
                if (result == -1) {
                    // End of stream
                    System.out.println("Client disconnected.");
                    clientSocket.close();
                    serverSocket.close();
                    return;
                }
                bytesRead += result;
            }

            System.out.println("Received packet #" + seq + ": " + new String(buffer));

            // Send ACK (just sequence number as a string)
            String ack = Integer.toString(seq);
            out.write(ack.getBytes());
            out.flush();
            System.out.println("Sent ACK for packet #" + seq);

            seq++;
        }
    }
}
