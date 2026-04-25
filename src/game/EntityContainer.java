package game;

import java.util.ArrayList;
import java.util.Collections;
import java.util.List;

public class EntityContainer<T extends GameEntity> {

    private final List<T> list = new ArrayList<>();

    public void add(T entity) {
        list.add(entity);
    }

    public List<T> all() {
        return Collections.unmodifiableList(list);
    }
}