package mkovalev.airflow.v1;

import mkovalev.airflow.entities.Creds;
import org.apache.hc.client5.http.impl.classic.CloseableHttpClient;

import java.time.Duration;

public class DagExecutorThread implements Runnable {

    private final Creds creds;
    private final String dagId;
    private int state=0;

    private CloseableHttpClient httpclient;

    private static void safeSleep(Duration d) {
        try {
            Thread.sleep(d);
        } catch (InterruptedException e) {
            Thread.currentThread().interrupt();
        }
    }

    public DagExecutorThread(Creds creds, String dagId) {
        this.creds = creds;
        this.dagId = dagId;
    }

    public synchronized String currentStatus() {

        return "";
    }

    @Override
    public void run() {
        callExec();
        waitForCompletion();
    }

    public void callExec() {

    }

    public void waitForCompletion() {
        while(true) {
            safeSleep(Duration.ofSeconds(3));

        }
    }


}
