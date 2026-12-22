package org.vaadin.artur.helpers;

import java.util.Arrays;
import java.util.Collections;
import java.util.List;
import java.util.Optional;
import java.util.stream.Collectors;

import com.vaadin.flow.data.provider.Query;
import com.vaadin.flow.data.provider.QuerySortOrder;
import com.vaadin.flow.data.provider.SortDirection;

import org.junit.Assert;
import org.junit.Before;
import org.junit.Test;
import org.mockito.Mockito;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.PageImpl;
import org.springframework.data.domain.PageRequest;
import org.springframework.data.domain.Pageable;
import org.springframework.data.jpa.repository.JpaRepository;

@SuppressWarnings("unchecked")
public class CrudServiceDataProviderTest {
    private JpaRepository<String, Integer> repo;
    private CrudService<String, Integer> service;

    @Before
    public void setUp() {
        repo = Mockito.mock(JpaRepository.class);
        service = new CrudService<String, Integer>() {
            @Override
            protected JpaRepository<String, Integer> getRepository() {
                return repo;
            }
        };
    }

    @Test
    public void crudServiceDelegates() {
        Mockito.when(repo.findById(1)).thenReturn(Optional.of("a"));
        Mockito.when(repo.save("b")).thenReturn("saved");
        Mockito.when(repo.count()).thenReturn(7L);
        Page<String> page = new PageImpl<>(Arrays.asList("x"));
        Pageable pageable = PageRequest.of(0, 5);
        Mockito.when(repo.findAll(pageable)).thenReturn(page);

        Assert.assertEquals(Optional.of("a"), service.get(1));
        Assert.assertEquals("saved", service.update("b"));
        Assert.assertEquals(7, service.count());
        Assert.assertSame(page, service.list(pageable));
        service.delete(3);
        Mockito.verify(repo).deleteById(3);
    }

    @Test
    public void sizeUsesCount() {
        Mockito.when(repo.count()).thenReturn(42L);
        CrudServiceDataProvider<String, Void> dp = new CrudServiceDataProvider<>(service);
        Assert.assertEquals(42, dp.size(new Query<String, Void>()));
    }

    @Test
    public void fetchReturnsPageContent() {
        Mockito.when(repo.findAll(Mockito.any(Pageable.class)))
                .thenReturn(new PageImpl<>(Arrays.asList("a", "b")));
        GenericCrudServiceDataProvider<String, Void, Integer> dp = new GenericCrudServiceDataProvider<>(service,
                new QuerySortOrder("name", SortDirection.ASCENDING));
        Query<String, Void> q = new Query<>(20, 10, Collections.<QuerySortOrder>emptyList(), null, null);
        List<String> result = dp.fetch(q).collect(Collectors.toList());
        Assert.assertEquals(Arrays.asList("a", "b"), result);
        Mockito.verify(repo).findAll(Mockito.any(Pageable.class));
    }
}
