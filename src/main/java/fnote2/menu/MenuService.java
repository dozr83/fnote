package fnote2.menu;

import fnote2.common.domain.IExtMap;
import org.springframework.expression.EvaluationContext;
import org.springframework.expression.spel.standard.SpelExpressionParser;
import org.springframework.expression.spel.support.StandardEvaluationContext;

import java.util.Arrays;
import java.util.HashMap;
import java.util.List;
import java.util.Map;
import java.util.Set;
import java.util.stream.Collectors;

/**
 * Created by dozr83 on 2021/11/8
 */
public class MenuService {
    private List<MenuItemConfig> menuItems;
    private List<String> contextVariables;

    private static final SpelExpressionParser parser = new SpelExpressionParser();

    /**
     * 渲染菜单需要的上下文信息
     */
    public static class MenuContext implements IExtMap<MenuContext> {
        Map<String, String> contentMap = new HashMap<>();


        @Override
        public Map<String, String> getExtMap() {
            return contentMap;
        }

        public MenuContext setExtMap(Map<String, String> extMap) {
            this.contentMap = extMap;
            return this;
        }
    }

    boolean validateRole(MenuItemConfig item, MenuContext menuContext) {
        String roleStr = menuContext.getExtStringValue("role");
        if (roleStr == null || roleStr.isEmpty()) {
            return false;
        }
        // 用户角色支持逗号分隔多值（如 "USER,ADMIN"），任一匹配即通过
        Set<String> userRoles = Arrays.stream(roleStr.split(","))
                .map(String::trim).collect(Collectors.toSet());
        for (String r : item.roles) {
            if (userRoles.contains(r)) {
                return true;
            }
        }
        return false;
    }

    public Menu getMenu(MenuContext menuContext) {
        Menu menu = new Menu();
        if (!menuContext.getExtBooleanValue("isLogin")) {
            return menu;
        }
        
        if (menuItems != null) {
            for (MenuItemConfig menuItem : menuItems) {
                processMenuItem(menu, menuItem, menuContext);
            }
        }

        menu.showDownMenu = true;
        return menu;
    }

    private void processMenuItem(Menu menu, MenuItemConfig menuItem, MenuContext menuContext) {
        if (!validateRole(menuItem, menuContext)) {
            return;
        }
        if (menuItem.condition != null && !menuItem.condition.isEmpty()) {
            StandardEvaluationContext ctx = new StandardEvaluationContext(menuContext);
            for (Map.Entry<String, String> entry : menuContext.getExtMap().entrySet()) {
                ctx.setVariable(entry.getKey(), entry.getValue());
            }
            Boolean result = parser.parseExpression(menuItem.condition).getValue(ctx, Boolean.class);
            if (!Boolean.TRUE.equals(result)) {
                return;
            }
        }
        var href = menuItem.href;
        if (null != contextVariables) {
            for (var contextVariable : contextVariables) {
                if (href.contains("$" + contextVariable)) {
                    href = href.replaceAll("\\$" + contextVariable, "" + menuContext.getExtStringValue(contextVariable));
                }
            }
        }

        for (String pos : menuItem.position.split(",")) {
            String position = pos.trim();
            menu.addMenuItem(position, new MenuItem(menuItem.title, href));
        }
    }

    public void setMenuItems(List<MenuItemConfig> menuItems) {
        this.menuItems = menuItems;
    }

    public List<MenuItemConfig> getMenuItems() {
        return menuItems;
    }

    public void setContextVariables(List<String> contextVariables) {
        this.contextVariables = contextVariables;
    }

    public List<String> getContextVariables() {
        return contextVariables;
    }
}
