package fnote2.common.http;

import jakarta.servlet.http.HttpServletRequest;
import jakarta.servlet.http.HttpServletResponse;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;

import java.io.PrintWriter;

/**
 * @author dozr83
 */
@FunctionalInterface
public interface AjaxSend {
    static final Logger log = LoggerFactory.getLogger(AjaxSend.class);

    default public void doAjax(HttpServletRequest req, HttpServletResponse resp) {
        PrintWriter writer = WebUtil.getPrintWriter(resp);
        try {
            if (!"XMLHttpRequest".equals(req.getHeader("X-Requested-With"))) {
                throw new IllegalStateException("not Ajax Request");
            }
            writer.write(this.getAjaxPrintStr());
        } catch (Exception e) {
            writer.write(e.getMessage());
        } finally {
            if (null != writer) {
                writer.close();
            }
        }

    }

    public abstract String getAjaxPrintStr();

}
