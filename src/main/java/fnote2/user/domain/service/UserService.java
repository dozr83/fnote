package fnote2.user.domain.service;

import fnote2.domain.config.FlyConfig;
import fnote2.user.domain.entity.LoginUser;
import fnote2.user.domain.entity.UserConfig;
import fnote2.user.domain.entity.UserInfo;
import org.apache.commons.lang3.StringUtils;

import java.io.IOException;
import java.util.Arrays;
import java.util.Map;

/**
 * Created by dozr83 on 2020/2/5.
 */
public interface UserService {
    void regUser(String pin, String email) throws IOException;

    void updateEmail(String pin, String email) ;

    void updateUserConfig(String pin, UserConfig userConfig, Map<String, String> extMap) ;


    void updateExtMapConfig(String pin, Map<String, String> extMap) ;

    void updateUserCryptPass(String pin, String CryptPass) ;

    UserInfo getUserinfo(String pin) ;

    static boolean isAdmin(String pin) {
        if (StringUtils.isEmpty(pin)) {
            return false;
        }
        return pin.equals("admin") || inAdminPins(pin);
    }

    //adminPins 配置的管理员账号（逗号分隔），USER+ADMIN 双角色
    static boolean inAdminPins(String pin) {
        if (StringUtils.isEmpty(FlyConfig.adminPins)) {
            return false;
        }
        return Arrays.stream(FlyConfig.adminPins.split(","))
                .map(String::trim)
                .anyMatch(pin::equals);
    }

    static boolean isRole(String pin, LoginUser.Role role) {
        if (isAdmin(pin)) {
            return LoginUser.Role.ADMIN.equals(role);
        } else {
            return LoginUser.Role.USER.equals(role);
        }
    }
    static LoginUser.Role getRole(String pin) {
        if (isAdmin(pin)) {
            return LoginUser.Role.ADMIN;
        } else {
            return LoginUser.Role.USER;
        }
    }

    /**
     * 用户角色（逗号分隔多值）：adminPins 配置的账号拥有 USER+ADMIN 双角色，admin 仅 ADMIN，其余 USER。
     * 用于菜单/卡片按角色过滤。
     */
    static String getRoles(String pin) {
        if (StringUtils.isEmpty(pin)) {
            return "";
        }
        if (inAdminPins(pin)) {
            return "USER,ADMIN";
        }
        if (isAdmin(pin)) {
            return "ADMIN";
        }
        return "USER";
    }
    UserConfig getUserConfig(String pin) ;
}
