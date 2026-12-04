import java.io.DataOutputStream;
import java.io.IOException;
import java.net.ServerSocket;
import java.net.Socket;
import java.util.List;
import java.util.concurrent.CopyOnWriteArrayList;

public final class SocketCommunication implements Runnable, AutoCloseable{
    private static SocketCommunication instance;
    private final ServerSocket serverSocket;
    private final List<Socket> viewers;
    private Thread thread;

    private SocketCommunication(int port) throws IOException {
        serverSocket = new ServerSocket(port);
        viewers = new CopyOnWriteArrayList<>();
    }

    public static synchronized SocketCommunication getInstance(int port) throws IOException{
        if(instance == null)
            instance = new SocketCommunication(port);
        else {
            if (port != instance.serverSocket.getLocalPort())
                throw new IllegalStateException("Server already configured");
        }
        return instance;
    }

    public synchronized void begin(){
        if(thread != null || serverSocket.isClosed())
            throw new IllegalStateException("Server cannot be started");
        thread = new Thread(this);
        thread.start();
    }

    private synchronized void addSocket(Socket socket){
        viewers.add(socket);
    }

    private synchronized void removeSocket(Socket socket){
        viewers.remove(socket);
    }

    private void closeSocket(Socket socket) throws IOException {
        socket.close();
    }

    @Override
    public void run(){
        try {
            while(!serverSocket.isClosed()) {
                addSocket(serverSocket.accept());
            }
        } catch(IOException e){
            e.printStackTrace();
        }
    }

    public void publishData(int value) throws IOException {
        for(Socket socket : viewers){
            try {
                DataOutputStream dos = new DataOutputStream(socket.getOutputStream());
                dos.writeInt(value);
            } catch (IOException e) {
                removeSocket(socket);
                closeSocket(socket);
            }
        }
    }

    @Override
    public synchronized void close() throws IOException {
        try{
            serverSocket.close();
        } finally {
            for(Socket socket : viewers){
                closeSocket(socket);
            }
            viewers.clear();
        }
    }


}
