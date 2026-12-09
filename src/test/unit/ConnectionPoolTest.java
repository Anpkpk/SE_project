package test.unit;

import java.util.ArrayList;
import java.util.List;
import java.util.concurrent.Callable;
import java.util.concurrent.ExecutorService;
import java.util.concurrent.Executors;
import java.util.concurrent.Future;
import java.util.concurrent.TimeUnit;
import org.junit.Assert;
import org.junit.Test;
import dao.DAO;
import dao.RoomDAO;
import model.Room;

public class ConnectionPoolTest extends DaoTestSupport {

    @Test
    public void testConnectionsAreReturnedToPool() {
        // Far more calls than the pool size (10): any leaked connection would exhaust the pool and time out
        RoomDAO rd = new RoomDAO();
        for (int i = 0; i < 100; i++) {
            Assert.assertFalse(rd.searchRoom("10").isEmpty());
        }
    }

    @Test
    public void testConcurrentQueriesFromManyThreads() throws Exception {
        ExecutorService pool = Executors.newFixedThreadPool(20);
        try {
            List<Callable<ArrayList<Room>>> tasks = new ArrayList<Callable<ArrayList<Room>>>();
            for (int i = 0; i < 60; i++) {
                tasks.add(() -> new RoomDAO().searchRoom("10"));
            }
            List<Future<ArrayList<Room>>> results = pool.invokeAll(tasks, 30, TimeUnit.SECONDS);
            int expected = new RoomDAO().searchRoom("10").size();
            for (Future<ArrayList<Room>> f : results) {
                Assert.assertEquals(expected, f.get().size());
            }
        } finally {
            pool.shutdownNow();
        }
    }

    @Test
    public void testTransactionIsBoundToCurrentThreadOnly() throws Exception {
        runInRollbackTransaction(() -> {
            RoomDAO rd = new RoomDAO();
            Room room = rd.searchRoom("102").get(0);
            room.setDes("uncommitted change");
            Assert.assertTrue(rd.updateRoom(room));

            // Same thread sees its own uncommitted change
            Assert.assertEquals("uncommitted change", rd.searchRoom("102").get(0).getDes());

            // Another thread uses its own pooled connection and must not see it
            ExecutorService other = Executors.newSingleThreadExecutor();
            try {
                String seenByOther = other.submit(() -> new RoomDAO().searchRoom("102").get(0).getDes()).get();
                Assert.assertNotEquals("uncommitted change", seenByOther);
            } finally {
                other.shutdownNow();
            }
        });
        Assert.assertNull(DAO.currentTransactionConnection());
    }
}
