package fnote2.common.http;

import org.slf4j.Logger;
import org.slf4j.LoggerFactory;

import jakarta.servlet.http.HttpServletRequest;
import jakarta.servlet.http.HttpServletResponse;
import java.io.PrintWriter;

/**
 * @author dozr83
 */
@FunctionalInterface
public interface FetchSend {
    static final Logger log = LoggerFactory.getLogger(FetchSend.class);

    default public void doAjax(HttpServletRequest req, HttpServletResponse resp) {
        PrintWriter writer = WebUtil.getPrintWriter(resp);
        try {
            writer.write(this.getAjaxPrintStr());
        } catch (Exception e) {
            log.error("doAjaxError",e);
            writer.write(e.getMessage());
        } finally {
            if (null != writer) {
                writer.close();
            }
        }

    }


    public abstract String getAjaxPrintStr();
}
