package fnote2.user.domain.service;

import java.io.IOException;

/**
 * @author dozr83
 */
public interface DeployService {
    boolean isSiteInit() ;

    void installFlySite(String email) throws IOException;


    String getAdminEmail() ;

    void checkSiteDeploy();
}
