public class Starter{
    private Thread thread;

    public Starter(Runnable r, int threads) {
        this.thread = new Thread(r);
        this.thread.start();
    }

    public Thread getThread() {
        return thread;
    }
}
