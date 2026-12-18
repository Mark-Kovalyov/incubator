package org.example;

import com.frostwire.jlibtorrent.AlertListener;
import com.frostwire.jlibtorrent.AddTorrentParams;
import com.frostwire.jlibtorrent.SessionManager;
import com.frostwire.jlibtorrent.TorrentHandle;
import com.frostwire.jlibtorrent.TorrentInfo;
import com.frostwire.jlibtorrent.alerts.MetadataReceivedAlert;
import com.frostwire.jlibtorrent.alerts.StateUpdateAlert;

import java.io.File;
import java.io.FileOutputStream;
import java.io.OutputStream;
import java.util.concurrent.CountDownLatch;
import java.util.concurrent.TimeUnit;

public class DHTSearchDemo {

    public static void main(String[] args) throws Exception {

        String magnet = "magnet:?xt=urn:btih:C5B23FCB94AC91DF4E3180D6B78292A477BA2F3C";


        String[] extraTrackers = {
                "udp://tracker.openbittorrent.com:80/announce",
                "udp://tracker.opentrackr.org:1337/announce"
        };

        SessionManager s = new SessionManager();
        s.start(); // starts libtorrent session (DHT, etc.)

        CountDownLatch latch = new CountDownLatch(1);

        s.addListener(new AlertListener() {
            @Override
            public int[] types() {
                return null;
            }

            @Override
            public void alert(com.frostwire.jlibtorrent.alerts.Alert<?> alert) {
                if (alert instanceof MetadataReceivedAlert) {
                    MetadataReceivedAlert m = (MetadataReceivedAlert) alert;
                    TorrentHandle th = m.handle();
                    TorrentInfo ti = th.torrentFile();
                    if (ti != null) {
                        try {
                            OutputStream out = new FileOutputStream(ti.name() + ".torrent");
                            byte[] bencodded = ti.bencode();
                            out.write(bencodded);
                            out.close();
                            System.out.println("Saved: " + ti.name());
                        } catch (Exception ex) {
                            System.out.println(ex);
                        }
                        latch.countDown();
                    }
                }
                if (alert instanceof StateUpdateAlert) {
                    // optional: monitor state updates
                }
            }
        });

        AddTorrentParams p = AddTorrentParams.parseMagnetUri(magnet);

        for (String tr : extraTrackers) {
            System.out.println("Do something tracker " + tr);
        }

        //p.setSavePath(new File(".").getAbsolutePath()); // required by some versions

        //TorrentHandle th = s.addTorrent(p);

        // Wait for metadata (timeout after e.g. 2 minutes)
        if (!latch.await(2, TimeUnit.MINUTES)) {
            System.err.println("Metadata not received within timeout.");
        }

        // cleanup
        s.stop();
    }

}


