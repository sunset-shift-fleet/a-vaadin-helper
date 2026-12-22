package org.vaadin.artur.helpers;

import java.util.Arrays;
import java.util.Collections;
import java.util.Optional;

import org.junit.Assert;
import org.junit.Test;
import org.springframework.data.domain.Pageable;
import org.springframework.data.domain.Sort;

public class PagingUtilCharacterizationTest {
    private static GridSorter sorter(String path, Optional<String> dir) {
        GridSorter s = new GridSorter();
        s.setPath(path);
        s.setDirection(dir);
        return s;
    }

    @Test
    public void offsetLimitNoSort() {
        Pageable p = PagingUtil.offsetLimitToPageable(100, 20);
        Assert.assertEquals(5, p.getPageNumber());
        Assert.assertEquals(20, p.getPageSize());
        Assert.assertEquals(Sort.unsorted(), p.getSort());
    }

    @Test
    public void unalignedOffsetGrowsPageSize() {
        Pageable p = PagingUtil.offsetLimitToPageable(10, 20);
        Assert.assertEquals(0, p.getPageNumber());
        Assert.assertEquals(30, p.getPageSize());
        p = PagingUtil.offsetLimitToPageable(0, 50);
        Assert.assertEquals(0, p.getPageNumber());
        Assert.assertEquals(50, p.getPageSize());
    }

    @Test
    public void typeScriptSortOrders() {
        Pageable p = PagingUtil.offsetLimitTypeScriptSortOrdersToPageable(40, 20,
                Arrays.asList(sorter("a", Optional.of("asc")), sorter("b", Optional.of("desc")),
                        sorter("c", Optional.of("other"))));
        Assert.assertEquals(2, p.getPageNumber());
        Assert.assertEquals(20, p.getPageSize());
        Assert.assertTrue(p.getSort().getOrderFor("a").isAscending());
        Assert.assertTrue(p.getSort().getOrderFor("b").isDescending());
        Assert.assertTrue(p.getSort().getOrderFor("c").isDescending());
    }

    @Test
    public void typeScriptMissingDirectionIsAscending() {
        Pageable p = PagingUtil.offsetLimitTypeScriptSortOrdersToPageable(0, 10,
                Collections.singletonList(sorter("a", Optional.empty())));
        Assert.assertTrue(p.getSort().getOrderFor("a").isAscending());
    }

    @Test
    public void typeScriptNullDirectionThrows() {
        try {
            PagingUtil.offsetLimitTypeScriptSortOrdersToPageable(0, 10,
                    Collections.singletonList(sorter("a", null)));
            Assert.fail();
        } catch (NullPointerException expected) {
            // current behaviour
        }
    }
}
