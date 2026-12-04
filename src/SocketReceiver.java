import java.io.DataInputStream;
import java.io.EOFException;
import java.io.IOException;
import java.net.Socket;
import java.util.Objects;
import java.util.function.IntConsumer;

public final class SocketReceiver implements AutoCloseable {
    private final Socket socket;
    private final DataInputStream input;
    private final IntConsumer consumer;
    private Thread thread;

    public SocketReceiver(String host, int port, IntConsumer consumer) throws IOException {
        this.consumer = Objects.requireNonNull(consumer);
        socket = new Socket(host, port);
        try {
            input = new DataInputStream(socket.getInputStream());
        } catch (IOException e) {
            try {
                socket.close();
            } catch (IOException ex) {
                e.addSuppressed(ex);
            }
            throw e;
        }
    }

    public synchronized void begin(){
        if(!(thread == null) || socket.isClosed())
            throw new IllegalStateException("Receiver cannot be started");
        thread = new Thread(this::run);
        thread.start();
    }

    private void run(){
        try{
            while(!socket.isClosed()){
                int value = input.readInt();
                IO.println("data received " + value);
                consumer.accept(value);
            }
        } catch (EOFException e){
            System.out.println("Server closed the connection");
        } catch (IOException e){
            if(!socket.isClosed())
                e.printStackTrace();
        } finally {
            try {
                this.close();
            } catch (IOException e) {
                e.printStackTrace();
            }
        }
    }
    @Override
    public synchronized void close() throws IOException {
        socket.close();


    }


}
