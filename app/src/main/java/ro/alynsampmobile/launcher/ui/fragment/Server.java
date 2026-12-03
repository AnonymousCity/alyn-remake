package ro.alynsampmobile.launcher;

public class Server {
    public String name, ip;
    public int port, players, maxPlayers;
    public boolean online;

    public Server(String name, String ip, int port) {
        this.name = name; this.ip = ip; this.port = port;
    }
}
