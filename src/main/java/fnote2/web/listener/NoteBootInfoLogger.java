package fnote2.web.listener;

import fnote2.application.git.GitUtil;
import fnote2.common.util.IpUtil;
import fnote2.common.util.LogUtil;
import fnote2.common.PathService;
import fnote2.common.util.RepositoryException;
import fnote2.domain.config.FlyConfig;
import fnote2.user.domain.entity.IUserInfo;
import fnote2.user.domain.infrastructure.UserRepository;
import fnote2.user.listener.BootInfoLogger;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.context.ApplicationListener;
import org.springframework.context.event.ContextRefreshedEvent;
import org.springframework.util.CollectionUtils;

import java.util.List;

/**
 * @author dozr83 12/19/2020
 */
public class NoteBootInfoLogger extends BootInfoLogger implements ApplicationListener<ContextRefreshedEvent> {
    static final Logger log = LoggerFactory.getLogger(GitUtil.class);
    private PathService pathService;
    private UserRepository userRepository;

    @Override
    public void onApplicationEvent(ContextRefreshedEvent contextRefreshedEvent) {
        if (contextRefreshedEvent.getApplicationContext().getParent() == null) {//保证只执行一次
            //启动的时候打印程序相关目录
            int size = 50;
            LogUtil.out("NoteBootInfoLogger", "start log", size);
            IpUtil.getLocalIPList().forEach(ip -> LogUtil.out("ip:", ip, size));
            LogUtil.out("profile:", FlyConfig.profile, size);
            LogUtil.out("OnLine:", FlyConfig.onLine, size);
            LogUtil.out("RootDir:", pathService.getRootDir(), size);
            LogUtil.out("ConfigDir:", pathService.getConfigDir(), size);

            try {
                List<IUserInfo> userInfos = userRepository.findAllUserInfo();
                if (CollectionUtils.isEmpty(userInfos)) {
                    LogUtil.out("no user exist:", "config wrong!!!!!", size);
                } else {
                    userInfos.forEach(iUserInfo -> {
                        LogUtil.out(iUserInfo.getPin() + "'UserDir:", pathService.getUserDir(iUserInfo.getPin()), size);
                    });
                }

            } catch (RepositoryException e) {
                throw new RuntimeException(e);
            }
            LogUtil.out("NoteBootInfoLogger", "end log", size);
        }
    }

    public void setPathService(PathService pathService) {
        this.pathService = pathService;
    }

    public void setUserRepository(UserRepository userRepository) {
        this.userRepository = userRepository;
    }
}
