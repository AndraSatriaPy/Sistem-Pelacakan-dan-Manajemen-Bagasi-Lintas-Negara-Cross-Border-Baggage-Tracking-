import javax.swing.SwingUtilities;

public class SimulasiTransitThread extends Thread {
    private final Bagasi bagasi;
    private final Runnable onProgressUpdate;
    private final Runnable onSelesai;

    public SimulasiTransitThread(Bagasi bagasi, Runnable onProgressUpdate, Runnable onSelesai) {
        super("Thread-Transit-" + bagasi.getIdTag());
        this.bagasi = bagasi;
        this.onProgressUpdate = onProgressUpdate;
        this.onSelesai = onSelesai;
    }

    @Override
    public void run() {
        try {
            // Terus maju ke pos berikutnya sampai mencapai Conveyor Belt Bandara Tujuan
            while (bagasi.lanjutTahapBerikutnya()) {
                SwingUtilities.invokeLater(onProgressUpdate);
                Thread.sleep(2500); // Simulasi jeda pemrosesan antar checkpoint (2,5 detik)
            }
            SwingUtilities.invokeLater(onSelesai);
        } catch (InterruptedException e) {
            Thread.currentThread().interrupt();
        }
    }
}