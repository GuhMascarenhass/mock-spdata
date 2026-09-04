package br.com.mock.spdata.repository;

import org.springframework.stereotype.Repository;
import java.util.Collections;
import java.util.Set;
import java.util.concurrent.ConcurrentHashMap;

@Repository
public class ExameImportadoRepository {
    private final Set<Long> ids = Collections.newSetFromMap(new ConcurrentHashMap<Long, Boolean>());
    public boolean contains(long id){return ids.contains(id);}
    public boolean add(long id){return ids.add(id);}
    public Set<Long> snapshot(){return Collections.unmodifiableSet(ids);}
    public void clear(){ids.clear();}
}
