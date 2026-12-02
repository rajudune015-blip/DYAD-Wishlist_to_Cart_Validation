package utils;

import org.apache.logging.log4j.LogManager;
import org.apache.logging.log4j.Logger;

import com.aventstack.extentreports.ExtentTest;

/** Writes a test step to both the Log4j2 log and the current Extent report entry. */
public final class TestLogger {

    private static final Logger LOG = LogManager.getLogger(TestLogger.class);

    private TestLogger() {
    }

    public static void step(String message) {
        LOG.info(message);
        ExtentTest test = ExtentManager.getTest();
        if (test != null) {
            test.info(message);
        }
    }
}
