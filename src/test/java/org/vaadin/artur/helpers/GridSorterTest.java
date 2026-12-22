package org.vaadin.artur.helpers;

import java.util.Optional;

import org.junit.Assert;
import org.junit.Test;

public class GridSorterTest {
    @Test
    public void defaultsAreNull() {
        GridSorter s = new GridSorter();
        Assert.assertNull(s.getDirection());
        Assert.assertNull(s.getPath());
    }

    @Test
    public void settersAndGetters() {
        GridSorter s = new GridSorter();
        s.setDirection(Optional.of("desc"));
        s.setPath("name");
        Assert.assertEquals(Optional.of("desc"), s.getDirection());
        Assert.assertEquals("name", s.getPath());
        Assert.assertEquals(Optional.of("desc"), s.direction);
        Assert.assertEquals("name", s.path);
    }
}
