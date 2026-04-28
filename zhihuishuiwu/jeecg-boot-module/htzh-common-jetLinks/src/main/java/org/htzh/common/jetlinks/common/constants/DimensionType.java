package org.htzh.common.jetlinks.common.constants;


public interface DimensionType {
    String getId();

    String getName();

    default boolean isSameType(DimensionType another) {
        return this == another || this.isSameType(another.getId());
    }

    default boolean isSameType(String anotherId) {
        return this.getId().equals(anotherId);
    }
}