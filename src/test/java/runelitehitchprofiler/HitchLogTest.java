package runelitehitchprofiler;

import java.nio.file.Files;
import java.nio.file.Path;
import java.util.concurrent.TimeUnit;
import net.runelite.client.util.Filepath;
import org.junit.Rule;
import org.junit.Test;
import org.junit.rules.TemporaryFolder;
import static org.junit.Assert.*;

public class HitchLogTest
{
    @Rule public final TemporaryFolder folder = new TemporaryFolder();

    @Test public void firstRunSavesEventsAndReport() throws Exception
    {
        Path directory = folder.getRoot().toPath().resolve("new-install");
        HitchLog log = new HitchLog(Filepath.Unchecked.getRooted(directory));
        log.write(HitchLog.row("session",0L,"HITCH","LAND_LIKELY","60.0","","","false","first event"));
        log.close();

        Path events = directory.resolve("sailing-hitches.jsonl");
        Path report = directory.resolve("sailing-hitches.html");
        waitFor(report);
        assertTrue(log.status(), Files.exists(events));
        assertTrue(new String(Files.readAllBytes(events),"UTF-8").contains("first event"));
        assertTrue(log.status(), Files.exists(report));
        assertTrue(log.status(), log.status().startsWith("Logging active"));
    }

    private static void waitFor(Path file) throws InterruptedException
    {
        long deadline = System.nanoTime() + TimeUnit.SECONDS.toNanos(5);
        while (!Files.exists(file) && System.nanoTime() < deadline) Thread.sleep(10);
    }
}
