package estu.inventory.repository;

import estu.inventory.Identifiable;

import java.util.concurrent.ConcurrentHashMap;
import java.util.List;
import java.util.Map;
import java.util.Optional;

public class FileRepository<T extends Identifiable<ID>, ID>
        implements Repository<T, ID> {

    protected Map<ID, T> entities = new ConcurrentHashMap<>();

    @Override
    public void save(T entity) {
        entities.put(entity.getId(), entity);
    }

    @Override
    public Optional<T> findById(ID id) {
        return Optional.ofNullable(entities.get(id));
    }

    @Override
    public List<T> findAll() {
        return List.copyOf(entities.values());
    }

    @Override
    public void update(T entity) {
        if (entities.containsKey(entity.getId())) {
            entities.put(entity.getId(), entity);
        }
    }

    @Override
    public void deleteById(ID id) {
        entities.remove(id);
    }
}

