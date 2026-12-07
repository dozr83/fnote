package fnote2.deploy.service;

import fnote2.common.util.StringConst;
import fnote2.user.domain.entity.UserInfo;
import fnote2.user.domain.infrastructure.UserRepository;
import fnote2.user.domain.service.DeployService;
import fnote2.user.domain.service.UserService;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;

import java.io.IOException;


/**
 * Created by dozr83 on 2020/2/14.
 */
public class DeployServiceImpl implements DeployService {
    private static final Logger log = LoggerFactory.getLogger(DeployServiceImpl.class);
    private UserRepository userRepository;
    private UserService userService;

    @Override
    public boolean isSiteInit()  {
        return userRepository.getUserinfo(UserInfo.ADMIN_PIN) != null;
    }

    @Override
    public void installFlySite(String email) throws IOException {
        if (isSiteInit()) {
            return;
        }

        userService.regUser(UserInfo.ADMIN_PIN, email);
    }


    @Override
    public String getAdminEmail()  {
        var userInfo = userRepository.getUserinfo(UserInfo.ADMIN_PIN);
        if (null == userInfo) {
            return "";
        }
        return userInfo.getEmail();
    }


    @Override
    public void checkSiteDeploy() {
        log.info(StringConst.getConsoleTitle("fly ENV check"));
        System.out.println(("CHECK OS:" + System.getProperty("os.spaceName")));


    }

    public void setUserRepository(UserRepository userRepository) {
        this.userRepository = userRepository;
    }

    public void setUserService(UserService userService) {
        this.userService = userService;
    }

}
