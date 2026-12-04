package com.nangorblast.model.common;

import com.nangorblast.model.map.GameMap;

public interface Updatable {
    void update(double delta, GameMap map);
}
