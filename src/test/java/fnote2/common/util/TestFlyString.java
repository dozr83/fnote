package fnote2.common.util;

import org.junit.After;
import org.junit.Before;
import org.junit.Test;
import org.junit.runner.RunWith;
import org.junit.runners.BlockJUnit4ClassRunner;

import java.util.List;
import java.util.Map;

import static org.junit.Assert.assertEquals;

/**
 * @author dozr83
 */
@RunWith(BlockJUnit4ClassRunner.class)
public class TestFlyString {

    @Before
    public void setup() throws Exception {

    }

    @Test
    public void compare2Str() throws Exception {
        String str1 = "~/photos/2021/05/photo_001.jpg";
        String str2 = "~/photos/travel/2021/jinan/photo_001.jpg";
        Map<String,String> result= FlyString.compare2Str(List.of(str1,str2));
        assertEquals("~/photos/", result.get("same"));
        assertEquals("2021/05/photo_001.jpg", result.get("0"));
        assertEquals("travel/2021/jinan/photo_001.jpg", result.get("1"));
    }

    @After
    public void tearDown() throws Exception {
    }
}
