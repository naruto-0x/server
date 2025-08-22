
import java.io.*;
import java.net.*;

public class client {
    public static void main(String[] args) throws IOException {
        final String SERVER_IP = "localhost";
        final int PORT = 5000;

        Socket socket = new Socket(SERVER_IP, PORT);
        System.out.println("Connected to server.");

        OutputStream out = socket.getOutputStream();
        InputStream in = socket.getInputStream();

        String message = "HelloWorldThisIsStopAndWaitProtocolDemo";
        byte[] data = message.getBytes();

        int seq = 0;
        int chunkSize = 5;
        int totalChunks = (data.length + chunkSize - 1) / chunkSize;

        byte[] ackBuffer = new byte[2]; // to read ACK

        while (seq < totalChunks) {
            int start = seq * chunkSize;
            int end = Math.min(start + chunkSize, data.length);

            byte[] packet = new byte[end - start];
            System.arraycopy(data, start, packet, 0, end - start);

            System.out.println("Sending packet #" + seq + ": " + new String(packet));

            out.write(packet);
            out.flush();

            // Wait for ACK
            int bytesRead = in.read(ackBuffer);
            String ack = new String(ackBuffer, 0, bytesRead);
            if (ack.equals(Integer.toString(seq))) {
                System.out.println("Received ACK for packet #" + ack);
                seq++;
            } else {
                System.out.println("Unexpected ACK: " + ack + ", resending packet");
                // Could implement retransmission here, but skipping for simplicity
            }
        }

        System.out.println("All packets sent successfully.");

        socket.close();
    }
}

