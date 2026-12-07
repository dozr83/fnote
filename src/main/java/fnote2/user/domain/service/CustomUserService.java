package fnote2.user.domain.service;

import fnote2.user.domain.entity.UserConfig;

/**
 * @author dozr83
 */
public class CustomUserService extends UserServiceImpl {
    @Override
    public UserConfig getUserConfig(String pin) {
//        if ("testuser2".equals(pin)) {
//            pin = "testuser";
//        }
        return super.getUserConfig(pin);
    }
}
