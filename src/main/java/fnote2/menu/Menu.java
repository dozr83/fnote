package fnote2.menu;

import java.util.ArrayList;
import java.util.HashMap;
import java.util.List;
import java.util.Map;

/**
 * @author dozr83
 */
public class Menu {
    @Override
    public String toString() {
        return "Menu{" +
                "showDownMenu=" + showDownMenu +
                ", positionMap=" + positionMap +
                '}';
    }

    protected boolean showDownMenu = false;
    protected Map<String, List<MenuItem>> positionMap = new HashMap<>();

    protected void addMenuItem(String position, MenuItem menuItem) {
        positionMap.computeIfAbsent(position, k -> new ArrayList<>()).add(menuItem);
    }

    public List<MenuItem> getMenuItems(String position) {
        return positionMap.getOrDefault(position, new ArrayList<>());
    }

    public Map<String, List<MenuItem>> getPositionMap() {
        return positionMap;
    }

    public boolean isShowDownMenu() {
        return showDownMenu;
    }

    public void setShowDownMenu(boolean showDownMenu) {
        this.showDownMenu = showDownMenu;
    }

    public List<MenuItem> getMenuItems() {
        return getMenuItems("menu");
    }

    public List<MenuItem> getDownMenuItems() {
        return getMenuItems("down");
    }

    public List<MenuItem> getSitemapItems() {
        return getMenuItems("siteMap");
    }
}
